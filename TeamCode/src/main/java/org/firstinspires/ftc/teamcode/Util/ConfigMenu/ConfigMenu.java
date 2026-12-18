package org.firstinspires.ftc.teamcode.Util.ConfigMenu;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadInput;
import org.firstinspires.ftc.teamcode.Util.Gamepad.GamepadManager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class ConfigMenu {
    private final Telemetry telemetry;
    private final GamepadManager gm1;
    private final GamepadManager gm2;
    private final OptionsManager manager;
    private final List<ConfigRow> rows = new ArrayList<>();
    private int selected = 0;

    public ConfigMenu(Telemetry telemetry, GamepadManager gm1, GamepadManager gm2, OptionsManager manager, List<Class<?>> configClasses) {
        this.telemetry = telemetry;
        this.gm1 = gm1;
        this.gm2 = gm2;
        this.manager = manager;
        manager.loadAll();

        for (int i=0; i < configClasses.size(); i++){
            for (Field field : configClasses.get(i).getDeclaredFields()) {
                if (isValidField(field)){
                    rows.add(new ConfigRow(field, configClasses.get(i)));
                }
            }
        }
    }

    public static boolean isValidField(Field field){
        int mods = field.getModifiers();

        if (field.isSynthetic()) return false;
        if (!Modifier.isPublic(mods)) return false;
        if (!Modifier.isStatic(mods))  return false;
        if (Modifier.isFinal(mods)) return false;
        if (field.getAnnotation(Option.class) == null) return false;

        return true;
    }

    public void update() {
        int count = rows.size();
        if (count == 0){
            return;
        }

        boolean shouldMoveDown = gm1.isJustPressed(GamepadInput.DpadDown) || gm2.isJustPressed(GamepadInput.DpadDown);
        boolean shouldMoveUp = gm1.isJustPressed(GamepadInput.DpadUp) || gm2.isJustPressed(GamepadInput.DpadUp);
        if (shouldMoveDown) {
            selected = (selected + 1) % count;
        } else if (shouldMoveUp) {
            selected = (selected - 1 + count) % count;
        }

        boolean shouldSave = gm1.isJustPressed(GamepadInput.A) || gm2.isJustPressed(GamepadInput.A);
        if (shouldSave)
            manager.saveAll();

        ConfigRow row = rows.get(selected);
        boolean shouldMoveNext = gm1.isJustPressed(GamepadInput.DpadRight) || gm2.isJustPressed(GamepadInput.DpadRight);
        boolean shouldMovePrev = gm1.isJustPressed(GamepadInput.DpadLeft) || gm2.isJustPressed(GamepadInput.DpadLeft);
        if (shouldMoveNext)
            row.next();
        else if (shouldMovePrev)
            row.prev();
    }

    public void draw() {
        Class<?> lastRowClass = null;
        telemetry.addLine("=== Robot Config ===");
        if (rows.size() == 0){
            telemetry.addLine("No config options found!");
            return;
        }

        for (int i = 0; i < rows.size(); i++) {
            ConfigRow row = rows.get(i);
            if (row.getRowClass() != lastRowClass){
                telemetry.addLine(row.getRowClass().getSimpleName());
                lastRowClass = row.getRowClass();
            }
            String marker = (i == selected) ? "> " : "  ";
            telemetry.addLine("  " + marker + row.getLabel() + ": " + row.display());
        }

        telemetry.addLine("D-pad: up/down = select, left/right = change, A = save config");
    }
}