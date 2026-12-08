package org.firstinspires.ftc.teamcode.Util;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

import org.firstinspires.ftc.teamcode.Global.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Configurable
public class ShootLookupRecorder {
    public static double RPM_DROP_THRESHOLD = 150.0;
    public static double MIN_SHOOT_RPM = 500.0;
    public static long SHOT_COOLDOWN_MS = 500;

    public static class ShotEntry {
        public final double distance;
        public final double robotX;
        public final double robotY;
        public final double hoodAngle;
        public final double rpm;

        public ShotEntry(double distance, double robotX, double robotY, double hoodAngle, double rpm) {
            this.distance = distance;
            this.robotX = robotX;
            this.robotY = robotY;
            this.hoodAngle = hoodAngle;
            this.rpm = rpm;
        }

        public String toTableRow() {
            return String.format(
                    Locale.US,
                    "dist=%.2f | x=%.2f | y=%.2f | hood=%.3f | rpm=%.0f",
                    distance, robotX, robotY, hoodAngle, rpm
            );
        }
    }

    private final List<ShotEntry> savedEntries = new ArrayList<>();
    private ShotEntry pendingEntry = null;

    private double prevRpm = 0.0;
    private long lastShotTimeMs = 0;

    /**
     * Call every loop with current flywheel RPM, hood position, and robot pose.
     * Detects when a ball enters the flywheel via RPM drop and stores the pre-drop RPM
     * as a pending entry until {@link #savePending()} is called.
     */
    public void update(double currentRpm, double hoodAngle, double robotX, double robotY) {
        long now = System.currentTimeMillis();
        double rpmDrop = prevRpm - currentRpm;

        if (prevRpm >= MIN_SHOOT_RPM
                && rpmDrop >= RPM_DROP_THRESHOLD
                && (now - lastShotTimeMs) >= SHOT_COOLDOWN_MS) {
            double targetX = World.getTargetX(robotX);
            double targetY = World.getTargetY(robotY);
            double distance = Algebra.distance(robotX, robotY, targetX, targetY);

            pendingEntry = new ShotEntry(distance, robotX, robotY, hoodAngle, prevRpm);
            lastShotTimeMs = now;
        }

        prevRpm = currentRpm;
    }

    /**
     * Saves the pending shot entry into the first empty row of
     * {@link TurretConfig#RECORDED_SHOOT_TABLE}.
     * @return true if a pending entry was saved, false if nothing was pending or table is full.
     */
    public boolean savePending() {
        if (pendingEntry == null) {
            return false;
        }

        for (int i = 0; i < TurretConfig.RECORDED_SHOOT_TABLE.length; i++) {
            double[] row = TurretConfig.RECORDED_SHOOT_TABLE[i];
            if (isRowEmpty(row)) {
                row[0] = pendingEntry.distance;
                row[1] = pendingEntry.robotX;
                row[2] = pendingEntry.robotY;
                row[3] = pendingEntry.hoodAngle;
                row[4] = pendingEntry.rpm;
                savedEntries.add(pendingEntry);
                pendingEntry = null;
                return true;
            }
        }
        return false;
    }

    private boolean isRowEmpty(double[] row) {
        for (double v : row) {
            if (v != 0.0) {
                return false;
            }
        }
        return true;
    }

    public void discardPending() {
        pendingEntry = null;
    }

    public ShotEntry getPendingEntry() {
        return pendingEntry;
    }

    public List<ShotEntry> getSavedEntries() {
        return savedEntries;
    }

    /**
     * Publishes pending status and the saved lookup table to Panels telemetry.
     */
    public void logToPanels(Logger logger) {
        TelemetryManager panels = PanelsTelemetry.INSTANCE.getTelemetry();

        if (pendingEntry != null) {
            String pendingMsg = "PENDING SHOT (press Save): " + pendingEntry.toTableRow();
            logger.infoLine(pendingMsg);
            panels.debug(pendingMsg);
        }

        if (!savedEntries.isEmpty()) {
            panels.debug("=== SHOOT LOOKUP TABLE (" + savedEntries.size() + ") ===");
            for (int i = 0; i < savedEntries.size(); i++) {
                panels.debug(String.format(Locale.US, "[%d] %s", i + 1, savedEntries.get(i).toTableRow()));
            }
        }
    }
}
