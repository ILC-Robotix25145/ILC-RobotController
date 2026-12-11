package org.firstinspires.ftc.teamcode.OpModes.Testing;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Pedro.Constants;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.Util.Logger;

@Autonomous(name = "Auto Complex", group = "Testing")
public class AutoComplex extends LinearOpMode {
    private Logger logger;

    private TurretSubsystem turret;
    private IntakeSubsystem intake;

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55.4, 8.5, 90);
    private final Pose goToFlower = poseFactory.of(23, 46, 180);
    private final Pose goToHiveStart = poseFactory.of(23, 46, 180);
    private final Pose goToHive = poseFactory.of(44, 113, 270);
    private final Pose goToHiveControl = poseFactory.of(20, 83, 0);
    private final Pose park = poseFactory.of(13, 113, 270);
    private final Pose returnStart = poseFactory.of(13, 113, 270);
    private final Pose returnEnd = poseFactory.of(55.4, 8.5, 90);
    private final Pose returnControl = poseFactory.of(20, 54, 0);


    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                startShooter(),
                feedBalls(5000),
                stopShooter(),

                loggedFollow("Flower", goToFlowerPath()),
                feedBalls(1500),

                loggedFollow("Hive", goToHivePath()),
                startShooter(),
                feedBalls(RobotConfig.Auto.SHOOT_TIME),
                stopShooter(),

                loggedFollow("Park", parkPath()),
                waitMs(RobotConfig.Auto.SHOOT_TIME),

                follow(follower, returnToStart())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();

        logger = new Logger(telemetry);
        logger.infoLine("Initializing Auto");

        turret = new TurretSubsystem(hardwareMap, logger);
        intake = new IntakeSubsystem(hardwareMap, logger);

        turret.init();
        intake.init();

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();

        if (isStopRequested()) {
            logger.warnLine("Autonomous stopped before start");
            return;
        }

        turret.start();
        intake.start();

        logger.infoLine("Autonomous started");

        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();

            Scheduler.execute();

            Pose pose = follower.pose();
            turret.autoAim(pose.x(), pose.y(), pose.heading());

            turret.loop();
            intake.loop();

            logger.info("x", follower.pose().x());
            logger.info("y", follower.pose().y());
            logger.info("heading", follower.pose().heading());
            if (follower.currentPath() != null) {
                logger.debug("Current path distance remaining", follower.distanceToEndpoint());
                logger.debug("Path number", follower.pathIndex());
            }

            logger.info("Target RPM", turret.getTargetRpm());
            logger.info("Actual RPM", turret.getFlywheelRpm());
            logger.info("Flywheel Power", turret.getFlywheelPower());
            logger.info("Hood", turret.getHoodPosition());
        }
    }

    // Commands
    private Command loggedFollow(String name, Path path) {
        return sequential(
                instant(() -> logger.info("Starting path: %s", name)),
                follow(follower, path),
                instant(() -> logger.info("Finished path: %s", name))
        );
    }

    private Command feedBalls(double waitMs) {
        return sequential(
                instant(() -> {
                    logger.infoLine("Starting ball feeding");
                    intake.setPower(RobotConfig.Intake.POWER);
                }),
                waitMs(waitMs),
                instant(() -> {
                    intake.setPower(0);
                    logger.infoLine("Finished ball feeding");
                })
        );
    }

    private Command startShooter() {
        return sequential(
                instant(() -> {
                    Pose pose = follower.pose();
                    turret.autoShoot(pose.x(), pose.y());
                }),
                instant(() -> logger.infoLine("Waiting for shooter...")),
                waitUntil(() -> turret.isFlywheelAtSpeed(RobotConfig.Auto.TOLERANCE_RPM)),
                instant(() -> logger.info(
                        "Shooter ready! Actual: %.0f RPM | Target: %.0f RPM",
                        turret.getFlywheelRpm(),
                        turret.getTargetRpm()
                ))
        );
    }

    private Command stopShooter() {
        return instant(() -> {
            logger.infoLine("Stopping shooter");
            intake.setPower(0);
            turret.resetAutoShoot();
        });
    }

    // Paths
    public Path goToFlowerPath() {
        return Paths.line(start, goToFlower).linear(start, goToFlower);
    }

    public Path goToHivePath() {
        return Paths.curve(goToHiveStart, goToHiveControl, goToHive).linear(goToHiveStart, goToHive);
    }

    public Path parkPath() {
        return Paths.line(goToHive, park).constant(park);
    }

    public Path returnToStart() {
        return Paths.curve(returnStart, returnControl, returnEnd).linear(returnStart, returnEnd);
    }
}
