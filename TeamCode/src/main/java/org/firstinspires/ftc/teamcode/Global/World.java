package org.firstinspires.ftc.teamcode.Global;

public final class World {
    private World() { }

    public static double getStartX() {
        if (!Double.isNaN(RobotConfig.Match.OVERRIDE_START_X)) {
            return RobotConfig.Match.OVERRIDE_START_X;
        }

        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                    ? RobotConfig.Match.START_X_RED_CLOSE
                    : RobotConfig.Match.START_X_RED_FAR;
        }
        return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                ? RobotConfig.Match.START_X_BLUE_CLOSE
                : RobotConfig.Match.START_X_BLUE_FAR;
    }

    public static double getStartY() {
        if (!Double.isNaN(RobotConfig.Match.OVERRIDE_START_Y)) {
            return RobotConfig.Match.OVERRIDE_START_Y;
        }

        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                    ? RobotConfig.Match.START_Y_RED_CLOSE
                    : RobotConfig.Match.START_Y_RED_FAR;
        }
        return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                ? RobotConfig.Match.START_Y_BLUE_CLOSE
                : RobotConfig.Match.START_Y_BLUE_FAR;
    }

    public static double getStartHeadingDeg() {
        switch (RobotConfig.Match.START_POSITION) {
            case CLOSE:
                if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.BLUE) return -90.0;
                return 90.0;
            case FAR:
                if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.BLUE) return 90.0;
                return -90.0;
        }

        return 0.0;
    }


    public static double getTargetX(double robotX) {
        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return Math.abs(robotX - RobotConfig.Match.TARGET_X_RED_CLOSE) <= Math.abs(robotX - RobotConfig.Match.TARGET_X_RED_FAR)
                    ? RobotConfig.Match.TARGET_X_RED_CLOSE
                    : RobotConfig.Match.TARGET_X_RED_FAR;
        }
        return Math.abs(robotX - RobotConfig.Match.TARGET_X_BLUE_CLOSE) <= Math.abs(robotX - RobotConfig.Match.TARGET_X_BLUE_FAR)
                ? RobotConfig.Match.TARGET_X_BLUE_CLOSE
                : RobotConfig.Match.TARGET_X_BLUE_FAR;
    }

    public static double getTargetY(double robotY) {
        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return Math.abs(robotY - RobotConfig.Match.TARGET_Y_RED_CLOSE) <= Math.abs(robotY - RobotConfig.Match.TARGET_Y_RED_FAR)
                    ? RobotConfig.Match.TARGET_Y_RED_CLOSE
                    : RobotConfig.Match.TARGET_Y_RED_FAR;
        }
        return Math.abs(robotY - RobotConfig.Match.TARGET_Y_BLUE_CLOSE) <= Math.abs(robotY - RobotConfig.Match.TARGET_Y_BLUE_FAR)
                ? RobotConfig.Match.TARGET_Y_BLUE_CLOSE
                : RobotConfig.Match.TARGET_Y_BLUE_FAR;
    }

    public static double getTargetX() {
        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                    ? RobotConfig.Match.TARGET_X_RED_CLOSE
                    : RobotConfig.Match.TARGET_X_RED_FAR;
        }
        return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                ? RobotConfig.Match.TARGET_X_BLUE_CLOSE
                : RobotConfig.Match.TARGET_X_BLUE_FAR;
    }

    public static double getTargetY() {
        if (RobotConfig.Match.ALLIANCE == RobotConfig.Match.Alliance.RED) {
            return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                    ? RobotConfig.Match.TARGET_Y_RED_CLOSE
                    : RobotConfig.Match.TARGET_Y_RED_FAR;
        }
        return RobotConfig.Match.START_POSITION == RobotConfig.Match.StartPosition.CLOSE
                ? RobotConfig.Match.TARGET_Y_BLUE_CLOSE
                : RobotConfig.Match.TARGET_Y_BLUE_FAR;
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
