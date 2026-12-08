package org.firstinspires.ftc.teamcode.Robot.Subsystems;

import static org.firstinspires.ftc.teamcode.Global.RobotConfig.Turret.FLYWHEEL_MAX_TPS;
import static org.firstinspires.ftc.teamcode.Global.RobotConfig.Turret.HOOD_CENTER;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.PolynomialFitter;
import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.PIDController;
import org.firstinspires.ftc.teamcode.Global.World;

@Configurable
public class TurretSubsystem extends Subsystem {
    public final DcMotorEx flywheelMotor1;
    public final DcMotorEx flywheelMotor2;
    private final DcMotorEx rotationMotor;
    private final Servo hoodServo;

    public TurretSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger, Requirement.OPTIONAL);
        logger.infoLine("Initializing Turret Subsystem");
        flywheelMotor1 = getHardware(DcMotorEx.class, RobotConfig.Motors.TURRET_MOTOR);
        flywheelMotor2 = getHardware(DcMotorEx.class, RobotConfig.Motors.TURRET_MOTOR1);
        rotationMotor = getHardware(DcMotorEx.class, RobotConfig.Motors.ROTATION_MOTOR);
        hoodServo = getHardware(Servo.class, RobotConfig.Motors.HOOD_SERVO);
    }

    @Override
    public void onInit() {
        flywheelMotor1.setDirection(DcMotor.Direction.REVERSE);
        flywheelMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotor1.setPower(0.0);
        flywheelMotor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotor1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        flywheelMotor2.setDirection(DcMotor.Direction.FORWARD);
        flywheelMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotor2.setPower(0.0);
        flywheelMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        flywheelPID.setMaxIntegralOuput(0.15);

        rotationMotor.setDirection(DcMotor.Direction.REVERSE);
        rotationMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rotationMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rotationMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        hoodServo.setDirection(Servo.Direction.FORWARD);
        setHoodPosition(hoodPosition);
    }

    @Override
    public void onLoop() {
        rotationPID.setPID(RobotConfig.Turret.ROT_KP, RobotConfig.Turret.ROT_KI, RobotConfig.Turret.ROT_KD);
        flywheelPID.setPID(RobotConfig.Turret.FLY_KP, RobotConfig.Turret.FLY_KI, RobotConfig.Turret.FLY_KD);

        flywheelPower = computeFlywheelPower();
        flywheelMotor1.setPower(flywheelPower);
        flywheelMotor2.setPower(flywheelPower);
        rotationMotor.setPower(rotationSpeed);
    }

    @Override
    public void onStop() {
        targetRpm = 0.0;
        flywheelPower = 0.0;
        rotationSpeed = 0.0;
        flywheelMotor1.setPower(0.0);
        flywheelMotor2.setPower(0.0);
        rotationMotor.setPower(0.0);
    }

    // Aiming
    public double desiredAngle;
    public double angleError;

    public void autoAim(double robotX, double robotY, double robotHeading) {
        if (!isAvailable())
            return;

        double dx = World.getTargetX(robotX) - robotX;
        double dy = World.getTargetY(robotY) - robotY;

        double angleToTarget = Math.atan2(dy, dx);
        desiredAngle = angleToTarget - robotHeading;
        desiredAngle = Math.atan2(Math.sin(desiredAngle), Math.cos(desiredAngle));

        double currentAngle = getTurretAngle();

        angleError = desiredAngle - currentAngle;
        angleError = Math.atan2(Math.sin(angleError), Math.cos(angleError));

        double power = rotationPID.calculate(angleError, 0);
        setRotationSpeed(power);
    }

    public void resetAutoAim() {
        rotationPID.reset();
        rotationSpeed = 0;
    }

    public void resetAutoShoot() {
        flywheelPID.reset();
        setFlywheelRPM(0);
    }

    // Rotation
    private static final double MIN_ANGLE = Math.toRadians(RobotConfig.Turret.MIN_ANGLE_DEG);
    private static final double MAX_ANGLE = Math.toRadians(RobotConfig.Turret.MAX_ANGLE_DEG);

    private double rotationSpeed = 0.0;
    public final PIDController rotationPID = new PIDController(RobotConfig.Turret.ROT_KP, RobotConfig.Turret.ROT_KI, RobotConfig.Turret.ROT_KD);

    public int getRotationTicks() {
        return rotationMotor.getCurrentPosition();
    }

    public double getRotationSpeed() {
        return rotationSpeed;
    }

    public double getTurretAngle() {
        return rotationMotor.getCurrentPosition() * 2.0 * Math.PI / RobotConfig.Turret.TURRET_TICKS_PER_REV;
    }

    public double getTurretAngleDeg() {
        return Math.toDegrees(getTurretAngle());
    }

    public void setRotationSpeed(double value) {
        if (!isAvailable())
            return;

        double currentAngle = getTurretAngle();
        if (currentAngle >= MAX_ANGLE && value > 0)
            value = 0;
        if (currentAngle <= MIN_ANGLE && value < 0)
            value = 0;

        rotationSpeed = Algebra.clamp(-1.0, 1.0, value);
    }

    // Flywheel
    private static final double FLYWHEEL_TICKS_PER_REV = RobotConfig.Turret.TICKS_PER_MOTOR_REV * RobotConfig.Turret.FLYWHEEL_GEAR_RATIO;
    private static final double FLYWHEEL_KF = 1.0 / FLYWHEEL_MAX_TPS;
    private final PIDController flywheelPID = new PIDController(RobotConfig.Turret.FLY_KP,  RobotConfig.Turret.FLY_KI, RobotConfig.Turret.FLY_KD);

    private double targetRpm = 0.0;
    private double flywheelPower = 0.0;

    // Viteza absoluta in ticks/s
    public double getFlywheelVelocity() {
        double v1 = Math.abs(flywheelMotor1.getVelocity());
        double v2 = Math.abs(flywheelMotor2.getVelocity());
        if (v2 < 0.5 * v1)
            return v1;
        return (v1 + v2) / 2.0;
    }

    public double getFlywheelRpm() {
        return getFlywheelVelocity() * 60.0 / FLYWHEEL_TICKS_PER_REV;
    }

    public double getTargetRpm() {
        return targetRpm;
    }

    public double getFlywheelPower() {
        return flywheelPower;
    }

    public void setFlywheelRPM(double rpm) {
        if (!isAvailable())
            return;

        targetRpm = Math.max(0.0, rpm);
    }

    public void adjustRpm(double increment) {
        if (increment == 0)
            return;

        setFlywheelRPM(targetRpm + increment);
    }

    public boolean isFlywheelAtSpeed(double toleranceRpm) {
        return targetRpm > 0 && Math.abs(getFlywheelRpm() - targetRpm) <= toleranceRpm;
    }

    private double computeFlywheelPower() {
        double targetTps = targetRpm * FLYWHEEL_TICKS_PER_REV / 60.0;
        if (targetTps <= 0) {
            flywheelPID.reset();
            return 0.0;
        }

        double power = FLYWHEEL_KF * targetTps + flywheelPID.calculate(targetTps, getFlywheelVelocity());
        return Algebra.clamp(0.0, 1.0, power);
    }

    // Hood


    private double hoodPosition = 0.0;

    public double getHoodPosition() {
        return hoodPosition;
    }

    public void setHoodPosition(double pos) {
        if (!isAvailable())
            return;

        hoodPosition = Algebra.clamp(
                RobotConfig.Turret.HOOD_CENTER - RobotConfig.Turret.HOOD_RANGE / 2.0,
                RobotConfig.Turret.HOOD_CENTER + RobotConfig.Turret.HOOD_RANGE / 2.0,
                pos);
        hoodServo.setPosition(hoodPosition);
    }

    public void adjustHood(double increment) {
        if (!isAvailable())
            return;

        setHoodPosition(hoodPosition + increment);
    }

    // Shooting
    public void autoShoot(double robotX, double robotY) {
        if (!isAvailable())
            return;

        double dx = World.getTargetX(robotX) - robotX;
        double dy = World.getTargetY(robotY) - robotY;
        double dist = Math.sqrt(dx * dx + dy * dy);

        ShootParam param = getShootParam(dist);
        setFlywheelRPM(param.flywheelRPM);
        setHoodPosition(param.hoodPosition);
    }

    private static class ShootParam {
        double distance;
        double robotX;
        double robotY;
        double hoodPosition;
        double flywheelRPM;

        ShootParam(double distance, double robotX, double robotY, double hoodPosition, double flywheelRpm) {
            this.distance = distance;
            this.robotX = robotX;
            this.robotY = robotY;
            this.hoodPosition = hoodPosition;
            this.flywheelRPM = flywheelRpm;
        }

        static ShootParam fromRow(double[] row) {
            return new ShootParam(row[0], row[1], row[2], row[3], row[4]);
        }
    }

    private ShootParam getShootParam(double distance) {
        double[][] table = RobotConfig.Turret.SHOOT_TABLE;
        int n = table.length;
        double minDist = table[0][0];
        double maxDist = table[n - 1][0];
        double clampedDist = Algebra.clamp(minDist, maxDist, distance);

        double[] dists = new double[n];
        double[] hoods = new double[n];
        double[] rpms = new double[n];
        for (int i = 0; i < n; i++) {
            dists[i] = table[i][0];
            hoods[i] = table[i][3];
            rpms[i] = table[i][4];
        }

        PolynomialFitter hoodFit = new PolynomialFitter(dists, hoods, 3);
        PolynomialFitter rpmFit = new PolynomialFitter(dists, rpms, 3);

        double hood = hoodFit.evaluate(clampedDist);
        double rpm = rpmFit.evaluate(clampedDist);
        return new ShootParam(clampedDist, 0.0, 0.0, hood, rpm);
    }
}
