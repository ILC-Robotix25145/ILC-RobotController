package org.firstinspires.ftc.teamcode.OpModes.Rescue;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Configurable
@Autonomous(name = "Move Forward", group = "Rescue")
public class AutoMoveForward extends LinearOpMode {
    private DcMotor frontLeft, backLeft, frontRight, backRight;

    public static double DRIVE_POWER = 0.4;
    public static double DRIVE_TIME = 0.5;

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        DcMotor[] motors = {
                frontLeft, backLeft, frontRight, backRight
        };

        for (DcMotor motor : motors) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setPower(0);
        }

        while (!isStarted() && !isStopRequested()) {

            telemetry.addLine("TIMED FORWARD AUTO");
            telemetry.addData("Drive Power", "%.2f", DRIVE_POWER);
            telemetry.addData("Drive Time", "%.2f seconds", DRIVE_TIME);
            telemetry.addLine("Adjust values in FTC Dashboard");
            telemetry.update();

            idle();
        }

        if (opModeIsActive()) {
            driveForward();
        }
    }

    private void driveForward() {
        double power = Math.max(-1.0, Math.min(1.0, DRIVE_POWER));
        long duration = (long) (Math.max(0, DRIVE_TIME) * 1000);

        frontLeft.setPower(power);
        backLeft.setPower(power);
        frontRight.setPower(power);
        backRight.setPower(power);

        long startTime = System.currentTimeMillis();

        while (opModeIsActive() &&
                System.currentTimeMillis() - startTime < duration) {

            double elapsed =
                    (System.currentTimeMillis() - startTime) / 1000.0;

            telemetry.addData("Power", "%.2f", power);
            telemetry.addData("Elapsed", "%.2f s", elapsed);
            telemetry.addData("Target", "%.2f s", DRIVE_TIME);
            telemetry.update();

            idle();
        }

        stopMotors();
    }

    private void stopMotors() {
        frontLeft.setPower(0);
        backLeft.setPower(0);
        frontRight.setPower(0);
        backRight.setPower(0);
    }

}
