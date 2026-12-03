/*
 * Modificări:
 * - Conectat `PanelsTelemetry.INSTANCE.getTelemetry()` în `log(...)` și `logLine(...)`.
 * - De ce: Orice mesaj logat prin `Logger` să apară automat și în Panels.
 * - Înainte vs Acum: Înainte scria doar în `telemetry`; acum scrie în paralel și în `panelsTelemetry`.
 */
package org.firstinspires.ftc.teamcode.Util;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Logger {
    public enum Level {
        NONE,
        ERROR,
        WARN,
        INFO,
        DEBUG
    }
    public Level level;

    private final Telemetry telemetry;
    private final TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

    public Logger(Telemetry telemetry) {
        this(telemetry, Level.DEBUG);
    }
    public Logger(Telemetry telemetry, Level level) {
        this.telemetry = telemetry;
        this.level = level;
    }

    public void error(String message, Object... args) {
        log(Level.ERROR, "ERROR", message, args);
    }
    public void warn(String message, Object... args) {
        log(Level.WARN, "WARN", message, args);
    }
    public void info(String message, Object... args) {
        log(Level.INFO, "INFO", message, args);
    }
    public void debug(String message, Object... args) {
        log(Level.DEBUG, "DEBUG", message, args);
    }

    public void errorLine(String line) {
        logLine(Level.ERROR, line);
    }
    public void warnLine(String line) {
        logLine(Level.WARN, line);
    }
    public void infoLine(String line) {
        logLine(Level.INFO, line);
    }
    public void debugLine(String line) {
        logLine(Level.DEBUG, line);
    }

    private void log(Level messageLevel, String tag, String message, Object... args) {
        if (!shouldLog(messageLevel))
            return;

        telemetry.addData(tag, message, args);
        panelsTelemetry.debug(tag + ": " + String.format(message, args));
    }
    private void logLine(Level messageLevel, String line) {
        if (!shouldLog(messageLevel))
            return;

        telemetry.addLine(line);
        panelsTelemetry.debug(line);
    }

    private boolean shouldLog(Level messageLevel) {
        return level != Level.NONE
                && messageLevel.ordinal() <= level.ordinal();
    }
}
