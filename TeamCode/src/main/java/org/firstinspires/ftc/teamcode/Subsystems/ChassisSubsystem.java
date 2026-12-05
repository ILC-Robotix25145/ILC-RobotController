package org.firstinspires.ftc.teamcode.Subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;

@Configurable
public class ChassisSubsystem extends Subsystem {
    public static double STRAFE_MULTIPLIER = 1.0;
    public static double DEADZONE = 0.08;
    public static double ROTATION_SCALE = 0.4;
    public static final double DRIVE_EXPONENT = 2.0;
    public static final double ROTATION_EXPONENT = 2.0;

    public static double BRAKE_POWER = 0.8;
    public static double BRAKE_TIME = 0.4;
    public static double BRAKE_MIN_VELOCITY = 30;
    public static double BRAKE_KP = 0.001;

    private final DcMotor frontLeft;
    private final DcMotor backLeft;
    private final DcMotor frontRight;
    private final DcMotor backRight;

    private double frontLeftPower = 0.0;
    private double backLeftPower = 0.0;
    private double frontRightPower = 0.0;
    private double backRightPower = 0.0;

    private boolean wasMoving = false;
    private boolean braking = false;
    private long brakeStart = 0;

    public ChassisSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger);
        logger.infoLine("Initializing Chassis subsystem");
        frontLeft = getHardware(DcMotor.class, RobotConfig.FRONT_LEFT);
        backLeft = getHardware(DcMotor.class, RobotConfig.BACK_LEFT);
        frontRight = getHardware(DcMotor.class, RobotConfig.FRONT_RIGHT);
        backRight = getHardware(DcMotor.class, RobotConfig.BACK_RIGHT);
    }

    @Override
    public void onInit() {
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    @Override
    public void onLoop() {
        if (braking) {
            boolean timedOut = (System.nanoTime() - brakeStart) / 1e9 > BRAKE_TIME;
            if (timedOut || !applyActiveBrake()) {
                braking = false;
            }

        }

        if (!braking) {
            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);
        }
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

        braking = false;
        wasMoving = false;
    }

    private boolean applyActiveBrake() {
        DcMotor[] motors = { frontLeft, backLeft, frontRight, backRight };
        boolean stillMoving = false;

        for (DcMotor m : motors) {
            double v = ((DcMotorEx) m).getVelocity();
            if (Math.abs(v) > BRAKE_MIN_VELOCITY) {
                double p = Math.min(BRAKE_POWER, Math.abs(v) * BRAKE_KP);
                m.setPower(-Math.signum(v) * p);
                stillMoving = true;
            } else {
                m.setPower(0.0);
            }
        }
        return stillMoving;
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

    public double processInput(double value, double exponent) {
        if (Math.abs(value) < DEADZONE)
            return 0.0;

        double scaled = (Math.abs(value) - DEADZONE) / (1.0 - DEADZONE);
        return Math.copySign(Math.pow(scaled, exponent), value);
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

        frontLeftPower = fl / max * speedMultiplier;
        backLeftPower = bl / max * speedMultiplier;
        frontRightPower = fr / max * speedMultiplier;
        backRightPower = br / max * speedMultiplier;

        boolean moving = fl != 0 || bl != 0 || fr != 0 || br != 0;
        if (wasMoving && !moving) {
            braking = true;
            brakeStart = System.nanoTime();
        } else if (moving) {
            braking = false;
        }
        wasMoving = moving;
    }
}