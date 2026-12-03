/*
 * Modificări:
 * - În `autoAim(...)`, `World.getTargetX()` / `getTargetY()` au fost înlocuite cu `World.getTargetX(robotY)` / `getTargetY(robotY)`.
 * - De ce: Turela să se orienteze către cel mai apropiat target al alianței proprii în funcție de poziția robotului.
 * - Înainte vs Acum: Înainte țintea un singur punct fix; acum alege automat hive-ul mai apropiat.
 */
package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Util.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.PIDController;
import org.firstinspires.ftc.teamcode.Util.World;

public class TurretSubsystem extends Subsystem {
    private static final double HOOD_CENTER = 0.5;
    private static final double HOOD_RANGE = 0.08;

    private static final boolean SECOND_MOTOR_HAS_ENCODER = false;

    private static final double MIN_ANGLE_DEG = -80.0;
    private static final double MAX_ANGLE_DEG = 80.0;
    private static final double MIN_ANGLE = Math.toRadians(MIN_ANGLE_DEG);
    private static final double MAX_ANGLE = Math.toRadians(MAX_ANGLE_DEG);
    private static final double TICKS_PER_REV = 1860.0;
    private static final double MAX_FLYWHEEL_RPM = 3000.0;

    private static class ShootParam {
        final double distance;
        final double rpm;
        final double hood;

        ShootParam(double distance, double rpm, double hood) {
            this.distance = distance;
            this.rpm = rpm;
            this.hood = hood;
        }
    }

    private static final ShootParam[] SHOOT_TABLE = {
            new ShootParam(24, 1200, 0.47),
            new ShootParam(36, 1400, 0.48),
            new ShootParam(48, 1600, 0.50),
            new ShootParam(60, 1800, 0.52),
            new ShootParam(72, 2000, 0.54)
    };

    private double speed = 0.0;
    private double rotationSpeed = 0.0;

    private final PIDController rotationPID = new PIDController(0.4584, 0.0, 0.0); // TODO: Play with values

    private final DcMotorEx flywheelMotor;
    private final DcMotorEx flywheelMotor2;
    private final DcMotorEx rotationMotor;
    private final Servo hoodServo;

    private double hoodPosition = 0.0;

    public TurretSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger, Requirement.OPTIONAL);
        logger.infoLine("Initializing Turret Subsystem");
        flywheelMotor = getHardware(DcMotorEx.class, RobotConfig.TURRET_MOTOR);
        flywheelMotor2 = getHardware(DcMotorEx.class, RobotConfig.TURRET_MOTOR1);
        rotationMotor = getHardware(DcMotorEx.class, RobotConfig.ROTATION_MOTOR);
        hoodServo = getHardware(Servo.class, RobotConfig.HOOD_SERVO);
    }

    @Override
    public void onInit() {
        flywheelMotor.setDirection(DcMotor.Direction.FORWARD);
        flywheelMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotor.setPower(speed);

        flywheelMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Al doilea motor. Daca cele doua motoare sunt montate fata in fata,
        // are nevoie de REVERSE ca sa se invarta in acelasi sens fizic.
        // Daca se lupta unul cu altul, schimba in FORWARD.
        flywheelMotor2.setDirection(DcMotor.Direction.REVERSE);
        flywheelMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheelMotor2.setPower(speed);

        flywheelMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheelMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        rotationMotor.setDirection(DcMotor.Direction.REVERSE);
        rotationMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rotationMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rotationMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        hoodServo.setDirection(Servo.Direction.FORWARD);
        setHoodPosition(hoodPosition);
    }

    @Override
    public void onLoop() {
        flywheelMotor.setPower(speed);
        flywheelMotor2.setPower(speed);
        rotationMotor.setPower(rotationSpeed);
    }

    @Override
    public void onStop() {
        speed = 0.0;
        rotationSpeed = 0.0;
        flywheelMotor.setPower(0.0);
        flywheelMotor2.setPower(0.0);
        rotationMotor.setPower(0.0);
    }

    public double desiredAngle;
    public double angleError;

    public void autoAim(double robotX, double robotY, double robotHeading) {
        if (!isAvailable())
            return;

        double dx = World.getTargetX(robotY) - robotX;
        double dy = World.getTargetY(robotY) - robotY;
        double distance = Math.hypot(dx, dy);

        ShootParam params = getShootParams(distance);
        setHoodPosition(params.hood);
        hoodServo.setPosition(hoodPosition);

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

    public ShootParam getShootParams(double distance) {
        if (distance <= SHOOT_TABLE[0].distance) {
            return SHOOT_TABLE[0];
        }
        int last = SHOOT_TABLE.length - 1;
        if (distance >= SHOOT_TABLE[last].distance) {
            return SHOOT_TABLE[last];
        }
        for (int i = 0; i < last; i++) {
            ShootParam a = SHOOT_TABLE[i];
            ShootParam b = SHOOT_TABLE[i + 1];
            if (distance >= a.distance && distance <= b.distance) {
                double t = (distance - a.distance) / (b.distance - a.distance);
                return new ShootParam(
                        distance,
                        a.rpm + t * (b.rpm - a.rpm),
                        a.hood + t * (b.hood - a.hood)
                );
            }
        }
        return SHOOT_TABLE[last];
    }

    public void applyShootSpeed(double robotX, double robotY) {
        double dx = World.getTargetX(robotY) - robotX;
        double dy = World.getTargetY(robotY) - robotY;
        ShootParam params = getShootParams(Math.hypot(dx, dy));
        setSpeed(params.rpm / MAX_FLYWHEEL_RPM);
    }

    public double getTurretAngle() {
        return rotationMotor.getCurrentPosition() * 2.0 * Math.PI / TICKS_PER_REV;
    }

    public double getTurretAngleDeg() {
        return Math.toDegrees(getTurretAngle());
    }

    // Viteza absoluta in ticks/s
    private double readFlywheelVelocity() {
        double v1 = Math.abs(flywheelMotor.getVelocity());
        if (!SECOND_MOTOR_HAS_ENCODER)
            return v1;

        double v2 = Math.abs(flywheelMotor2.getVelocity());
        return (v1 + v2) / 2.0;
    }

    public int getRotationTicks() {
        return rotationMotor.getCurrentPosition();
    }

    public double getRotationSpeed() {
        return rotationSpeed;
    }

    public double getFlywheelVelocity() {
        return readFlywheelVelocity();
    }

    public double getFlywheelRpm() {
        return readFlywheelVelocity() * 60.0 / TICKS_PER_REV;
    }

    public void adjustSpeed(double increment) {
        if (!isAvailable())
            return;

        setSpeed(speed + increment);
    }

    public void adjustRotationSpeed(double increment) {
        setRotationSpeed(rotationSpeed + increment);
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

    public void setSpeed(double value) {
        if (!isAvailable())
            return;

        speed = Algebra.clamp(-1.0, 1.0, value);
    }

    public double getSpeed() {
        return speed;
    }

    public void adjustHood(double increment) {
        if (!isAvailable())
            return;
        setHoodPosition(hoodPosition + increment);
        hoodServo.setPosition(hoodPosition);
    }

    public void setHoodPosition(double pos) {
        if (!isAvailable())
            return;

        hoodPosition = Algebra.clamp(
                HOOD_CENTER - HOOD_RANGE / 2.0,
                HOOD_CENTER + HOOD_RANGE / 2.0,
                pos);
    }

    public double getHoodPosition() {
        return hoodPosition;
    }
}
