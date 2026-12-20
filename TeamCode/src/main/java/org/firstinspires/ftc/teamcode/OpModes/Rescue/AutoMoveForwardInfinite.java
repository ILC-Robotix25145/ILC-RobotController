
package org.firstinspires.ftc.teamcode.OpModes.Rescue;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Configurable
@Autonomous(name = "Move Forward Infinite", group = "Rescue")
public class AutoMoveForwardInfinite extends LinearOpMode {
    private DcMotor frontLeft, backLeft, frontRight, backRight;

    public static double DRIVE_POWER = 0.4;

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

        DcMotor[] motors = { frontLeft, backLeft, frontRight, backRight };

        for (DcMotor motor : motors) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setPower(0);
        }

        telemetry.addLine("MOVE FORWARD INFINITE");
        telemetry.addLine("Will drive continuously until STOP.");
        telemetry.addData("Drive Power", "%.2f", DRIVE_POWER);
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            driveForwardInfinite();
        }

        stopMotors();
    }

    private void driveForwardInfinite() {
        while (opModeIsActive()) {
            double power = Math.max(-1.0, Math.min(1.0, DRIVE_POWER));

            frontLeft.setPower(power);
            backLeft.setPower(power);
            frontRight.setPower(power);
            backRight.setPower(power);

            telemetry.addLine("DRIVING FORWARD");
            telemetry.addData("Drive Power", "%.2f", power);
            telemetry.addLine("Press STOP to end.");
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
