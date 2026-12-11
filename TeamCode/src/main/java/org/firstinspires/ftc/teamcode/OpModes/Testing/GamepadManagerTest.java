
package org.firstinspires.ftc.teamcode.OpModes.Testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;

@Utility(name = "GamepadManager Test")
public class GamepadManagerTest extends OpMode {

    private org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager gamepad1Manager;
    private org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager gamepad2Manager;

    @Override
    public void init() {
        gamepad1Manager = new org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager(gamepad1);
        gamepad2Manager = new org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager(gamepad2);

        telemetry.addLine("Gamepad Test Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {

        displayGamepad("GAMEPAD 1", gamepad1Manager);
        telemetry.addLine();

        displayGamepad("GAMEPAD 2", gamepad2Manager);
        telemetry.update();

        gamepad1Manager.update(gamepad1);
        gamepad2Manager.update(gamepad2);
    }

    private void displayGamepad(String name, org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager manager) {

        telemetry.addLine("========== " + name + " ==========");

        telemetry.addLine("--- Buttons ---");
        for (GamepadInput input : GamepadInput.values()) {
            if (manager.isPressed(input)) {
                telemetry.addData(input.name(), "PRESSED");
                if (manager.isJustPressed(input)) {
                    telemetry.addData(input.name() + " Event", "JUST PRESSED");
                }
            }
        }

        telemetry.addLine("--- Left Stick ---");
        telemetry.addData("X", "%.3f", manager.getStickPos(GamepadInput.LeftStickX));
        telemetry.addData("Y", "%.3f", manager.getStickPos(GamepadInput.LeftStickY));

        telemetry.addLine("--- Right Stick ---");
        telemetry.addData("X", "%.3f", manager.getStickPos(GamepadInput.RightStickX));
        telemetry.addData("Y", "%.3f", manager.getStickPos(GamepadInput.RightStickY));

        // Triggers
        telemetry.addLine("--- Triggers ---");
        telemetry.addData("Left Trigger", manager.getTriggerPos(GamepadInput.LeftTrigger));
        telemetry.addData("Right Trigger", manager.getTriggerPos(GamepadInput.RightTrigger));

        // Directional inputs
        telemetry.addLine("--- Directions ---");
        telemetry.addData("D-Pad X",
                manager.getDirectionPressed(
                        GamepadInput.DpadRight,
                        GamepadInput.DpadLeft
                ));
        telemetry.addData("D-Pad Y",
                manager.getDirectionPressed(
                        GamepadInput.DpadUp,
                        GamepadInput.DpadDown
                ));

        telemetry.addData("D-Pad X Just Down",
                manager.getDirectionJustPressed(
                        GamepadInput.DpadRight,
                        GamepadInput.DpadLeft
                ));
        telemetry.addData("D-Pad Y Just Down",
                manager.getDirectionJustPressed(
                        GamepadInput.DpadUp,
                        GamepadInput.DpadDown
                ));
    }
}
