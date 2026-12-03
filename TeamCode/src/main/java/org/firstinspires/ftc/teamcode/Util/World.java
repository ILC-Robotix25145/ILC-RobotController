/*
 * Modificări:
 * - `getStartX/Y()` selectează coordonatele în funcție de `RobotConfig.ALLIANCE` și `START_POSITION`.
 * - Adăugat coordonatele de target pentru toate cele 4 poziții (`TARGET_X/Y_R_Close/Far`, `B_Close/Far`) și `getTargetX(robotY)` / `getTargetY(robotY)`.
 * - De ce: Să nu mai fie hardcodat un singur start/target, iar turela să țintească cel mai apropiat hive al alianței proprii.
 * - Înainte vs Acum: Înainte returna valori fixe (`START_X/Y`, `TARGET_X/Y`); acum alege automat startul configurat și cel mai apropiat target al alianței.
 */
package org.firstinspires.ftc.teamcode.Util;

public final class World {  
    private World() { }

    // TODO: Multiple based on alliance / tipped

    public static final double START_X = 22;
    public static final double START_Y = 132;

    public static final double START_X_R_Close = 55.4;
    public static final double START_Y_R_Close = 8.5;


//    START POSE - FAR, PT CA E FLOWER, ROBOTUL O SA FIE LANGA FLOWER PE ACC TILE, DAR DOAR PE AL 3 LEA
    public static final double START_X_R_Far = 62;
    public static final double START_Y_R_Far = 133;


    public static final double START_X_B_Close = 86;
    public static final double START_Y_B_Close = 133;


    public static final double START_X_B_Far =79;
    public static final double START_Y_B_Far = 8.5;
    public static final double START_HEADING_DEG = -90.0;

    public static double getStartX() {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                    ? START_X_R_Close
                    : START_X_R_Far;
        }
        return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                ? START_X_B_Close
                : START_X_B_Far;
    }

    public static double getStartY() {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                    ? START_Y_R_Close
                    : START_Y_R_Far;
        }
        return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                ? START_Y_B_Close
                : START_Y_B_Far;
    }
    public static double getStartHeadingDeg() {
        return START_HEADING_DEG;
    }


    public static final double TARGET_X_R_Close = 57.5;
    public static final double TARGET_Y_R_Close = 52.0;

    public static final double TARGET_X_R_Far = 57.5;
    public static final double TARGET_Y_R_Far = 92.0;

    public static final double TARGET_X_B_Close = 86.5;
    public static final double TARGET_Y_B_Close = 92.0;

    public static final double TARGET_X_B_Far = 86.5;
    public static final double TARGET_Y_B_Far = 52.0;

    public static double getTargetX(double robotY) {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return Math.abs(robotY - TARGET_Y_R_Close) <= Math.abs(robotY - TARGET_Y_R_Far)
                    ? TARGET_X_R_Close
                    : TARGET_X_R_Far;
        }
        return Math.abs(robotY - TARGET_Y_B_Close) <= Math.abs(robotY - TARGET_Y_B_Far)
                ? TARGET_X_B_Close
                : TARGET_X_B_Far;
    }

    public static double getTargetY(double robotY) {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return Math.abs(robotY - TARGET_Y_R_Close) <= Math.abs(robotY - TARGET_Y_R_Far)
                    ? TARGET_Y_R_Close
                    : TARGET_Y_R_Far;
        }
        return Math.abs(robotY - TARGET_Y_B_Close) <= Math.abs(robotY - TARGET_Y_B_Far)
                ? TARGET_Y_B_Close
                : TARGET_Y_B_Far;
    }

    public static double getTargetX() {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                    ? TARGET_X_R_Close
                    : TARGET_X_R_Far;
        }
        return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                ? TARGET_X_B_Close
                : TARGET_X_B_Far;
    }

    public static double getTargetY() {
        if (RobotConfig.ALLIANCE == RobotConfig.Alliance.RED) {
            return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                    ? TARGET_Y_R_Close
                    : TARGET_Y_R_Far;
        }
        return RobotConfig.START_POSITION == RobotConfig.StartPosition.CLOSE
                ? TARGET_Y_B_Close
                : TARGET_Y_B_Far;
    }
}
