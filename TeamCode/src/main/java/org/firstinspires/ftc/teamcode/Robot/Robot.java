package org.firstinspires.ftc.teamcode.Robot;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Robot.Subsystems.ChassisSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.NetSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.PinpointSubsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.Robot.Subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.Util.Logger;

import java.util.Arrays;
import java.util.List;

public class Robot {
    public final ChassisSubsystem chassis;
    public final IntakeSubsystem intake;
    public final TurretSubsystem turret;
    public final PinpointSubsystem pinpoint;
    public final NetSubsystem net;

    private final List<Subsystem> subsystems;

    public Robot(HardwareMap hardwareMap, Logger logger) {
        pinpoint = new PinpointSubsystem(hardwareMap, logger);
        chassis = new ChassisSubsystem(hardwareMap, logger);
        intake = new IntakeSubsystem(hardwareMap, logger);
        turret = new TurretSubsystem(hardwareMap, logger);
        net = new NetSubsystem(hardwareMap, logger);

        subsystems = Arrays.asList(
                pinpoint,
                chassis,
                intake,
                turret,
                net
        );
    }

    public void init() {
        for (Subsystem s : subsystems)
            s.init();
    }

    public void start() {
        for (Subsystem s : subsystems)
            s.start();
    }

    public void loop() {
        for (Subsystem s: subsystems)
            s.loop();
    }

    public void stop() {
        for (Subsystem s : subsystems)
            s.stop();
    }
}
