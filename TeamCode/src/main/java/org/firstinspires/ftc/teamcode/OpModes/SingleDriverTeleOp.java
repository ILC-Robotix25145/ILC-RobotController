package org.firstinspires.ftc.teamcode.OpModes;

import static org.firstinspires.ftc.teamcode.Robot.Config.TeleOp.READY_ANGLE_TOLERANCE_DEG;
import static org.firstinspires.ftc.teamcode.Robot.Config.TeleOp.READY_RPM_TOLERANCE;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Robot.Config;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.EnumCycler;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.World;

@TeleOp(name = "Single Driver TeleOp")
public class SingleDriverTeleOp extends CustomOpMode {
    static final double SPEED_SLOW = 0.8;
    static final long RPM_HOLD_DELAY_MS = 300;
    static final double RPM_HOLD_RATE = 1000.0;
    static final int READY_RUMBLE_MS = 200;
    boolean slow = false;

    private long lastLoopTimeNs = 0;
    private long rpmHoldStartNs = 0;
    private int rpmHoldDir = 0;
    private boolean wasReadyToShoot = false;

    enum DriveMode { ROBOT_CENTRIC, FIELD_CENTRIC }
    EnumCycler<DriveMode> driveMode = new EnumCycler<>(DriveMode.class, DriveMode.ROBOT_CENTRIC);
    double headingOffset = 0.0;

    enum AimMode { AUTO_AIM, AUTO_SHOOT }
    EnumCycler<AimMode> aimMode = new EnumCycler<>(AimMode.class, AimMode.AUTO_AIM);

    @Override
    protected void onLoop() {
        // Chassis
        if (gm1.isJustPressed(Config.TeleOp.INPUT_TOGGLE_DRIVE_MODE))
            driveMode.cycle();

        if (gm1.isJustPressed(GamepadInput.Back))
            headingOffset = robot.pinpoint.getHeading();

        if (gm1.isJustPressed(GamepadInput.Start))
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
                "Chassis: x=%.2f y=%.2f rotation=%.2f driveMode=%s slow=%b",
                inputX, inputY, inputRotation, driveMode.get().toString(), slow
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
            int aimModeDir = gm1.getDirectionJustPressed(Config.TeleOp.INPUT_NEXT_AIM_MODE, Config.TeleOp.INPUT_PREV_AIM_MODE);
            aimMode.cycle(aimModeDir);

            long nowNs = System.nanoTime();
            double dt = lastLoopTimeNs == 0 ? 0.0 : Math.min((nowNs - lastLoopTimeNs) / 1e9, 0.1);
            lastLoopTimeNs = nowNs;

            int hoodDir = gm1.getDirectionJustPressed(Config.TeleOp.INPUT_AIM_HOOD_UP, Config.TeleOp.INPUT_AIM_HOOD_DOWN);
            int rpmDirJust = gm1.getDirectionJustPressed(Config.TeleOp.INPUT_AIM_INC_RPM, Config.TeleOp.INPUT_AIM_DEC_RPM);
            int rpmDirHeld = gm1.getDirectionPressed(Config.TeleOp.INPUT_AIM_INC_RPM, Config.TeleOp.INPUT_AIM_DEC_RPM);

            if (rpmDirHeld == 0) {
                rpmHoldDir = 0;
                rpmHoldStartNs = 0;
            } else if (rpmDirHeld != rpmHoldDir) {
                rpmHoldDir = rpmDirHeld;
                rpmHoldStartNs = nowNs;
            }

            switch (aimMode.get()) {
                case AUTO_AIM: {
                    if (robot.pinpoint.isAvailable()) {
                        robot.turret.autoAim(
                                robot.pinpoint.getX(),
                                robot.pinpoint.getY(),
                                robot.pinpoint.getHeading()
                        );
                    }

                    robot.turret.adjustHood(hoodDir * Config.TeleOp.STEP_HOOD_ADJUSTMENT);
                    if (rpmDirJust != 0) {
                        robot.turret.adjustRpm(rpmDirJust * Config.TeleOp.STEP_RPM_ADJUSTMENT);
                    } else if (rpmDirHeld != 0 && (nowNs - rpmHoldStartNs) >= RPM_HOLD_DELAY_MS * 1_000_000L) {
                        robot.turret.adjustRpm(rpmDirHeld * RPM_HOLD_RATE * dt);
                    }
                    if (gm2.isJustPressed(Config.TeleOp.INPUT_TOGGLE_FLYWHEEL)) {
                        if (robot.turret.getFlywheelPower() == 0)
                            robot.turret.setFlywheelRPM(Config.TeleOp.FLYWHEEL_RPM);
                        else
                            robot.turret.setFlywheelRPM(0);
                    }
                    break;
                }
                case AUTO_SHOOT: {
                    if (robot.pinpoint.isAvailable()) {
                        robot.turret.autoAim(
                                robot.pinpoint.getX(),
                                robot.pinpoint.getY(),
                                robot.pinpoint.getHeading()
                        );
                        robot.turret.autoShoot(
                                robot.pinpoint.getX(),
                                robot.pinpoint.getY()
                        );
                    }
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

            boolean readyToShoot = robot.pinpoint.isAvailable()
                    && robot.turret.isFlywheelAtSpeed(READY_RPM_TOLERANCE)
                    && Math.abs(Math.toDegrees(robot.turret.angleError)) <= READY_ANGLE_TOLERANCE_DEG;
            if (readyToShoot && !wasReadyToShoot) {
                gamepad1.rumble(READY_RUMBLE_MS);
            }
            wasReadyToShoot = readyToShoot;
            telemetry.addData("READY TO SHOOT", readyToShoot ? "YES" : "no");
        } else {
            wasReadyToShoot = false;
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

        // Net (mapped to Y on single gamepad to avoid conflict with Slow mode on X)
        if (robot.net.isAvailable()) {
            if (gm1.isJustPressed(GamepadInput.Y))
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
