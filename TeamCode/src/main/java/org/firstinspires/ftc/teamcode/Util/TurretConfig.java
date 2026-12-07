package org.firstinspires.ftc.teamcode.Util;

import com.bylazar.configurables.annotations.Configurable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configurable
public class TurretConfig {
    // Rotation PID
    public static double ROT_KP = 0.4584;
    public static double ROT_KI = 0.0;
    public static double ROT_KD = 0.0;

    // Flywheel PID
    public static double FLY_KP = 0.0002;
    public static double FLY_KI = 0.0002;
    public static double FLY_KD = 0.0;

    public static double[][] SHOOT_TABLE = {
            {24, 1200, 0.47},
            {36, 1400, 0.48},
            {48, 1600, 0.50},
            {60, 1800, 0.52},
            {72, 2000, 0.54}
    };

    // Recorded shots: {distance, robotX, robotY, hoodAngle, rpm}
    public static double[][] RECORDED_SHOOT_TABLE = new double[20][5];
}
