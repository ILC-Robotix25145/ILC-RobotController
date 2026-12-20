package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot.Config;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.EnumCycler;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.ShootLookupRecorder;
import org.firstinspires.ftc.teamcode.Util.World;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends CustomOpMode {
    static final double SPEED_SLOW = 0.8;
    static final double FLYWHEEL_REVERSE_POWER = -0.6;
    static final long RPM_HOLD_DELAY_MS = 300;
    static final double RPM_HOLD_RATE = 1000.0;
    boolean slow = false;

    private long lastLoopTimeNs = 0;
    private long rpmHoldStartNs = 0;
    private int rpmHoldDir = 0;

    enum DriveMode { ROBOT_CENTRIC, FIELD_CENTRIC }
    EnumCycler<DriveMode> driveMode = new EnumCycler<>(DriveMode.class, DriveMode.ROBOT_CENTRIC);
    double headingOffset = 0.0;

    enum AimMode { MANUAL, AUTO_AIM, AUTO_SHOOT }
    EnumCycler<AimMode> aimMode = new EnumCycler<>(AimMode.class, AimMode.MANUAL);
    AimMode lastAimMode = AimMode.MANUAL;

    private final ShootLookupRecorder shootLookupRecorder = new ShootLookupRecorder();

    @Override
    protected void onLoop() {
        // Chassis
        if (gm1.isJustPressed(Config.TeleOp.INPUT_TOGGLE_DRIVE_MODE))
            driveMode.cycle();

        if (gm1.isJustPressed(GamepadInput.Back))
            headingOffset = robot.pinpoint.getHeading();

        if (gm1.isJustPressed(GamepadInput.Y))
            slow = !slow;

        double inputY = -gm1.getStickPos(Config.TeleOp.INPUT_Y_STICK);
        double inputX = gm1.getStickPos(Config.TeleOp.INPUT_X_STICK);
        double inputRotation = gm1.getStickPos(Config.TeleOp.INPUT_ROTATION_STICK);
        double speed = slow ? SPEED_SLOW : Config.TeleOp.SPEED_NORMAL;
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
                    robot.pinpoint.getHeadingDegrees(),
                    Algebra.distance(robotX, robotY, World.getTargetX(robotX), World.getTargetY(robotY))
            );
        }

        // Turret
        if (robot.turret.isAvailable()) {
            int aimModeDir = gm2.getDirectionJustPressed(Config.TeleOp.INPUT_NEXT_AIM_MODE, Config.TeleOp.INPUT_PREV_AIM_MODE);
            aimMode.cycle(aimModeDir);
            if (!robot.pinpoint.isAvailable()) {
                aimMode.set(AimMode.MANUAL);
                robot.turret.resetAutoAim();
            }

            if (lastAimMode == AimMode.AUTO_SHOOT && aimMode.get() != AimMode.AUTO_SHOOT) {
                robot.turret.setFlywheelRPM(0);
            }
            lastAimMode = aimMode.get();

            long nowNs = System.nanoTime();
            double dt = lastLoopTimeNs == 0 ? 0.0 : Math.min((nowNs - lastLoopTimeNs) / 1e9, 0.1);
            lastLoopTimeNs = nowNs;

            double turretDir = -1 * gm2.getStickPos(Config.TeleOp.AIM_STICK_INPUT);
            int hoodDir = gm2.getDirectionPressed(Config.TeleOp.INPUT_AIM_HOOD_UP, Config.TeleOp.INPUT_AIM_HOOD_DOWN);
            int rpmDirJust = gm2.getDirectionJustPressed(Config.TeleOp.INPUT_AIM_INC_RPM, Config.TeleOp.INPUT_AIM_DEC_RPM);
            int rpmDirHeld = gm2.getDirectionPressed(Config.TeleOp.INPUT_AIM_INC_RPM, Config.TeleOp.INPUT_AIM_DEC_RPM);

            if (rpmDirHeld == 0) {
                rpmHoldDir = 0;
                rpmHoldStartNs = 0;
            } else if (rpmDirHeld != rpmHoldDir) {
                rpmHoldDir = rpmDirHeld;
                rpmHoldStartNs = nowNs;
            }

            double rpmDelta = 0.0;
            if (rpmDirJust != 0) {
                rpmDelta = rpmDirJust * Config.TeleOp.STEP_RPM_ADJUSTMENT;
            } else if (rpmDirHeld != 0 && (nowNs - rpmHoldStartNs) >= RPM_HOLD_DELAY_MS * 1_000_000L) {
                rpmDelta = rpmDirHeld * RPM_HOLD_RATE * dt;
            }

            switch (aimMode.get()) {
                case MANUAL: {
                    robot.turret.resetAutoAim();

                    robot.turret.setRotationSpeed(turretDir * Config.TeleOp.STEP_TURRET_ADJUSTMENT);
                    robot.turret.adjustHood(hoodDir * Config.TeleOp.STEP_HOOD_ADJUSTMENT);
                    robot.turret.adjustRpm(rpmDelta);

                    if (gm2.isJustPressed(Config.TeleOp.INPUT_TOGGLE_FLYWHEEL)) {
                        if (robot.turret.getFlywheelPower() == 0)
                            robot.turret.setFlywheelRPM(Config.TeleOp.FLYWHEEL_RPM);
                        else
                            robot.turret.setFlywheelRPM(0);
                    }

                    break;
                }
                case AUTO_AIM: {
                    robot.turret.autoAim(
                            robot.pinpoint.getX(),
                            robot.pinpoint.getY(),
                            robot.pinpoint.getHeading()
                    );

                    robot.turret.adjustHood(hoodDir * Config.TeleOp.STEP_HOOD_ADJUSTMENT);
                    robot.turret.adjustRpm(rpmDelta);
                    if (gm2.isJustPressed(Config.TeleOp.INPUT_TOGGLE_FLYWHEEL)) {
                        if (robot.turret.getFlywheelPower() == 0)
                            robot.turret.setFlywheelRPM(Config.TeleOp.FLYWHEEL_RPM);
                        else
                            robot.turret.setFlywheelRPM(0);
                    }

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

            if (gm2.isPressed(GamepadInput.B)) {
                robot.turret.setFlywheelOverridePower(FLYWHEEL_REVERSE_POWER);
            } else {
                robot.turret.clearFlywheelOverride();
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

        // Intake (no flower toggle)
        if (robot.intake.isAvailable()) {
            int intakeDir = gm1.getDirectionPressed(Config.TeleOp.INPUT_INTAKE_IN, Config.TeleOp.INPUT_INTAKE_OUT);
            if (intakeDir != 0) {
                robot.intake.setBallIntakeDir(intakeDir);
                robot.intake.ballIntakeOn();
            } else {
                robot.intake.ballIntakeOff();
            }

            logger.debug(
                    "Intake: power=%.2f",
                    robot.intake.getBallIntakePower()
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
