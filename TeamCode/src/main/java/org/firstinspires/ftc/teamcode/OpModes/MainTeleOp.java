package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.World;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends CustomOpMode {
    boolean slow = false;

    enum DriveMode { ROBOT_CENTRIC, FIELD_CENTRIC }
    DriveMode driveMode = DriveMode.ROBOT_CENTRIC;
    double headingOffset = 0.0;
    boolean hasTargetHeading = false;
    double targetHeading = 0.0;
    private static final double HEADING_HOLD_KP = 1.2;

    enum AimMode { MANUAL, AUTO_AIM, AUTO_SHOOT }
    AimMode aimMode = AimMode.MANUAL;
    AimMode lastAimMode = AimMode.MANUAL;

    @Override
    protected void onLoop() {
        // Chassis
        if (gm1.isJustDown(GamepadInput.Guide)) {
            if (driveMode == DriveMode.FIELD_CENTRIC) driveMode = DriveMode.ROBOT_CENTRIC;
            else driveMode = DriveMode.FIELD_CENTRIC;
        }

        if (gm1.isJustDown(GamepadInput.Back))
            headingOffset = robot.pinpoint.getHeading();

        if (gm1.isJustDown(GamepadInput.LeftStickButton))
            slow = !slow;

        double inputY = -gm1.getStickPos(GamepadInput.LeftStickY);
        double inputX = gm1.getStickPos(GamepadInput.LeftStickX);
        double inputRotation = gm1.getStickPos(GamepadInput.RightStickX);
        double speed = slow ? 0.3 : 1.0;

        if (robot.pinpoint.isAvailable()) {
            boolean translating = Math.abs(inputY) > 0.05 || Math.abs(inputX) > 0.05;
            boolean rotating = Math.abs(inputRotation) > 0.05;
            if (rotating || !translating) {
                hasTargetHeading = false;
            } else {
                double currentHeading = robot.pinpoint.getHeading();
                if (!hasTargetHeading) {
                    targetHeading = currentHeading;
                    hasTargetHeading = true;
                }
                double diff = targetHeading - currentHeading;
                double headingError = Math.atan2(Math.sin(diff), Math.cos(diff));
                inputRotation = Math.max(-0.5, Math.min(0.5, -headingError * HEADING_HOLD_KP));
            }
        }
        switch (driveMode) {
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
                inputX, inputY, inputRotation, driveMode.toString()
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
            int aimModeDir = gm2.getDirectionJustDown(GamepadInput.B, GamepadInput.X);
            int n = AimMode.values().length;
            aimMode = AimMode.values()[Math.floorMod(aimMode.ordinal() + aimModeDir, n)];
            if (!robot.pinpoint.isAvailable()) {
                aimMode = AimMode.MANUAL;
                robot.turret.resetAutoAim();
            }

            if (lastAimMode == AimMode.AUTO_SHOOT && aimMode != AimMode.AUTO_SHOOT) {
                robot.turret.setFlywheelRPM(0);
            }
            lastAimMode = aimMode;

            switch (aimMode) {
                case MANUAL: {
                    robot.turret.resetAutoAim();

                    double turretDir = -1 * gm2.getStickPos(GamepadInput.LeftStickX);
                    robot.turret.setRotationSpeed(0.5 * turretDir);

                    int hoodDir = gm2.getDirectionDown(GamepadInput.DpadUp, GamepadInput.DpadDown);
                    robot.turret.adjustHood(0.01 * hoodDir);

                    int rpmDir = gm2.getDirectionJustDown(GamepadInput.DpadRight, GamepadInput.DpadLeft);
                    robot.turret.adjustRpm(rpmDir * 100);

                    break;
                }
                case AUTO_AIM: {
                    robot.turret.autoAim(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY(),
                            robot.pinpoint.getHeading()
                    );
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
                    aimMode.toString()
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
        }

        // Intake
        if (robot.intake.isAvailable()) {
            if (gm1.isJustDown(GamepadInput.RightBumper))
                robot.intake.toggleFlowerIntake();

            int intakeDir = gm2.getDirectionDown(GamepadInput.Y, GamepadInput.A);
            robot.intake.setPower(intakeDir * IntakeSubsystem.DESIRED_POWER);

            logger.debug(
                    "Intake: power=%.2f flowerPosition=%.2f",
                    robot.intake.getPower(),
                    robot.intake.getFlowerIntakePosition()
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
