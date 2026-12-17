package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.EnumCycler;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.ShootLookupRecorder;
import org.firstinspires.ftc.teamcode.Global.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends CustomOpMode {

    private static final Logger log = LoggerFactory.getLogger(MainTeleOp.class);
    boolean slow = false;

    enum DriveMode { ROBOT_CENTRIC, FIELD_CENTRIC }
    EnumCycler<DriveMode> driveMode = new EnumCycler<>(DriveMode.class, DriveMode.ROBOT_CENTRIC);
    double headingOffset = 0.0;

    enum AimMode { MANUAL, AUTO_AIM, AUTO_SHOOT }
    EnumCycler<AimMode> aimMode = new EnumCycler<>(AimMode.class, AimMode.AUTO_AIM);
    AimMode lastAimMode = AimMode.MANUAL;

    private final ShootLookupRecorder shootLookupRecorder = new ShootLookupRecorder();

    @Override
    protected void onLoop() {
        // Chassis
        if (gm1.isJustPressed(RobotConfig.Drive.TOGGLE_DRIVE_MODE_INPUT))
            driveMode.cycle();

        if (gm1.isJustPressed(GamepadInput.Back))
            headingOffset = robot.pinpoint.getHeading();

        if (gm1.isJustPressed(RobotConfig.Drive.TOGGLE_SLOW_INPUT))
            slow = !slow;

        double inputY = -gm1.getStickPos(RobotConfig.Drive.Y_STICK_INPUT);
        double inputX = gm1.getStickPos(RobotConfig.Drive.X_STICK_INPUT);
        double inputRotation = gm1.getStickPos(RobotConfig.Drive.ROTATION_STICK_INPUT);
        double speed = slow ? RobotConfig.Drive.SLOW_SPEED : RobotConfig.Drive.NORMAL_SPEED;
        switch (driveMode.get()) {
            case FIELD_CENTRIC:
                robot.chassis.driveFieldCentric(
                        inputY,
                        inputX,
                        inputRotation,
                        speed,
                        robot.pinpoint.getHeading() - headingOffset
                );
                break;
            case ROBOT_CENTRIC:
                robot.chassis.driveRobotCentric(
                        inputY,
                        inputX,
                        inputRotation,
                        speed
                );
                break;
        }

        logger.debug(
                "Chassis: x=%.2f y=%.2f rotation=%.2f driveMode=%s",
                inputX, inputY, inputRotation, driveMode.get().toString()
        );

        if (robot.pinpoint.isAvailable()) {
            double robotX = robot.pinpoint.getX();
            double robotY = robot.pinpoint.getY();
            logger.debug(
                    "Pinpoint: x=%.2f y=%.2f heading=%.2f distToTarget:%.2f",
                    robotX,
                    robotY,
                    robot.pinpoint.getHeading(),
                    Algebra.distance(robotX, robotY, World.getTargetX(robotX), World.getTargetY(robotY))
            );
        }

        // Turret
        if (robot.turret.isAvailable()) {
            int aimModeDir = gm2.getDirectionJustPressed(RobotConfig.Drive.NEXT_AIM_MODE_INPUT, RobotConfig.Drive.PREV_AIM_MODE_INPUT);
            aimMode.cycle(aimModeDir);
            if (!robot.pinpoint.isAvailable()) {
                aimMode.set(AimMode.MANUAL);
                robot.turret.resetAutoAim();
            }

            if (lastAimMode == AimMode.AUTO_SHOOT && aimMode.get() != AimMode.AUTO_SHOOT) {
                robot.turret.setFlywheelRPM(0);
            }
            lastAimMode = aimMode.get();

            double turretDir = -1 * gm2.getStickPos(RobotConfig.Drive.AIM_STICK_INPUT);
            int hoodDir = gm2.getDirectionPressed(RobotConfig.Drive.AIM_HOOD_UP_INPUT, RobotConfig.Drive.AIM_HOOD_DOWN_INPUT);
            int rpmDir = gm2.getDirectionJustPressed(RobotConfig.Drive.AIM_INC_RPM_INPUT, RobotConfig.Drive.AIM_DEC_RPM_INPUT);
            switch (aimMode.get()) {
                case MANUAL: {
                    robot.turret.resetAutoAim();

                    robot.turret.setRotationSpeed(turretDir * RobotConfig.Drive.TURRET_ADJUSTMENT_STEP);
                    robot.turret.adjustHood(hoodDir * RobotConfig.Drive.HOOD_ADJUSTMENT_STEP);
                    robot.turret.adjustRpm(rpmDir * RobotConfig.Drive.RPM_ADJUSTMENT_STEP);

                    break;
                }
                case AUTO_AIM: {
                    robot.turret.autoAim(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY(),
                            robot.pinpoint.getHeading()
                    );

                    robot.turret.adjustHood(hoodDir * RobotConfig.Drive.HOOD_ADJUSTMENT_STEP);
                    robot.turret.adjustRpm(rpmDir * RobotConfig.Drive.RPM_ADJUSTMENT_STEP);

                    break;
                }
                case AUTO_SHOOT: {
                    robot.turret.autoAim(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY(),
                            robot.pinpoint.getHeading()
                    );
                    robot.turret.autoShoot(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY()
                    );
                    break;
                }
            }

            logger.debug(
                    "Turret Rotation: ticks=%d angle=%.2f° aimMode=%s",
                    robot.turret.getRotationTicks(),
                    robot.turret.getTurretAngleDeg(),
                    aimMode.get().toString()
            );

            logger.debug(
                    "Turret Hood: position=%.3f",
                    robot.turret.getHoodPosition()
            );

            logger.debug(
                    "Turret Flywheel: rpm=%.2f power=%.2f",
                    robot.turret.getFlywheelRpm(),
                    robot.turret.getFlywheelPower()
            );

            logger.infoLine(
                    "Flywheel 1 TPS: " + robot.turret.flywheelMotor1.getVelocity()
            );

            logger.infoLine(
                    "Flywheel 2 TPS: " + robot.turret.flywheelMotor2.getVelocity()
            );

            double rx = 0.0;
            double ry = 0.0;
            if (robot.pinpoint.isAvailable()) {
                rx = robot.pinpoint.getX();
                ry = robot.pinpoint.getY();
            }
            shootLookupRecorder.update(
                    robot.turret.getFlywheelRpm(),
                    robot.turret.getHoodPosition(),
                    rx,
                    ry
            );
            if (gm2.isJustPressed(GamepadInput.A)) {
                shootLookupRecorder.savePending();
            }
            if (gm2.isJustPressed(GamepadInput.X)) {
                shootLookupRecorder.discardPending();
            }
            shootLookupRecorder.logToPanels(logger);
        }

        // Intake
        if (robot.intake.isAvailable()) {
            if (gm1.isJustPressed(RobotConfig.Drive.TOGGLE_FLOWER_INTAKE_INPUT))
                robot.intake.toggleFlowerIntake();

            int intakeDir = gm2.getDirectionPressed(RobotConfig.Drive.INTAKE_IN_INPUT, RobotConfig.Drive.INTAKE_OUT_INPUT);
            robot.intake.setPower(intakeDir * RobotConfig.Intake.POWER);

            logger.debug(
                    "Intake: power=%.2f flowerPosition=%.2f",
                    robot.intake.getPower(),
                    robot.intake.getFlowerIntakePosition()
            );
        }

        // Net
        if (robot.net.isAvailable()) {
            if (gm2.isJustPressed(RobotConfig.Drive.TOGGLE_NET_INPUT))
                robot.net.toggle();

            logger.debug(
                    "Net: position=%.2f",
                    robot.net.getPosition()
            );
        }

        // World
        double robotX = robot.pinpoint.getX();
        double robotY = robot.pinpoint.getY();
        logger.debug(
                "World: startX=%.2f startY=%.2f startHeading=%.2f targetX=%.2f targetY=%.2f",
                World.getStartX(),
                World.getStartY(),
                World.getStartHeadingDeg(),
                World.getTargetX(robotX),
                World.getTargetY(robotY));
    }
}
