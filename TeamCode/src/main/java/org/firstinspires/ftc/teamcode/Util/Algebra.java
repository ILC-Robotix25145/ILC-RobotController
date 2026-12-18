package org.firstinspires.ftc.teamcode.Util;

import org.firstinspires.ftc.teamcode.Robot.Config;

public class Algebra {
    private Algebra() {}

    public static <T extends Number & Comparable<T>> T clamp(T min, T max, T val) {
        if (min.compareTo(max) > 0) {
            T tmp = min;
            min = max;
            max = tmp;
        }

        if (val.compareTo(min) < 0) return min;
        if (val.compareTo(max) > 0) return max;
        return val;
    }

    public static double distance(double startX, double startY, double endX, double endY) {
        double dx = endX - startX;
        double dy = endY - startY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static double[] mirrorX(double x, double y, double fieldHeight) {
        return new double[]{x, fieldHeight - y};
    }

    public static double[] mirrorX(double x, double y) {
        return mirrorX(x, y, Config.Dimensions.FIELD_SIZE);
    }

    public static double[] mirrorY(double x, double y, double fieldWidth) {
        return new double[]{fieldWidth - x, y};
    }

    public static double[] mirrorY(double x, double y) {
        return mirrorY(x, y, Config.Dimensions.FIELD_SIZE);
    }
}
