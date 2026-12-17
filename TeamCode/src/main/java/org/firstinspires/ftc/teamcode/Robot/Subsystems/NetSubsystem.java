package org.firstinspires.ftc.teamcode.Robot.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Util.Logger;

public class NetSubsystem extends Subsystem {
    public final Servo leftServo;
    public final Servo rightServo;

    private double position = 0.0;

    public NetSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger, Requirement.OPTIONAL);
        logger.infoLine("Initializing Net Subsystem");
        leftServo = getHardware(Servo.class, RobotConfig.Hardware.NET_LEFT_SERVO);
        rightServo = getHardware(Servo.class, RobotConfig.Hardware.NET_RIGHT_SERVO);
    }

    @Override
    public void onStart() {
        position = RobotConfig.Net.NET_OFF;
    }

    @Override
    protected void onLoop() {
        leftServo.setPosition(position);
        rightServo.setPosition(position);
    }

    @Override
    public void onStop() {
        position = RobotConfig.Net.NET_OFF;
    }

    public void toggle() {
        if (!isAvailable())
            return;

        if (position == RobotConfig.Net.NET_OFF)
            on();
        else
            off();
    }

    public void on() {
        if (!isAvailable())
            return;


        position = RobotConfig.Net.NET_ON;
    }

    public void off() {
        if (!isAvailable())
            return;

        position = RobotConfig.Net.NET_OFF;
    }

    public double getPosition() {
        if (!isAvailable())
            return 0.0;
        return position;
    }
}
