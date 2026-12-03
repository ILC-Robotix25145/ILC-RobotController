/*
 * Modificări:
 * - Adăugat `StartPosition` (CLOSE/FAR), `@Option` pe `ALLIANCE` și `START_POSITION`, plus `ROBOT_LENGTH` și `ROBOT_WIDTH`.
 * - De ce: Să poată fi configurate alianța și poziția de start din `ConfigMode`, iar dimensiunile robotului să fie centralizate.
 * - Înainte vs Acum: Înainte `ALLIANCE` nu avea `@Option` și nu exista `START_POSITION`; acum ambele apar în meniul `Robot Config` și sunt folosite de `World` și `LeaveAndParkAuto`.
 */
package org.firstinspires.ftc.teamcode.Util;

import org.firstinspires.ftc.teamcode.Util.Config.Option;

public final class RobotConfig {
    private RobotConfig() {}

    public enum Alliance {
        RED,
        BLUE
    }

    public enum StartPosition {
        CLOSE,
        FAR
    }

    public enum SoftwareType {
        COMPETITION,
        PRACTICE,
        DEBUG
    }

    public static final int TEAM_NUMBER = 25145;
    public static final String TEAM_NAME = "ILC Robotix";

    public static final double ROBOT_LENGTH = 17.1735;
    public static final double ROBOT_WIDTH = 16.85;
    @Option
    public static Alliance ALLIANCE = Alliance.BLUE;
    @Option
    public static StartPosition START_POSITION = StartPosition.CLOSE;

    public static final String SOFTWARE_VERSION = "0.1.0";
    public static SoftwareType SOFTWARE_TYPE = SoftwareType.DEBUG;

    public static final String FRONT_LEFT = "frontLeft";
    public static final String BACK_LEFT = "backLeft";
    public static final String FRONT_RIGHT = "frontRight";
    public static final String BACK_RIGHT = "backRight";

    public static final String INTAKE_MOTOR = "intake";
    public static final String FLOWER_INTAKE_SERVO = "flowerIntake";

    public static final String TURRET_MOTOR = "turretMotor";
    public static final String TURRET_MOTOR1 = "turretMotor1";
    public static final String ROTATION_MOTOR = "rotationMotor";
    public static final String HOOD_SERVO = "hoodServo";

    public static final String PINPOINT = "pinpoint";

    public static void logShortInfo(Logger logger) {
        logger.info(
                "%s #%s | %s Build | v%s",
                TEAM_NAME,
                TEAM_NUMBER,
                SOFTWARE_TYPE,
                SOFTWARE_VERSION);
    }
}
