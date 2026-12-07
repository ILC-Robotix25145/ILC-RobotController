package org.firstinspires.ftc.teamcode.OpModes.Rescue;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "Move Forward", group = "Rescue")
public class AutoMoveForward extends LinearOpMode {

    private DcMotor frontLeft, backLeft, frontRight, backRight;
    private IMU imu;

    private static final double MAX_POWER = 0.4;
    private static final double MIN_POWER = 0.12;
    private static final double HEADING_KP = 0.8;
    private static final double MAX_TURN = 0.15;

    private static final double COUNTS_PER_INCH = 45.0;
    private static final double TOLERANCE = 0.5;

    private double distance = 24.0;

    @Override
    public void runOpMode() {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        DcMotor[] motors = { frontLeft, backLeft, frontRight, backRight };

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        for (DcMotor motor : motors) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientation =
                new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.UP,
                        RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                );

        imu.initialize(new IMU.Parameters(orientation));

        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.dpad_up) {
                distance = Math.min(120, distance + 1);
                sleep(150);
            }
            if (gamepad1.dpad_down) {
                distance = Math.max(1, distance - 1);
                sleep(150);
            }

            telemetry.addData("Distance", "%.1f inches", distance);
            telemetry.addLine("D-pad UP/DOWN to adjust");
            telemetry.addLine("Press START to drive");
            telemetry.update();

            idle();
        }

        if (opModeIsActive()) {
            driveForward(distance);
        }
    }

    private void driveForward(double inches) {
        imu.resetYaw();

        double startHeading = 0;

        while (opModeIsActive()) {
            double counts = (
                    Math.abs(frontLeft.getCurrentPosition()) +
                    Math.abs(backLeft.getCurrentPosition()) +
                    Math.abs(frontRight.getCurrentPosition()) +
                    Math.abs(backRight.getCurrentPosition())
            ) / 4.0;

            double traveled = counts / COUNTS_PER_INCH;
            double remaining = inches - traveled;

            if (remaining <= TOLERANCE) {
                break;
            }

            double forwardPower = Math.max(MIN_POWER, Math.min(MAX_POWER, remaining * 0.12));
            double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
            double headingError = AngleUnit.normalizeRadians(startHeading - heading);
            double correction = Math.max(-MAX_TURN, Math.min(MAX_TURN, HEADING_KP * headingError));

            frontLeft.setPower(forwardPower - correction);
            backLeft.setPower(forwardPower - correction);
            frontRight.setPower(forwardPower + correction);
            backRight.setPower(forwardPower + correction);

            telemetry.addData("Distance", "%.1f / %.1f", traveled, inches);
            telemetry.addData("Remaining", "%.1f", remaining);
            telemetry.addData("Heading", "%.2f degrees", Math.toDegrees(heading));

            telemetry.update();

            idle();
        }

        frontLeft.setPower(0);
        backLeft.setPower(0);
        frontRight.setPower(0);
        backRight.setPower(0);
    }
}
