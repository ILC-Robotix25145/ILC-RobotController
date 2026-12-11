package org.firstinspires.ftc.teamcode.Util.Gamepad;

import com.qualcomm.robotcore.hardware.Gamepad;

import java.util.BitSet;

public class GamepadManager {
    private Gamepad gamepad;

    private final BitSet currentButtons;
    private final BitSet previousButtons;

    public GamepadManager(Gamepad gamepad) {
        this.gamepad = gamepad;
        currentButtons = new BitSet(GamepadInput.values().length);
        previousButtons = new BitSet(GamepadInput.values().length);
    }

    public boolean isPressed(GamepadInput input) {
        if (!isDigital(input)) return false;
        return currentButtons.get(input.ordinal());
    }

    public boolean isJustPressed(GamepadInput input) {
        return isPressed(input) && !wasPressed(input);
    }

    public boolean isReleased(GamepadInput input) {
        return !isPressed(input);
    }

    public boolean isJustReleased(GamepadInput input) {
        return !isPressed(input) && wasPressed(input);
    }

    private boolean wasPressed(GamepadInput input) {
        return isDigital(input) && previousButtons.get(input.ordinal());
    }

    public int getDirectionPressed(GamepadInput positive, GamepadInput negative) {
        return (isPressed(positive) ? 1 : 0) - (isPressed(negative) ? 1 : 0);
    }

    public int getDirectionJustPressed(GamepadInput positive, GamepadInput negative) {
        return (isJustPressed(positive) ? 1 : 0) - (isJustPressed(negative) ? 1 : 0);
    }

    public double getAnalog(GamepadInput input) {
        switch (input) {
            case LeftTrigger:
            case RightTrigger:
                return getTriggerPos(input);

            case LeftStickX:
            case LeftStickY:
            case RightStickX:
            case RightStickY:
                return getStickPos(input);

            default:
                return 0;
        }
    }

    public double getTriggerPos(GamepadInput trigger) {
        switch (trigger) {
            case LeftTrigger:
                return gamepad.left_trigger;
            case RightTrigger:
                return gamepad.right_trigger;
            default:
                return 0;
        }
    }

    public double getStickPos(GamepadInput stick) {
        switch (stick) {
            case LeftStickX:
                return gamepad.left_stick_x;
            case LeftStickY:
                return gamepad.left_stick_y;
            case RightStickX:
                return gamepad.right_stick_x;
            case RightStickY:
                return gamepad.right_stick_y;
            default:
                return 0;
        }
    }

    public void update(Gamepad gamepad) {
        this.gamepad = gamepad;
        previousButtons.clear();
        previousButtons.or(currentButtons);

        currentButtons.clear();
        for (GamepadInput input : GamepadInput.values()) {
            if (isDigital(input) && readButton(gamepad, input)) {
                currentButtons.set(input.ordinal());
            }
        }
    }

    private static boolean isDigital(GamepadInput input) {
        return input.ordinal() < GamepadInput.LeftStickX.ordinal();
    }

    private static boolean readButton(Gamepad gamepad, GamepadInput input) {
        switch (input) {
            case A:
                return gamepad.a;
            case B:
                return gamepad.b;
            case X:
                return gamepad.x;
            case Y:
                return gamepad.y;
            case Circle:
                return gamepad.circle;
            case Cross:
                return gamepad.cross;
            case Square:
                return gamepad.square;
            case Triangle:
                return gamepad.triangle;
            case LeftBumper:
                return gamepad.left_bumper;
            case RightBumper:
                return gamepad.right_bumper;
            case LeftTrigger:
                return gamepad.left_trigger > 0.0;
            case RightTrigger:
                return gamepad.right_trigger > 0.0;
            case DpadUp:
                return gamepad.dpad_up;
            case DpadDown:
                return gamepad.dpad_down;
            case DpadLeft:
                return gamepad.dpad_left;
            case DpadRight:
                return gamepad.dpad_right;
            case Start:
                return gamepad.start;
            case Back:
                return gamepad.back;
            case Guide:
                return gamepad.guide;
            case Share:
                return gamepad.share;
            case Options:
                return gamepad.options;
            case PS:
                return gamepad.ps;
            case LeftStickButton:
                return gamepad.left_stick_button;
            case RightStickButton:
                return gamepad.right_stick_button;
            default:
                return false;
        }
    }

}
