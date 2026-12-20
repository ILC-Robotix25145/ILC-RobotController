package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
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
    private PoseFactory poseFactory = PoseFactory.degrees();

    private static final double MIRROR_CENTER = 70.1; // measured interior field center (not 72.0)

    private Pose start;
    private double rawStartX;

    @Override
    public void runOpMode() {
        World.clearEndPose();
        Scheduler.reset();

        logger = new Logger(telemetry);
        logger.infoLine("Initializing Auto");

        if (Config.Match.ALLIANCE == Config.Match.Alliance.BLUE) {
            poseFactory = poseFactory.mirrorAroundPoint(MIRROR_CENTER, MIRROR_CENTER);
        }

        buildPoses();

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
        boolean close = Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE;
        rawStartX = close ? Config.Match.START_X_RED_CLOSE : Config.Match.START_X_RED_FAR;
        double redStartY = close ? Config.Match.START_Y_RED_CLOSE : Config.Match.START_Y_RED_FAR;
        double redStartHeadingDeg = close ? 90.0 : -90.0;

        start = poseFactory.of(rawStartX, redStartY, redStartHeadingDeg);

        if (!Double.isNaN(Config.Match.OVERRIDE_START_X) || !Double.isNaN(Config.Match.OVERRIDE_START_Y)) {
            double x = !Double.isNaN(Config.Match.OVERRIDE_START_X) ? Config.Match.OVERRIDE_START_X : start.x();
            double y = !Double.isNaN(Config.Match.OVERRIDE_START_Y) ? Config.Match.OVERRIDE_START_Y : start.y();
            start = new Pose(x, y, start.heading());
        }
    }

    public Command getRoutine() {
        if (Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE) {
            switch (Config.Auto.ROUTINE) {
                case LEAVE: {
                    final Pose end = poseFactory.of(rawStartX, 30, 90);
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
                    final Pose flower = poseFactory.of(16, 46, 180);
                    final Pose flowerControl = poseFactory.of(57, 40, 0);
                    final Pose hiveStart = poseFactory.of(16, 46, 180);
                    final Pose hive = poseFactory.of(50, 117, 270);
                    final Pose hiveControl = poseFactory.of(20, 100, 0);
                    final Pose flower2 = poseFactory.of(47, 125, 90);
                    final Pose rotateInPlace = poseFactory.of(47, 125, 270);
                    final Pose park = poseFactory.of(12, 115, 270);

                    final Path goToFlower = Paths.curve(start, flowerControl, flower).linear(start, flower);
                    final Path goToHive = Paths.curve(hiveStart, hiveControl, hive).linear(hiveStart, hive);
                    final Path goToFlower2 = Paths.line(hive, flower2).constant(flower2);
                    final Path goRotateInPlace = Paths.line(flower2, rotateInPlace).constant(rotateInPlace);
                    final Path goToPark = Paths.line(rotateInPlace, park).constant(park);

                    return sequential(
                            startShooter(),
                            feedBalls(Config.Auto.SHOOT_DURATION_MS),
                            stopShooter(),

                            flowerOn(),
                            loggedFollow("Go To Flower", goToFlower),
                            feedBalls(Config.Auto.FLOWER_DURATION_MS),

                            loggedFollow("Go To Hive", goToHive),
                            startShooter(),
                            feedBalls(Config.Auto.SHOOT_DURATION_MS),
                            stopShooter(),

                            loggedFollow("Go To Flower 2", goToFlower2),
                            feedBalls(Config.Auto.FLOWER_DURATION_MS),

                            loggedFollow("Rotate in place", goRotateInPlace),
                            startShooter(),
                            feedBalls(Config.Auto.SHOOT_DURATION_MS),
                            stopShooter(),

                            flowerOff(),
                            loggedFollow("Park", goToPark)
                    );
                }
            }
        } else {
            switch (Config.Auto.ROUTINE) {
                case LEAVE: {
                    final Pose end = poseFactory.of(rawStartX, 112, -90);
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
                            loggedFollow("Shoot, Leave, Park", path)
                    );
                }
                case SHOOT_LEAVE_SHOOT_PARK: {
                    final Pose hive = poseFactory.of(30, 23, 90);
                    final Pose hiveControl = poseFactory.of(12, 85, 0);
                    final Pose flowerStart = poseFactory.of(30, 23, 90);
                    final Pose flower = poseFactory.of(18, 46, 180);
                    final Pose hive2Start = poseFactory.of(18, 46, 180);
                    final Pose hive2 = poseFactory.of(40, 115, 270);
                    final Pose park = poseFactory.of(12, 115, 270);

                    final Path goToHive = Paths.curve(start, hiveControl, hive).linear(start, hive);
                    final Path goToFlower = Paths.line(flowerStart, flower).linear(flowerStart, flower);
                    final Path goToHive2 = Paths.line(hive2Start, hive2).linear(hive2Start, hive2);
                    final Path goToPark = Paths.line(hive2, park).constant(park);

                    return sequential(
                            flowerOn(),
                            loggedFollow("Go To Hive", goToHive),

                            startShooter(),
                            feedBalls(Config.Auto.SHOOT_DURATION_MS),
                            stopShooter(),

                            loggedFollow("Go To Flower", goToFlower),
                            feedBalls(Config.Auto.FLOWER_DURATION_MS),

                            loggedFollow("Go To Hive 2", goToHive2),
                            startShooter(),
                            feedBalls(Config.Auto.SHOOT_DURATION_MS),
                            stopShooter(),

                            flowerOff(),
                            loggedFollow("Park", goToPark)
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
                waitMs(Config.Auto.RPM_TIMEOUT_MS).until(() -> turret.isFlywheelAtSpeed(Config.Auto.RPM_TOLERANCE)),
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
