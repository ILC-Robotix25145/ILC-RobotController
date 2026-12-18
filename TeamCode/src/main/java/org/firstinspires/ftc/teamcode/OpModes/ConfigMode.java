package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.Util.ConfigMenu.ConfigClassScanner;
import org.firstinspires.ftc.teamcode.Util.ConfigMenu.ConfigMenu;
import org.firstinspires.ftc.teamcode.Util.ConfigMenu.OptionsManager;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager;

import java.util.List;

@Utility(name = "Config Menu")
public class ConfigMode extends LinearOpMode {

    @Override
    public void runOpMode() {
        GamepadManager pad1 = new GamepadManager(gamepad1);
        GamepadManager pad2 = new GamepadManager(gamepad2);

        List<Class<?>> configClasses = ConfigClassScanner.findConfigClasses(hardwareMap.appContext);

        OptionsManager manger = new OptionsManager(hardwareMap.appContext, configClasses);
        ConfigMenu menu = new ConfigMenu(telemetry, pad1, pad2, manger, configClasses);

        while (!isStopRequested()) {
            menu.update();
            menu.draw();
            telemetry.update();
            pad1.update(gamepad1);
            pad2.update(gamepad2);

            sleep(20);
        }
    }
}