package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Pedro.Constants;
import org.firstinspires.ftc.teamcode.Robot.Config;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.World;

@Autonomous(name = "Main Auto")
public class MainAuto extends LinearOpMode {
    private Logger logger;

    private TurretSubsystem turret;
    private IntakeSubsystem intake;

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private Pose start;

    @Override
    public void runOpMode() {
        World.clearEndPose();
        Scheduler.reset();
        buildPoses();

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

        schedule(getRoutine());
        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            Pose pose = follower.pose();

            turret.loop();
            intake.loop();

            logger.info("x", follower.pose().x());
            logger.info("y", follower.pose().y());
            logger.info("heading", follower.pose().heading());

            World.saveEndPose(pose.x(), pose.y(), pose.heading());
        }
    }

    private void buildPoses() {
        start = poseFactory.of(World.getStartX(), World.getStartY(), World.getStartHeadingDeg());
    }

    public Command getRoutine() {
        if (Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE) {
            switch (Config.Auto.ROUTINE) {
                case LEAVE: {
                    final Pose end = poseFactory.of(start.x(), 30, 90);
                    final Path path = Paths.line(start, end).constant(end);
                    return loggedFollow("Leave", path);
                }
                case LEAVE_PARK: {
                    final Pose end = poseFactory.of(13, 96, 90);
                    final Pose endControl = poseFactory.of(16, 33, 0);
                    final Path path = Paths.curve(start, endControl, end);
                    return loggedFollow("Leave And Park", path);
                }
                case SHOOT_LEAVE_PARK: {
                    final Pose end = poseFactory.of(13, 96, 90);
                    final Pose endControl = poseFactory.of(16, 33, 0);
                    final Path path = Paths.curve(start, endControl, end);
                    return sequential(
                            startShooter(),
                            feedBalls(3000),
                            stopShooter(),
                            follow(follower, path)
                    );
                }
                case SHOOT_LEAVE_SHOOT_PARK: {
                    final Pose path1 = poseFactory.of(16, 46, 180);
                    final Pose path1Control1 = poseFactory.of(57, 40, 0);
                    final Pose point2Start = poseFactory.of(16, 46, 180);
                    final Pose point2 = poseFactory.of(50, 117, 270);
                    final Pose point2Control1 = poseFactory.of(20, 100, 0);

                    final Path goToFlower = Paths.curve(start, path1Control1, path1).linear(start, path1);
                    final Path goToHive = Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);

                    return sequential(
                            startShooter(),
                            feedBalls(3000),
                            stopShooter(),

                            flowerOn(),
                            loggedFollow("Go To Flower", goToFlower),
                            feedBalls(1500),

                            loggedFollow("Go To Hive", goToHive),
                            startShooter(),
                            feedBalls(3000),
                            stopShooter()

                    );
                }
            }
        } else {
            switch (Config.Auto.ROUTINE) {
                case LEAVE: {
                    final Pose end = poseFactory.of(start.x(), 112, -90);
                    final Path path = Paths.line(start, end).constant(end);
                    return loggedFollow("Leave", path);
                }
                case LEAVE_PARK: {
                    final Pose end = poseFactory.of(12, 115, -90);
                    final Pose endControl = poseFactory.of(60, 115, 0);
                    final Path path = Paths.curve(start, endControl, end);
                    return loggedFollow("Leave And Park",  path);
                }
                case SHOOT_LEAVE_PARK: {
                    final Pose end = poseFactory.of(12, 115, -90);
                    final Pose endControl = poseFactory.of(60, 115, 0);
                    final Path path = Paths.curve(start, endControl, end);
                    return sequential(
                            startShooter(),
                            feedBalls(3000),
                            stopShooter(),
                            follow(follower, path)
                    );
                }
                case SHOOT_LEAVE_SHOOT_PARK: {
                    return sequential(
                            startShooter(),
                            feedBalls(3000),
                            stopShooter()
                    );
                }
            }
        }

        return null;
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
                    intake.ballIntakeOn();
                }),
                waitMs(waitMs),
                instant(() -> {
                    intake.ballIntakeOff();
                    logger.infoLine("Finished ball feeding");
                })
        );
    }

    private Command flowerOn() {
        return instant(() -> {
            logger.infoLine("Flower on");
            intake.flowerIntakeOn();
        });
    }

    private Command flowerOff() {
        return instant(() -> {
            logger.infoLine("Flower off");
            intake.flowerIntakeOff();
        });
    }

    private Command startShooter() {
        return sequential(
                instant(() -> {
                    Pose pose = follower.pose();
                    turret.autoShoot(pose.x(), pose.y());
                }),
                instant(() -> logger.infoLine("Waiting for shooter...")),
                waitUntil(() -> turret.isFlywheelAtSpeed(Config.Auto.TOLERANCE_RPM)),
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
            intake.ballIntakeOff();
            turret.resetAutoShoot();
        });
    }
}
