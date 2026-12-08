package org.firstinspires.ftc.teamcode.Util;

import com.bylazar.configurables.annotations.Configurable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configurable
public class TurretConfig {

    // {distance, robotX, robotY, hoodAngle, rpm}
    public static double[][] SHOOT_TABLE = {
            {46.33, 36.79, 123.44, 0.484, 3054},
            {49.51, 41.56, 128.88, 0.510, 3093},
            {51.18, 61.97, 132.99, 0.525, 3279},
            {54.59, 19.85, 121.52, 0.531, 3214},
            {55.70, 31.66, 131.34, 0.540, 3236},
            {56.46, 23.86, 127.34, 0.504, 3300},
            {60.58, 16.21, 126.34, 0.540, 3707}
    };

    // Recorded shots: {distance, robotX, robotY, hoodAngle, rpm}
    public static double[][] RECORDED_SHOOT_TABLE = new double[20][5];
}
