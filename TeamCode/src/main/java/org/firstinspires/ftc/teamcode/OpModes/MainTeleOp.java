package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.ShootLookupRecorder;
import org.firstinspires.ftc.teamcode.Util.World;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends CustomOpMode {
    public static double TURRET_ADJUSTMENT_STEP = 0.5;
    public static double HOOD_ADJUSTMENT_STEP = 0.01;
    public static int RPM_ADJUSTMENT_STEP = 100;

    boolean slow = false;

    enum DriveMode { ROBOT_CENTRIC, FIELD_CENTRIC }
    DriveMode driveMode = DriveMode.ROBOT_CENTRIC;
    double headingOffset = 0.0;

    enum AimMode { MANUAL, AUTO_AIM, AUTO_SHOOT }
    AimMode aimMode = AimMode.MANUAL;
    AimMode lastAimMode = AimMode.MANUAL;

    private final ShootLookupRecorder shootLookupRecorder = new ShootLookupRecorder();

    @Override
    protected void onLoop() {
        // Chassis
        if (gm1.isJustPressed(GamepadInput.Guide)) {
            if (driveMode == DriveMode.FIELD_CENTRIC) driveMode = DriveMode.ROBOT_CENTRIC;
            else driveMode = DriveMode.FIELD_CENTRIC;
        }

        if (gm1.isJustPressed(GamepadInput.Back))
            headingOffset = robot.pinpoint.getHeading();

        if (gm1.isJustPressed(GamepadInput.LeftStickButton))
            slow = !slow;

        double inputY = -gm1.getStickPos(GamepadInput.LeftStickY);
        double inputX = gm1.getStickPos(GamepadInput.LeftStickX);
        double inputRotation = gm1.getStickPos(GamepadInput.RightStickX);
        double speed = slow ? 0.3 : 1.0;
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

            double turretDir = -1 * gm2.getStickPos(GamepadInput.LeftStickX);
            int hoodDir = gm2.getDirectionDown(GamepadInput.DpadUp, GamepadInput.DpadDown);
            int rpmDir = gm2.getDirectionJustDown(GamepadInput.DpadRight, GamepadInput.DpadLeft);
            switch (aimMode) {
                case MANUAL: {
                    robot.turret.resetAutoAim();

                    robot.turret.setRotationSpeed(turretDir * TURRET_ADJUSTMENT_STEP);
                    robot.turret.adjustHood(hoodDir * HOOD_ADJUSTMENT_STEP);
                    robot.turret.adjustRpm(rpmDir * RPM_ADJUSTMENT_STEP);

                    break;
                }
                case AUTO_AIM: {
                    robot.turret.autoAim(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY(),
                            robot.pinpoint.getHeading()
                    );

                    robot.turret.adjustHood(hoodDir * HOOD_ADJUSTMENT_STEP);
                    robot.turret.adjustRpm(rpmDir * RPM_ADJUSTMENT_STEP);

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
            if (gm2.isJustPressed(GamepadInput.RightBumper)) {
                shootLookupRecorder.savePending();
            }
            if (gm2.isJustPressed(GamepadInput.LeftBumper)) {
                shootLookupRecorder.discardPending();
            }
            shootLookupRecorder.logToPanels(logger);
        }

        // Intake
        if (robot.intake.isAvailable()) {
            if (gm1.isJustPressed(GamepadInput.RightBumper))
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
