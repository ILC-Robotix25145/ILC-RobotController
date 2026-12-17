package org.firstinspires.ftc.teamcode.Robot.Subsystems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Util.Logger;
import org.firstinspires.ftc.teamcode.Global.RobotConfig;
import org.firstinspires.ftc.teamcode.Global.World;

public class PinpointSubsystem extends Subsystem {
    GoBildaPinpointDriver pinpoint;

    public PinpointSubsystem(HardwareMap hardwareMap, Logger logger) {
        super(hardwareMap, logger, Requirement.OPTIONAL);
        pinpoint = getHardware(GoBildaPinpointDriver.class, RobotConfig.Hardware.PINPOINT);
    }

    @Override
    public void onInit() {
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setOffsets(1.1396607076089214, 2.3961534274844674, DistanceUnit.INCH);
        pinpoint.resetPosAndIMU();

        try { Thread.sleep(300); } catch (InterruptedException ignored) { } // IMU recalibration

        if (World.hasEndPose()) {
            pinpoint.setPosX(World.getEndX(), DistanceUnit.INCH);
            pinpoint.setPosY(World.getEndY(), DistanceUnit.INCH);
            pinpoint.setHeading(World.getEndHeadingDeg(), AngleUnit.DEGREES);
        } else {
            pinpoint.setPosX(World.getStartX(), DistanceUnit.INCH);
            pinpoint.setPosY(World.getStartY(), DistanceUnit.INCH);
            pinpoint.setHeading(World.getStartHeadingDeg(), AngleUnit.DEGREES);
        }
    }

    @Override
    public void onLoop() {
        pinpoint.update();
    }

    public double getX() {
        if (!isAvailable())
            return 0.0;

        return pinpoint.getPosX(DistanceUnit.INCH);
    }

    public double getY() {
        if (!isAvailable())
            return 0.0;

        return pinpoint.getPosY(DistanceUnit.INCH);
    }

    public double getHeading() {
        if (!isAvailable())
            return 0.0;

        return pinpoint.getHeading(AngleUnit.RADIANS);
    }

    public double getHeadingDegrees() {
        if (!isAvailable())
            return 0.0;

        return pinpoint.getHeading(AngleUnit.DEGREES);
    }


}
