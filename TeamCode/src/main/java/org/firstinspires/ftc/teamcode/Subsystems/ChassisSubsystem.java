package org.firstinspires.ftc.teamcode.Subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;

@Configurable
public class ChassisSubsystem extends Subsystem {
    public static double STRAFE_MULTIPLIER = 1.0;
    public static double DEADZONE = 0.04;

    public static double DRIVE_EXPONENT = 1.3;
    public static double ROTATION_EXPONENT = 1.2;

    public static double ROTATION_SCALE = 0.65;

    private final DcMotorEx frontLeft;
    private final DcMotorEx backLeft;
    private final DcMotorEx frontRight;
    private final DcMotorEx backRight;

    // state
    private double frontLeftPower = 0.0;
    private double backLeftPower = 0.0;
    private double frontRightPower = 0.0;
    private double backRightPower = 0.0;

    public ChassisSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger);
        logger.infoLine("Initializing Chassis subsystem");
        frontLeft = getHardware(DcMotorEx.class, RobotConfig.FRONT_LEFT);
        backLeft = getHardware(DcMotorEx.class, RobotConfig.BACK_LEFT);
        frontRight = getHardware(DcMotorEx.class, RobotConfig.FRONT_RIGHT);
        backRight = getHardware(DcMotorEx.class, RobotConfig.BACK_RIGHT);
    }

    @Override
    public void onInit() {
        frontLeft.setDirection(DcMotorEx.Direction.REVERSE);
        backLeft.setDirection(DcMotorEx.Direction.REVERSE);
        frontRight.setDirection(DcMotorEx.Direction.FORWARD);
        backRight.setDirection(DcMotorEx.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void onLoop() {
        frontLeft.setPower(frontLeftPower);
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }

    @Override
    public void onStop() {
        frontLeftPower = 0.0;
        backLeftPower = 0.0;
        frontRightPower = 0.0;
        backRightPower = 0.0;

        frontLeft.setPower(0.0);
        backLeft.setPower(0.0);
        frontRight.setPower(0.0);
        backRight.setPower(0.0);
    }

    public void driveRobotCentric(double y, double x, double rotation, double speedMultiplier) {
        if (!isAvailable())
            return;

        y = processInput(y, DRIVE_EXPONENT);
        x = processInput(x, DRIVE_EXPONENT);
        rotation = processInput(rotation, ROTATION_EXPONENT) * ROTATION_SCALE;

        setDrivePowers(y, x * STRAFE_MULTIPLIER, rotation, speedMultiplier);
    }

    public void driveFieldCentric(double y, double x, double rotation, double speedMultiplier, double robotHeading) {
        if (!isAvailable())
            return;

        y = processInput(y, DRIVE_EXPONENT);
        x = processInput(x, DRIVE_EXPONENT);
        rotation = processInput(rotation, ROTATION_EXPONENT) * ROTATION_SCALE;

        double cos = Math.cos(-robotHeading);
        double sin = Math.sin(-robotHeading);
        double robotX = x * cos - y * sin;
        double robotY = x * sin + y * cos;

        setDrivePowers(robotY, robotX * STRAFE_MULTIPLIER, rotation, speedMultiplier);
    }

    private void setDrivePowers(double y, double x, double rotation, double speedMultiplier) {
        double fl = y + x + rotation;
        double bl = y - x + rotation;
        double fr = y - x - rotation;
        double br = y + x - rotation;

        double max = Math.max(
                1.0,
                Math.max(
                        Math.max(Math.abs(fl), Math.abs(bl)),
                        Math.max(Math.abs(fr), Math.abs(br))
                )
        );

        speedMultiplier = Algebra.clamp(0.0, 1.0, speedMultiplier);
        frontLeftPower = ((fl / max) * speedMultiplier);
        backLeftPower = ((bl / max) * speedMultiplier);
        frontRightPower = ((fr / max) * speedMultiplier);
        backRightPower = ((br / max) * speedMultiplier);
    }

    public double processInput(double value, double exponent) {
        if (Math.abs(value) < DEADZONE)
            return 0.0;

        double scaled = (Math.abs(value) - DEADZONE) / (1.0 - DEADZONE);
        return Math.copySign(Math.pow(scaled, exponent), value);
    }
}