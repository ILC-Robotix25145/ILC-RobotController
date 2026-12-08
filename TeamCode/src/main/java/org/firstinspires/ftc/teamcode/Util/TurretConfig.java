package org.firstinspires.ftc.teamcode.Util;

import com.bylazar.configurables.annotations.Configurable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configurable
public class TurretConfig {

    // {distance, robotX, robotY, hoodAngle, rpm}


    // Recorded shots: {distance, robotX, robotY, hoodAngle, rpm}
    public static double[][] RECORDED_SHOOT_TABLE = new double[20][5];
}
