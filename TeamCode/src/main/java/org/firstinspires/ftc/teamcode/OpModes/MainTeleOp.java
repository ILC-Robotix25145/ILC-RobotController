/*
 * Modificări:
 * - Adăugat `wasOnTarget` și `gamepad1.rumble(150)` când `autoAim` are eroarea sub `2.0°`.
 * - De ce: Driverul să primească feedback tactil când turela e pe țintă, fără să se uite la telefon.
 * - Înainte vs Acum: Înainte nu exista feedback pe gamepad; acum vibrează scurt o singură dată la intrarea pe țintă.
 */
package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.World;

@TeleOp(name = "Main TeleOp")
public class MainTeleOp extends CustomOpMode {
    boolean testingMode = false;
    boolean slowMode = false;
    boolean autoAim = false;
    boolean wasOnTarget = false;

    @Override
    public void onLoop() {
        if (gm1.isJustDown(GamepadInput.LeftBumper))
            robot.intake.toggle();
        logger.debug("Intake: power=%.2f DESIRED_POWER=%.2f", robot.intake.getPower(), IntakeSubsystem.DESIRED_POWER);

        if (gm1.isJustDown(GamepadInput.LeftStickButton))
            slowMode = !slowMode;
        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rotation = gamepad1.right_stick_x;
        double speedMultiplier = slowMode ? 0.3 : 1.0;
        robot.chassis.drive(y, x, rotation, speedMultiplier);
        logger.debug(
                "Chassis: y=%.2f x=%.2f rotation=%.2f",
                y, x, rotation
        );

        int hoodDir = gm1.getDirectionDown(GamepadInput.DpadUp, GamepadInput.DpadDown);
        robot.turret.adjustHood(0.01 * hoodDir);
        logger.debug(
                "Turret: speed=%.2f, hood=%.4f, velocity=%.2f ticks/s (%.0f RPM)",
                robot.turret.getSpeed(),
                robot.turret.getHoodPosition(),
                robot.turret.getFlywheelVelocity(),
                robot.turret.getFlywheelRpm()
        );


        logger.debug(
                "Pinpoint: X=%.2f cm, Y=%.2f cm, Heading=%.2f°",
                robot.pinpoint.getX(),
                robot.pinpoint.getY(),
                robot.pinpoint.getHeadingDegrees()
        );

        if (gm1.isJustDown(GamepadInput.RightStickButton))
            autoAim = !autoAim;
        if (autoAim) {
            robot.turret.autoAim(robot.pinpoint.getX(), robot.pinpoint.getY(), robot.pinpoint.getHeading());
        } else {
            robot.turret.resetAutoAim();

            double turretDir = gm2.getStickPos(GamepadInput.LeftStickX);
            robot.turret.setRotationSpeed(0.5 * turretDir);
        }
        logger.debug(
                "Turret: Ticks=%d | Angle=%.2f° | Power=%.3f | Mode=%s",
                robot.turret.getRotationTicks(),
                robot.turret.getTurretAngleDeg(),
                robot.turret.getRotationSpeed(),
                autoAim ? "AUTO" : "MANUAL"
        );
        if (autoAim) {
            boolean onTarget = Math.abs(Math.toDegrees(robot.turret.angleError)) < 2.0;
            if (onTarget && !wasOnTarget) {
                gamepad1.rumble(150);
            }
            wasOnTarget = onTarget;

            logger.debug(
                    "AutoAim: Desired=%.2f° | Actual=%.2f° | Error=%.2f°",
                    Math.toDegrees(robot.turret.desiredAngle),
                    robot.turret.getTurretAngleDeg(),
                    Math.toDegrees(robot.turret.angleError)
            );
        } else {
            wasOnTarget = false;
        }

        if (gm2.isJustDown(GamepadInput.LeftTrigger)) {
            robot.intake.toggleFlowerIntake();
        }

        if (gm1.isJustDown(GamepadInput.Back))
            testingMode = !testingMode;
        if (testingMode) {
            logger.infoLine("==== Testing Mode ====");

            int speedDir = gm1.getDirectionJustDown(GamepadInput.DpadRight, GamepadInput.DpadLeft);
            robot.turret.adjustSpeed(speedDir * 0.02);

            int intakeDir = gm1.getDirectionJustDown(GamepadInput.RightTrigger, GamepadInput.LeftTrigger);
            IntakeSubsystem.DESIRED_POWER = Algebra.clamp(-1.0, 1.0, IntakeSubsystem.DESIRED_POWER + intakeDir * 0.1);
        }
    }
}
