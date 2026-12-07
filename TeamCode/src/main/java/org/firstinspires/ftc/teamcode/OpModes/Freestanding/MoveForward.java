package org.firstinspires.ftc.teamcode.OpModes.Freestanding;

import static org.firstinspires.ftc.teamcode.Util.Algebra.clamp;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Subsystems.PinpointSubsystem;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.World;

@Autonomous(name = "Move Forward (Pinpoint)", group = "Rescue")
public class MoveForward extends LinearOpMode {

    private DcMotor frontLeft;
    private DcMotor backLeft;
    private DcMotor frontRight;
    private DcMotor backRight;

    private PinpointSubsystem pinpointSubsystem;

    private static final double HEADING_KP = 0.8;
    private static final double MAX_TURN_CORRECTION = 0.15;
    private static final double MAX_POWER = 0.4;
    private static final double MIN_POWER = 0.12;
    private static final double POSITION_TOLERANCE_INCHES = 0.5;
    private static final double DISTANCE_STEP = 1.0;
    private static final double MIN_DISTANCE = 1.0;
    private static final double MAX_DISTANCE = 120.0;

    private double distanceInches = 24.0;

    @Override
    public void runOpMode() {
        frontLeft  = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_LEFT);
        backLeft   = hardwareMap.get(DcMotor.class, RobotConfig.BACK_LEFT);
        frontRight = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_RIGHT);
        backRight  = hardwareMap.get(DcMotor.class, RobotConfig.BACK_RIGHT);

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        setDrivePower(0);

        Logger logger = new Logger(telemetry);

        pinpointSubsystem = new PinpointSubsystem(hardwareMap, logger);
        pinpointSubsystem.onInit();

        telemetry.addLine("Configure driving distance");
        telemetry.addLine("D-pad UP: Increase distance");
        telemetry.addLine("D-pad DOWN: Decrease distance");
        telemetry.addLine("Press START to drive");

        World.clearEndPose();

        while (!isStarted() && !isStopRequested()) {

            if (gamepad1.dpad_up) {
                distanceInches += DISTANCE_STEP;
                sleep(150);
            }

            if (gamepad1.dpad_down) {
                distanceInches -= DISTANCE_STEP;
                sleep(150);
            }

            distanceInches = Math.max(
                    MIN_DISTANCE,
                    Math.min(MAX_DISTANCE, distanceInches)
            );

            telemetry.addData("Selected distance", "%.1f inches", distanceInches);
            telemetry.update();

            idle();
        }

        if (opModeIsActive()) {
            driveForward(distanceInches);
        }

        setDrivePower(0);
    }


    private void driveForward(double distanceInches) {
        pinpointSubsystem.onLoop();

        double startX = pinpointSubsystem.getX();
        double startY = pinpointSubsystem.getY();
        double startHeading = pinpointSubsystem.getHeading();

        long startTime = System.currentTimeMillis();
        long timeoutMs = 8000;

        while (opModeIsActive() && System.currentTimeMillis() - startTime < timeoutMs) {

            pinpointSubsystem.onLoop();

            double x = pinpointSubsystem.getX();
            double y = pinpointSubsystem.getY();
            double heading = pinpointSubsystem.getHeading();

            World.saveEndPose(x, y, heading);

            double dx = x - startX;
            double dy = y - startY;

            double traveled = dx * Math.cos(startHeading) + dy * Math.sin(startHeading);

            double remaining = distanceInches - traveled;

            if (remaining <= POSITION_TOLERANCE_INCHES) {
                break;
            }

            double forwardPower = Math.min(
                    MAX_POWER,
                    Math.max(MIN_POWER, remaining * 0.12)
            );

            double headingError = AngleUnit.normalizeRadians(startHeading - heading);

            double turnCorrection = clamp(
                    HEADING_KP * headingError,
                    -MAX_TURN_CORRECTION,
                    MAX_TURN_CORRECTION
            );

            setDrivePower(
                    forwardPower - turnCorrection,
                    forwardPower - turnCorrection,
                    forwardPower + turnCorrection,
                    forwardPower + turnCorrection
            );

            telemetry.addData("X", x);
            telemetry.addData("Y", y);
            telemetry.addData("Traveled", traveled);
            telemetry.addData("Remaining", remaining);
            telemetry.addData("Heading error (rad)", headingError);
            telemetry.update();

            idle();
        }

        setDrivePower(0);
    }

    private void setDrivePower(double power) {
        setDrivePower(power, power, power, power);
    }

    private void setDrivePower(
            double frontLeftPower,
            double backLeftPower,
            double frontRightPower,
            double backRightPower) {
        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }
}
