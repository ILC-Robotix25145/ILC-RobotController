/*
 * Fișier nou:
 * - `MatchTeleOp`: OpMode de TeleOp optimizat pentru meci (controale împărțite clar între Driver 1 și Driver 2)
 *   și telemetrie structurată pentru Driver Station + Panels.
 * - De ce: În `MainTeleOp` unele controale (hood, autoAim, testing) erau amestecate pe `gm1`/`gm2`, iar telemetria era greu de citit rapid.
 * - Înainte vs Acum: Păstrează toate funcționalitățile din `MainTeleOp` (drive, slowMode, intake, flowerIntake, autoAim + rumble, hood, flywheel, testingMode),
 *   dar cu controale curate de meci și telemetrie organizată pe secțiuni în Panels.
 */
package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;

@TeleOp(name = "Match TeleOp", group = "Competition")
public class MatchTeleOp extends CustomOpMode {
    private boolean testingMode = false;
    private boolean slowMode = false;
    private boolean autoAim = false;
    private boolean wasOnTarget = false;
    private boolean wasAutoShooting = false;

    @Override
    public void onLoop() {
        // --- DRIVER 1: Șasiu & Intake ---
        if (gm1.isJustDown(GamepadInput.LeftBumper)) {
            slowMode = !slowMode;
        }
        if (gm1.isJustDown(GamepadInput.RightBumper)) {
            robot.intake.toggle();
        }
        if (gm1.isJustDown(GamepadInput.A)) {
            robot.intake.toggleFlowerIntake();
        }
        if (gm1.isJustDown(GamepadInput.Back)) {
            testingMode = !testingMode;
        }

        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rotation = gamepad1.right_stick_x;
        double speedMultiplier = slowMode ? 0.3 : 1.0;
        robot.chassis.drive(y, x, rotation, speedMultiplier);

        // --- DRIVER 2: Turelă, Hood, Flywheel & Auto-Shoot ---
        if (gm2.isJustDown(GamepadInput.Y) || gm2.isJustDown(GamepadInput.RightStickButton)) {
            autoAim = !autoAim;
        }

        boolean autoShoot = gm2.isDown(GamepadInput.RightBumper);
        boolean aimActive = autoAim || autoShoot;

        if (aimActive) {
            robot.turret.autoAim(
                    robot.pinpoint.getX(),
                    robot.pinpoint.getY(),
                    robot.pinpoint.getHeading()
            );

            boolean onTarget = Math.abs(Math.toDegrees(robot.turret.angleError)) < 2.0;
            if (onTarget && !wasOnTarget) {
                gamepad1.rumble(150);
                gamepad2.rumble(150);
            }
            wasOnTarget = onTarget;

            if (autoShoot) {
                robot.turret.applyShootSpeed(robot.pinpoint.getX(), robot.pinpoint.getY());
                if (onTarget) {
                    robot.intake.setPower(IntakeSubsystem.DESIRED_POWER);
                }
            }
        } else {
            wasOnTarget = false;
            robot.turret.resetAutoAim();
            double turretDir = gm2.getStickPos(GamepadInput.LeftStickX);
            robot.turret.setRotationSpeed(0.5 * turretDir);
        }

        if (wasAutoShooting && !autoShoot) {
            robot.intake.setPower(0.0);
        }
        wasAutoShooting = autoShoot;

        int hoodDir = gm2.getDirectionDown(GamepadInput.DpadUp, GamepadInput.DpadDown);
        if (hoodDir != 0) {
            robot.turret.adjustHood(0.01 * hoodDir);
        }

        int speedDir = gm2.getDirectionJustDown(GamepadInput.DpadRight, GamepadInput.DpadLeft);
        if (speedDir != 0) {
            robot.turret.adjustSpeed(speedDir * 0.02);
        }

        if (testingMode) {
            int intakeDir = gm2.getDirectionJustDown(GamepadInput.RightTrigger, GamepadInput.LeftTrigger);
            if (intakeDir != 0) {
                IntakeSubsystem.DESIRED_POWER = Algebra.clamp(
                        -1.0,
                        1.0,
                        IntakeSubsystem.DESIRED_POWER + intakeDir * 0.1
                );
            }
        }

        // --- TELEMETRIE (Driver Station + Panels) ---
        logger.infoLine("=== MATCH STATUS ===");
        logger.info("Alliance=%s | Start=%s | Slow=%s | AutoAim=%s | Test=%s",
                RobotConfig.ALLIANCE,
                RobotConfig.START_POSITION,
                slowMode ? "ON" : "OFF",
                autoAim ? "ON" : "OFF",
                testingMode ? "ON" : "OFF");

        logger.infoLine("=== CHASSIS & PINPOINT ===");
        logger.info("Drive: y=%.2f x=%.2f rot=%.2f (x%.1f)", y, x, rotation, speedMultiplier);
        logger.info("Pose: X=%.2f Y=%.2f Heading=%.1f°",
                robot.pinpoint.getX(),
                robot.pinpoint.getY(),
                robot.pinpoint.getHeadingDegrees());

        logger.infoLine("=== INTAKE ===");
        logger.info("Power=%.2f | Desired=%.2f", robot.intake.getPower(), IntakeSubsystem.DESIRED_POWER);

        logger.infoLine("=== TURRET ===");
        logger.info("Mode=%s | Angle=%.1f° (%d ticks) | RotPow=%.2f",
                autoAim ? "AUTO" : "MANUAL",
                robot.turret.getTurretAngleDeg(),
                robot.turret.getRotationTicks(),
                robot.turret.getRotationSpeed());
        logger.info("Flywheel=%.2f (%.0f RPM) | Hood=%.4f",
                robot.turret.getSpeed(),
                robot.turret.getFlywheelRpm(),
                robot.turret.getHoodPosition());

        if (autoAim) {
            logger.info("AutoAim: Desired=%.1f° | Actual=%.1f° | Error=%.1f°",
                    Math.toDegrees(robot.turret.desiredAngle),
                    robot.turret.getTurretAngleDeg(),
                    Math.toDegrees(robot.turret.angleError));
        }
    }
}
