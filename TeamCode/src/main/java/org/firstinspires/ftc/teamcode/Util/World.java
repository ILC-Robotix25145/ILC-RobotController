package org.firstinspires.ftc.teamcode.Util;

import org.firstinspires.ftc.teamcode.Robot.Config;

public final class World {
    private World() { }

    public static double getStartX() {
        if (!Double.isNaN(Config.Match.OVERRIDE_START_X)) {
            return Config.Match.OVERRIDE_START_X;
        }

        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                    ? Config.Match.START_X_RED_CLOSE
                    : Config.Match.START_X_RED_FAR;
        }
        return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                ? Config.Match.START_X_BLUE_CLOSE
                : Config.Match.START_X_BLUE_FAR;
    }

    public static double getStartY() {
        if (!Double.isNaN(Config.Match.OVERRIDE_START_Y)) {
            return Config.Match.OVERRIDE_START_Y;
        }

        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                    ? Config.Match.START_Y_RED_CLOSE
                    : Config.Match.START_Y_RED_FAR;
        }
        return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                ? Config.Match.START_Y_BLUE_CLOSE
                : Config.Match.START_Y_BLUE_FAR;
    }

    public static double getStartHeadingDeg() {
        switch (Config.Match.START_POSITION) {
            case CLOSE:
                if (Config.Match.ALLIANCE == Config.Match.Alliance.BLUE) return -90.0;
                return 90.0;
            case FAR:
                if (Config.Match.ALLIANCE == Config.Match.Alliance.BLUE) return 90.0;
                return -90.0;
        }

        return 0.0;
    }


    public static double getTargetX(double robotX) {
        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Math.abs(robotX - Config.Match.TARGET_X_RED_CLOSE) <= Math.abs(robotX - Config.Match.TARGET_X_RED_FAR)
                    ? Config.Match.TARGET_X_RED_CLOSE
                    : Config.Match.TARGET_X_RED_FAR;
        }
        return Math.abs(robotX - Config.Match.TARGET_X_BLUE_CLOSE) <= Math.abs(robotX - Config.Match.TARGET_X_BLUE_FAR)
                ? Config.Match.TARGET_X_BLUE_CLOSE
                : Config.Match.TARGET_X_BLUE_FAR;
    }

    public static double getTargetY(double robotY) {
        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Math.abs(robotY - Config.Match.TARGET_Y_RED_CLOSE) <= Math.abs(robotY - Config.Match.TARGET_Y_RED_FAR)
                    ? Config.Match.TARGET_Y_RED_CLOSE
                    : Config.Match.TARGET_Y_RED_FAR;
        }
        return Math.abs(robotY - Config.Match.TARGET_Y_BLUE_CLOSE) <= Math.abs(robotY - Config.Match.TARGET_Y_BLUE_FAR)
                ? Config.Match.TARGET_Y_BLUE_CLOSE
                : Config.Match.TARGET_Y_BLUE_FAR;
    }

    public static double getTargetX() {
        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                    ? Config.Match.TARGET_X_RED_CLOSE
                    : Config.Match.TARGET_X_RED_FAR;
        }
        return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                ? Config.Match.TARGET_X_BLUE_CLOSE
                : Config.Match.TARGET_X_BLUE_FAR;
    }

    public static double getTargetY() {
        if (Config.Match.ALLIANCE == Config.Match.Alliance.RED) {
            return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                    ? Config.Match.TARGET_Y_RED_CLOSE
                    : Config.Match.TARGET_Y_RED_FAR;
        }
        return Config.Match.START_POSITION == Config.Match.StartPosition.CLOSE
                ? Config.Match.TARGET_Y_BLUE_CLOSE
                : Config.Match.TARGET_Y_BLUE_FAR;
    }

    private static boolean hasEndPose = false;
    private static double endX, endY, endHeadingDeg;

    public static void saveEndPose(double x, double y, double headingRad) {
        endX = x;
        endY = y;
        endHeadingDeg = Math.toDegrees(headingRad);
        hasEndPose = true;
    }
    public static void clearEndPose() { hasEndPose = false; }
    public static boolean hasEndPose() { return hasEndPose; }
    public static double getEndX() { return endX; }
    public static double getEndY() { return endY; }
    public static double getEndHeadingDeg() { return endHeadingDeg; }
}
