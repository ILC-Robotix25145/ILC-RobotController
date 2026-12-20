package org.firstinspires.ftc.teamcode.Robot.Subsystems;

import static org.firstinspires.ftc.teamcode.Robot.Config.Turret.FLYWHEEL_MAX_TPS;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.PolynomialFitter;
import org.firstinspires.ftc.teamcode.Robot.Config;
import org.firstinspires.ftc.teamcode.Util.PIDController;
import org.firstinspires.ftc.teamcode.Util.World;

@Configurable
public class TurretSubsystem extends Subsystem {
    public final DcMotorEx flywheelMotor;
    private final DcMotorEx rotationMotor;
    private final Servo hoodServo;

    public TurretSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger, Requirement.OPTIONAL);
        logger.infoLine("Initializing Turret Subsystem");
        flywheelMotor = getHardware(DcMotorEx.class, Config.Hardware.TURRET_MOTOR);
        rotationMotor = getHardware(DcMotorEx.class, Config.Hardware.ROTATION_MOTOR);
        hoodServo = getHardware(Servo.class, Config.Hardware.HOOD_SERVO);
    }

    @Override
    public void onInit() {
        flywheelMotor.setDirection(DcMotor.Direction.REVERSE);
        flywheelMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotor.setPower(0.0);
        flywheelMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        flywheelPID.setMaxIntegralOuput(0.15);

        rotationMotor.setDirection(DcMotor.Direction.REVERSE);
        rotationMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rotationMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rotationMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        hoodServo.setDirection(Servo.Direction.REVERSE);
        setHoodPosition(hoodPosition);
    }

    @Override
    public void onLoop() {
        rotationPID.setPID(Config.Turret.ROT_KP, Config.Turret.ROT_KI, Config.Turret.ROT_KD);
        flywheelPID.setPID(Config.Turret.FLY_KP, Config.Turret.FLY_KI, Config.Turret.FLY_KD);

        if (flywheelManualOverride) {
            flywheelPID.reset();
            flywheelPower = flywheelOverridePower;
        } else {
            flywheelPower = computeFlywheelPower();
        }
        flywheelMotor.setPower(flywheelPower);
        rotationMotor.setPower(limitedRotationPower());
    }

    @Override
    public void onStop() {
        targetRpm = 0.0;
        flywheelPower = 0.0;
        flywheelManualOverride = false;
        flywheelOverridePower = 0.0;
        rotationSpeed = 0.0;
        flywheelMotor.setPower(0.0);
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
    private static final double MIN_ANGLE = Math.toRadians(Config.Turret.MIN_ANGLE_DEG);
    private static final double MAX_ANGLE = Math.toRadians(Config.Turret.MAX_ANGLE_DEG);

    private double rotationSpeed = 0.0;
    public final PIDController rotationPID = new PIDController(Config.Turret.ROT_KP, Config.Turret.ROT_KI, Config.Turret.ROT_KD);

    public int getRotationTicks() {
        return -rotationMotor.getCurrentPosition();
    }

    public double getRotationSpeed() {
        return rotationSpeed;
    }

    public double getTurretAngle() {
        return getRotationTicks() * 2.0 * Math.PI / Config.Turret.TURRET_TICKS_PER_REV;
    }

    public double getTurretAngleDeg() {
        return Math.toDegrees(getTurretAngle());
    }

    public void setRotationSpeed(double value) {
        if (!isAvailable())
            return;

        rotationSpeed = Algebra.clamp(-1.0, 1.0, value);
    }

    private double limitedRotationPower() {
        double angle = getTurretAngle();
        double p = rotationSpeed;
        if (angle >= MAX_ANGLE && p > 0) p = 0;
        if (angle <= MIN_ANGLE && p < 0) p = 0;
        return p;
    }

    // Flywheel
    private static final double FLYWHEEL_TICKS_PER_REV = Config.Turret.TICKS_PER_MOTOR_REV * Config.Turret.FLYWHEEL_GEAR_RATIO;
    private static final double FLYWHEEL_KF = 1.0 / FLYWHEEL_MAX_TPS;
    private final PIDController flywheelPID = new PIDController(Config.Turret.FLY_KP,  Config.Turret.FLY_KI, Config.Turret.FLY_KD);

    private double targetRpm = 0.0;
    private double flywheelPower = 0.0;
    private boolean flywheelManualOverride = false;
    private double flywheelOverridePower = 0.0;

    public void setFlywheelOverridePower(double power) {
        if (!isAvailable())
            return;

        flywheelManualOverride = true;
        flywheelOverridePower = Algebra.clamp(-1.0, 1.0, power);
    }

    public void clearFlywheelOverride() {
        flywheelManualOverride = false;
        flywheelOverridePower = 0.0;
    }

    // Viteza absoluta in ticks/s
    public double getFlywheelVelocity() {
        return Math.abs(flywheelMotor.getVelocity());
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
    private double hoodPosition = Config.Turret.HOOD_INIT;

    public double getHoodPosition() {
        return hoodPosition;
    }

    public void setHoodPosition(double pos) {
        if (!isAvailable())
            return;

        hoodPosition = Algebra.clamp(
                Config.Turret.HOOD_MIN,
                Config.Turret.HOOD_MAX,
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

    private double[][] cachedShootTable = null;
    private PolynomialFitter cachedHoodFit = null;
    private PolynomialFitter cachedRpmFit = null;
    private double cachedMinDist = 0.0;
    private double cachedMaxDist = 0.0;

    private void ensureShootFits(double[][] table) {
        if (cachedShootTable == table && cachedHoodFit != null && cachedRpmFit != null) {
            return;
        }
        int n = table.length;
        double[] dists = new double[n];
        double[] hoods = new double[n];
        double[] rpms = new double[n];
        double minDist = table[0][0];
        double maxDist = table[0][0];
        for (int i = 0; i < n; i++) {
            dists[i] = table[i][0];
            hoods[i] = table[i][3];
            rpms[i] = table[i][4];
            if (dists[i] < minDist) minDist = dists[i];
            if (dists[i] > maxDist) maxDist = dists[i];
        }

        cachedShootTable = table;
        cachedMinDist = minDist;
        cachedMaxDist = maxDist;
        cachedHoodFit = new PolynomialFitter(dists, hoods, 3);
        cachedRpmFit = new PolynomialFitter(dists, rpms, 3);
    }

    private ShootParam getShootParam(double distance) {
        double[][] table = Config.Turret.SHOOT_TABLE;
        ensureShootFits(table);

        double clampedDist = Algebra.clamp(cachedMinDist, cachedMaxDist, distance);
        double hood = cachedHoodFit.evaluate(clampedDist);
        double rpm = cachedRpmFit.evaluate(clampedDist);
        return new ShootParam(clampedDist, 0.0, 0.0, hood, rpm);
    }
}
