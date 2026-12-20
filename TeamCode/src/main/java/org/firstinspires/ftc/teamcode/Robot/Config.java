package org.firstinspires.ftc.teamcode.Robot;

import com.bylazar.configurables.annotations.Configurable;

import org.firstinspires.ftc.teamcode.Util.ConfigMenu.Option;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.Logger;

public final class Config {
    private Config() {}

    @Configurable
    public static final class Software {
        public enum SoftwareType {
            COMPETITION,
            PRACTICE,
            DEBUG
        }

        public static final int TEAM_NUMBER = 25145;
        public static final String TEAM_NAME = "ILC Robotix";
        public static String VERSION = "0.1.0";
        public static SoftwareType TYPE = SoftwareType.DEBUG;
    }

    @Configurable
    public static final class Match {
        private Match() {}

        public enum Alliance {
            RED,
            BLUE
        }

        public enum StartPosition {
            CLOSE,
            FAR
        }

        @Option
        public static Alliance ALLIANCE = Alliance.BLUE;

        @Option
        public static StartPosition START_POSITION = StartPosition.CLOSE;

        public static double START_X_RED_CLOSE = 55.4;
        public static double START_Y_RED_CLOSE = 8.5;
        public static double START_X_BLUE_CLOSE = 86;
        public static double START_Y_BLUE_CLOSE = 133;

        public static double START_X_RED_FAR = 62;
        public static double START_Y_RED_FAR = 133;
        public static double START_X_BLUE_FAR = 79;
        public static double START_Y_BLUE_FAR = 8.0;


        public static double TARGET_X_RED_CLOSE = 57.5;
        public static double TARGET_Y_RED_CLOSE = 58.0;
        public static double TARGET_X_RED_FAR = 57.5;
        public static double TARGET_Y_RED_FAR = 82.0;

        public static double TARGET_X_BLUE_CLOSE = 84;
        public static double TARGET_Y_BLUE_CLOSE = 82.0;
        public static double TARGET_X_BLUE_FAR = 84;
        public static double TARGET_Y_BLUE_FAR = 58.0;

        public static double OVERRIDE_START_X = Double.NaN;
        public static double OVERRIDE_START_Y = Double.NaN;
    }

    @Configurable
    public static final class Dimensions {
        public static double ROBOT_LENGTH = 17.1735;
        public static double ROBOT_WIDTH = 16.85;
        public static double FIELD_SIZE = 144;
    }

    @Configurable
    public static final class Hardware {
        public static String FRONT_LEFT = "frontLeft";
        public static String BACK_LEFT = "backLeft";
        public static String FRONT_RIGHT = "frontRight";
        public static String BACK_RIGHT = "backRight";

        public static String INTAKE_MOTOR = "intake";
        public static String FLOWER_INTAKE_SERVO = "flowerIntake";

        public static String NET_LEFT_SERVO = "netLeft";
        public static String NET_RIGHT_SERVO = "netRight";

        public static String TURRET_MOTOR = "turretMotor";
        public static String ROTATION_MOTOR = "rotationMotor";
        public static String HOOD_SERVO = "hoodServo";

        public static String PINPOINT = "pinpoint";
    }

    @Configurable
    public static final class Turret {
        public static double ROT_KP = 0.4584;
        public static double ROT_KI = 0.0;
        public static double ROT_KD = 0.0;

        public static double FLY_KP = 0.0002;
        public static double FLY_KI = 0.0002;
        public static double FLY_KD = 0.0;

        public static double MIN_ANGLE_DEG = -80.0;
        public static double MAX_ANGLE_DEG = 80.0;

        public static double TURRET_TICKS_PER_REV = 810;

        public static double TICKS_PER_MOTOR_REV = 28.0;
        public static double FLYWHEEL_GEAR_RATIO = 1.0;

        public static double FLYWHEEL_MAX_TPS = 2300.0;

        public static double HOOD_MIN = 0.0;
        public static double HOOD_MAX = 0.7;
        public static double HOOD_INIT = 0.3;

        public static double[][] SHOOT_TABLE = {
                {36.37, 52.14, 117.97, 0.510, 3300},
                {41.69, 39.49, 119.60, 0.520, 3321},
                {41.69, 39.50, 119.60, 0.500, 3043},
                {46.33, 36.79, 123.44, 0.484, 3054},
                {46.87, 57.00, 128.87, 0.460, 2871},
                {48.13, 56.68, 130.12, 0.480, 3064},
                {49.51, 41.56, 128.88, 0.510, 3093},
                {49.54, 38.11, 127.59, 0.510, 2957},
                {51.08, 53.04, 132.88, 0.530, 3257},
                {51.18, 61.97, 132.99, 0.525, 3279},
                {54.59, 19.85, 121.52, 0.531, 3214},
                {55.70, 31.66, 131.34, 0.540, 3236},
                {56.46, 23.86, 127.34, 0.504, 3300},
                {58.32, 23.94, 129.70, 0.500, 3129},
                {58.32, 23.94, 129.70, 0.540, 3343},
                {58.34, 23.94, 129.72, 0.480, 2914},
                {60.58, 16.21, 126.34, 0.540, 3707}
        };
    }

    @Configurable
    public static final class Chassis {
        public static double STRAFE_MULTIPLIER = 1.0;
        public static double DEADZONE = 0.04;

        public static double DRIVE_EXPONENT = 1.3;
        public static double ROTATION_EXPONENT = 1.2;

        public static double ROTATION_SCALE = 1.0;
    }

    @Configurable
    public static final class Intake {
        public static double BALL_INTAKE_OFF = 0.0;
        public static double BALL_INTAKE_ON = 1.0;

        public static double FLOWER_ON = 0.0;
        public static double FLOWER_OFF = 0.8;
        public static double FLOWER_COMPACT = 1.0;
    }

    @Configurable
    public static final class Net {
        public static double NET_ON = 1.0;
        public static double NET_OFF = 0.0;
    }

    @Configurable
    public static final class TeleOp {
        public static double SPEED_SLOW = 0.3;
        public static double SPEED_NORMAL = 1.0;

        public static double STEP_TURRET_ADJUSTMENT = 0.5;
        public static double STEP_HOOD_ADJUSTMENT = 5.0 / 350.0; // ~5° on Axon MAX MK2 (500-2500 us)
        public static int STEP_RPM_ADJUSTMENT = 100;

        public static double READY_RPM_TOLERANCE = 150.0;
        public static double READY_ANGLE_TOLERANCE_DEG = 5.0;

        public static GamepadInput INPUT_TOGGLE_DRIVE_MODE = GamepadInput.Guide;
        public static GamepadInput INPUT_TOGGLE_SLOW = GamepadInput.X;
        public static GamepadInput INPUT_X_STICK = GamepadInput.LeftStickX;
        public static GamepadInput INPUT_Y_STICK = GamepadInput.LeftStickY;
        public static GamepadInput INPUT_ROTATION_STICK = GamepadInput.RightStickX;

        public static GamepadInput INPUT_PREV_AIM_MODE = GamepadInput.LeftBumper;
        public static GamepadInput INPUT_NEXT_AIM_MODE = GamepadInput.RightBumper;
        public static GamepadInput AIM_STICK_INPUT = GamepadInput.LeftStickX;
        public static GamepadInput INPUT_AIM_HOOD_UP = GamepadInput.DpadUp;
        public static GamepadInput INPUT_AIM_HOOD_DOWN = GamepadInput.DpadDown;
        public static GamepadInput INPUT_AIM_INC_RPM = GamepadInput.DpadRight;
        public static GamepadInput INPUT_AIM_DEC_RPM = GamepadInput.DpadLeft;

        public static GamepadInput INPUT_TOGGLE_NET = GamepadInput.X;

        public static GamepadInput INPUT_INTAKE_IN = GamepadInput.RightTrigger;
        public static GamepadInput INPUT_INTAKE_OUT = GamepadInput.LeftTrigger;
        public static GamepadInput INPUT_TOGGLE_FLOWER_INTAKE = GamepadInput.Y;

        public static GamepadInput INPUT_TOGGLE_FLYWHEEL = GamepadInput.A;

        public static double FLYWHEEL_RPM = 4000;
    }

    @Configurable
    public static final class Auto {
        public enum Routine {
            LEAVE,
            LEAVE_PARK,
            SHOOT_LEAVE_PARK,
            SHOOT_LEAVE_SHOOT_PARK,
        }

        public static double RPM_TOLERANCE = 500;
        public static double RPM_TIMEOUT_MS = 2000;
        public static double FLOWER_DURATION_MS = 1500;
        public static double SHOOT_DURATION_MS = 3000;

        @Option
        public static Routine ROUTINE = Routine.LEAVE_PARK;
    }

    public static void logShortInfo(Logger logger) {
        logger.info(
                "%s #%s | %s Build | v%s",
                Software.TEAM_NAME,
                Software.TEAM_NUMBER,
                Software.TYPE,
                Software.VERSION);
    }
}
