package org.firstinspires.ftc.teamcode.Robot.Subsystems;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Util.Algebra;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Global.RobotConfig;

public class IntakeSubsystem extends Subsystem {
    private final DcMotor ballIntakeMotor;
    private final Servo flowerIntake;

    private int ballIntakeDir = 1;
    private double ballIntakePower = 0.0;
    private double flowerIntakePosition = 0.0;

    public IntakeSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger);
        logger.infoLine("Initializing Intake subsystem");
        ballIntakeMotor = getHardware(DcMotor.class, RobotConfig.Hardware.INTAKE_MOTOR);
        flowerIntake = getHardware(Servo.class, RobotConfig.Hardware.FLOWER_INTAKE_SERVO);
    }

    @Override
    public void onInit() {
        ballIntakeMotor.setDirection(DcMotor.Direction.FORWARD);
        ballIntakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        flowerIntake.setDirection(Servo.Direction.REVERSE);
    }

    @Override
    public void onStart() {
        ballIntakePower = 0.0;
        flowerIntakePosition = RobotConfig.Intake.FLOWER_ON;
    }

    @Override
    public void onLoop() {
        ballIntakeMotor.setPower(ballIntakePower * ballIntakeDir);
        flowerIntake.setPosition(flowerIntakePosition);
    }

    @Override
    public void onStop() {
        ballIntakePower = RobotConfig.Intake.BALL_INTAKE_OFF;
        ballIntakeMotor.setPower(ballIntakePower);

        flowerIntakePosition = RobotConfig.Intake.FLOWER_COMPACT;
        flowerIntake.setPosition(flowerIntakePosition);
    }

    // Ball
    public void toggleBallIntake() {
        if (!isAvailable())
            return;

        boolean isOn = Math.abs(ballIntakePower - RobotConfig.Intake.BALL_INTAKE_OFF) < 1e-6;
        if (ballIntakePower == 0)
            ballIntakeOn();
        else
            ballIntakeOff();
    }

    public void ballIntakeOn() {
        if (!isAvailable())
            return;

        ballIntakePower = RobotConfig.Intake.BALL_INTAKE_ON;
    }

    public void ballIntakeOff() {
        if (!isAvailable())
            return;

        ballIntakePower = 0.0;
    }

    public double getBallIntakePower() {
        return ballIntakePower;
    }

    public void setBallIntakeDir(int newDir) {
        if (!isAvailable() || newDir == 0)
            return;

        ballIntakeDir = Integer.signum(newDir);
    }

    // Flower
    public void toggleFlowerIntake() {
        if (!isAvailable())
            return;

        boolean isOn = Math.abs(flowerIntakePosition - RobotConfig.Intake.FLOWER_ON) < 1e-6;
        if (isOn)
            flowerIntakeOff();
        else
            flowerIntakeOn();
    }

    public void flowerIntakeOn() {
        if (!isAvailable())
            return;

        flowerIntakePosition = RobotConfig.Intake.FLOWER_ON;
    }

    public void flowerIntakeOff() {
        if (!isAvailable())
            return;

        flowerIntakePosition = RobotConfig.Intake.FLOWER_OFF;
    }

    public double getFlowerIntakePosition() {
        return flowerIntakePosition;
    }
}
