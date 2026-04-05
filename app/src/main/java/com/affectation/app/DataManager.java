package com.affectation.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.util.Log;

import org.xmlpull.v1.XmlSerializer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.util.Xml;

public class DataManager {

    private static final String TAG = "DataManager";
    private static final String PREFS_SHIFTS = "prefs_shifts";
    private static final String PREFS_LINES = "prefs_lines";
    private static final String PREFS_COUNTS = "prefs_counts";
    private static final String PREFS_TARGETS = "prefs_targets";
    private static final String PREFS_GENERAL = "prefs_general";

    private final Context context;

    public DataManager(Context context) {
        this.context = context.getApplicationContext();
    }

    // ─── Shifts ──────────────────────────────────────────────────────────────

    public List<Shift> loadShifts() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_SHIFTS, Context.MODE_PRIVATE);
        int count = prefs.getInt("count", 0);
        List<Shift> shifts = new ArrayList<>();
        if (count == 0) {
            // Defaults
            String[][] defaults = {
                    { "shift_1", "Équipe 1", "08:00", "16:00" },
                    { "shift_2", "Équipe 2", "16:00", "00:00" },
                    { "shift_3", "Équipe 3", "00:00", "08:00" }
            };
            for (String[] def : defaults) {
                Shift s = new Shift(def[0], def[1]);
                s.setStartTime(def[2]);
                s.setEndTime(def[3]);
                shifts.add(s);
            }
            saveShifts(shifts);
            return shifts;
        }
        for (int i = 0; i < count; i++) {
            String id = prefs.getString("id_" + i, "shift_" + i);
            String name = prefs.getString("name_" + i, "Équipe " + (i + 1));
            String start = prefs.getString("start_" + i, "08:00");
            String end = prefs.getString("end_" + i, "16:00");
            Shift s = new Shift(id, name);
            s.setStartTime(start);
            s.setEndTime(end);
            shifts.add(s);
        }
        return shifts;
    }

    public void saveShifts(List<Shift> shifts) {
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_SHIFTS, Context.MODE_PRIVATE).edit();
        ed.putInt("count", shifts.size());
        for (int i = 0; i < shifts.size(); i++) {
            Shift s = shifts.get(i);
            ed.putString("id_" + i, s.getId());
            ed.putString("name_" + i, s.getName());
            ed.putString("start_" + i, s.getStartTime());
            ed.putString("end_" + i, s.getEndTime());
        }
        ed.apply();
    }

    // ─── Lines ───────────────────────────────────────────────────────────────

    public List<ProductionLine> loadLines() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_LINES, Context.MODE_PRIVATE);
        int count = prefs.getInt("count", 0);
        List<ProductionLine> lines = new ArrayList<>();
        if (count == 0) {
            for (int i = 1; i <= 11; i++) {
                lines.add(new ProductionLine("line_" + i, "Ligne " + i));
            }
            // Add Special Line as the 12th one (or extra)
            lines.add(new ProductionLine(ProductionLine.ID_SPECIAL, "Cer_IND_Montage"));
            saveLines(lines);
            return lines;
        }
        boolean specialFound = false;
        for (int i = 0; i < count; i++) {
            String id = prefs.getString("id_" + i, "line_" + i);
            String name = prefs.getString("name_" + i, "Ligne " + (i + 1));
            ProductionLine pl = new ProductionLine(id, name);
            if (pl.isSpecial()) {
                pl.setVisible(true);
                specialFound = true;
                lines.add(0, pl); // Move to top
            } else {
                pl.setVisible(prefs.getBoolean("visible_" + i, true));
                lines.add(pl);
            }
        }
        if (!specialFound) {
            ProductionLine sp = new ProductionLine(ProductionLine.ID_SPECIAL, "Cer_IND_Montage");
            sp.setVisible(true);
            lines.add(0, sp);
            saveLines(lines);
        }
        return lines;
    }

    public void saveLines(List<ProductionLine> lines) {
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_LINES, Context.MODE_PRIVATE).edit();
        ed.putInt("count", lines.size());
        for (int i = 0; i < lines.size(); i++) {
            ProductionLine pl = lines.get(i);
            ed.putString("id_" + i, pl.getId());
            ed.putString("name_" + i, pl.getName());
            ed.putBoolean("visible_" + i, pl.isSpecial() || pl.isVisible());
        }
        ed.apply();
    }

    // ─── Worker Counts ────────────────────────────────────────────────────────

    public void saveCount(String shiftId, String lineId, int count) {
        context.getSharedPreferences(PREFS_COUNTS, Context.MODE_PRIVATE)
                .edit().putInt(shiftId + "_" + lineId, count).apply();
    }

    public int loadCount(String shiftId, String lineId) {
        return context.getSharedPreferences(PREFS_COUNTS, Context.MODE_PRIVATE)
                .getInt(shiftId + "_" + lineId, 0);
    }

    public boolean loadPersonnel(String shiftId, String lineId, String pos) {
        return context.getSharedPreferences(PREFS_COUNTS, Context.MODE_PRIVATE)
                .getBoolean("personnel_" + shiftId + "_" + lineId + "_" + pos, false);
    }

    public void savePersonnel(String shiftId, String lineId, String pos, boolean present) {
        context.getSharedPreferences(PREFS_COUNTS, Context.MODE_PRIVATE)
                .edit().putBoolean("personnel_" + shiftId + "_" + lineId + "_" + pos, present).apply();
    }

    public void resetCounts(String shiftId, List<ProductionLine> lines) {
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_COUNTS, Context.MODE_PRIVATE).edit();
        for (ProductionLine l : lines) {
            ed.putInt(shiftId + "_" + l.getId(), 0);
        }
        ed.apply();
    }

    // ─── Targets ─────────────────────────────────────────────────────────────

    public void saveTarget(String shiftId, String lineId, int target) {
        context.getSharedPreferences(PREFS_TARGETS, Context.MODE_PRIVATE)
                .edit().putInt(shiftId + "_" + lineId, target).apply();
    }

    public int loadTarget(String shiftId, String lineId) {
        return context.getSharedPreferences(PREFS_TARGETS, Context.MODE_PRIVATE)
                .getInt(shiftId + "_" + lineId, 0);
    }

    // ─── XML Backup ──────────────────────────────────────────────────────────

    public void backupShiftToXml(Shift shift, List<ProductionLine> lines) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        String datePart = timestamp.substring(0, 10);
        String timePart = timestamp.substring(11).replace("-", ":");
        String safeName = shift.getName().replace(" ", "_");
        String fileName = "affectation_" + timestamp + "_" + safeName + ".xml";

        File backupDir = getBackupDir();
        if (backupDir == null) {
            Log.e(TAG, "Cannot access backup directory");
            return;
        }

        File file = new File(backupDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            XmlSerializer xs = Xml.newSerializer();
            xs.setOutput(fos, "UTF-8");
            xs.startDocument("UTF-8", true);
            xs.startTag(null, "shift_backup");
            xs.attribute(null, "date", datePart);
            xs.attribute(null, "time", timePart);
            xs.attribute(null, "shift", shift.getName());
            xs.attribute(null, "start_time", shift.getStartTime());
            xs.attribute(null, "end_time", shift.getEndTime());

            // Calculate totals
            int totalHPresent = 0;
            int totalHTarget = 0;
            int totalWPresent = 0;
            int totalWTarget = 0;
            int totalCIMPresent = 0;
            int totalCIMTarget = 0;

            for (ProductionLine line : lines) {
                if (!line.isVisible())
                    continue;
                if (line.isSpecial()) {
                    totalCIMPresent += loadCount(shift.getId(), line.getId() + "_cerclage");
                    totalCIMPresent += loadCount(shift.getId(), line.getId() + "_induser");
                    totalCIMPresent += loadCount(shift.getId(), line.getId() + "_montage");
                    totalCIMTarget += loadTarget(shift.getId(), line.getId() + "_cerclage");
                    totalCIMTarget += loadTarget(shift.getId(), line.getId() + "_induser");
                    totalCIMTarget += loadTarget(shift.getId(), line.getId() + "_montage");
                } else {
                    totalHTarget += 2;
                    if (loadPersonnel(shift.getId(), line.getId(), "versement"))
                        totalHPresent++;
                    if (loadPersonnel(shift.getId(), line.getId(), "paletisation"))
                        totalHPresent++;
                    totalWPresent += loadCount(shift.getId(), line.getId());
                    totalWTarget += loadTarget(shift.getId(), line.getId());
                }
            }

            xs.attribute(null, "total_h_present", String.valueOf(totalHPresent));
            xs.attribute(null, "total_h_target", String.valueOf(totalHTarget));
            xs.attribute(null, "total_w_present", String.valueOf(totalWPresent));
            xs.attribute(null, "total_w_target", String.valueOf(totalWTarget));
            xs.attribute(null, "total_cim_present", String.valueOf(totalCIMPresent));
            xs.attribute(null, "total_cim_target", String.valueOf(totalCIMTarget));

            for (ProductionLine line : lines) {
                if (!line.isVisible())
                    continue;

                xs.startTag(null, "line");
                xs.attribute(null, "name", line.getName());
                if (line.isSpecial()) {
                    xs.attribute(null, "cerclage",
                            String.valueOf(loadCount(shift.getId(), line.getId() + "_cerclage")));
                    xs.attribute(null, "induser", String.valueOf(loadCount(shift.getId(), line.getId() + "_induser")));
                    xs.attribute(null, "montage", String.valueOf(loadCount(shift.getId(), line.getId() + "_montage")));
                    xs.attribute(null, "target_cerclage",
                            String.valueOf(loadTarget(shift.getId(), line.getId() + "_cerclage")));
                    xs.attribute(null, "target_induser",
                            String.valueOf(loadTarget(shift.getId(), line.getId() + "_induser")));
                    xs.attribute(null, "target_montage",
                            String.valueOf(loadTarget(shift.getId(), line.getId() + "_montage")));
                } else {
                    int target = loadTarget(shift.getId(), line.getId());
                    int manualCount = loadCount(shift.getId(), line.getId());
                    boolean vers = loadPersonnel(shift.getId(), line.getId(), "versement");
                    boolean pal = loadPersonnel(shift.getId(), line.getId(), "paletisation");

                    xs.attribute(null, "workers", String.valueOf(manualCount));
                    xs.attribute(null, "versement", String.valueOf(vers));
                    xs.attribute(null, "paletisation", String.valueOf(pal));
                    xs.attribute(null, "target", String.valueOf(target));
                }
                xs.endTag(null, "line");
            }
            xs.endTag(null, "shift_backup");
            xs.endDocument();
            Log.d(TAG, "Backup saved: " + file.getAbsolutePath());
        } catch (IOException e) {
            Log.e(TAG, "Backup failed", e);
        }
    }

    public File getBackupDir() {
        File dir = context.getExternalFilesDir("backups");
        if (dir != null && !dir.exists())
            dir.mkdirs();
        return dir;
    }

    public boolean deleteBackup(String fileName) {
        File dir = getBackupDir();
        if (dir == null)
            return false;
        File file = new File(dir, fileName);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    public void deleteAllBackups() {
        File dir = getBackupDir();
        if (dir == null || !dir.exists())
            return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files)
                f.delete();
        }
    }

    public float getFontScale() {
        return context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .getFloat("font_scale", 1.0f);
    }

    public void setFontScale(float scale) {
        float fixed = Math.round(scale * 10.0f) / 10.0f;
        context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .edit().putFloat("font_scale", fixed).commit();
    }

    public Context getContext() {
        return context;
    }

    public float getCircleScale() {
        return context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .getFloat("circle_scale", 1.0f);
    }

    public void setCircleScale(float scale) {
        float fixed = Math.round(scale * 10.0f) / 10.0f;
        context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .edit().putFloat("circle_scale", fixed).commit();
    }

    public float getButtonScale() {
        return context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .getFloat("button_scale", 1.0f);
    }

    public void setButtonScale(float scale) {
        float fixed = Math.round(scale * 10.0f) / 10.0f;
        context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .edit().putFloat("button_scale", fixed).commit();
    }

    public boolean isScalingExpanded() {
        return context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .getBoolean("scaling_expanded", false);
    }

    public void setScalingExpanded(boolean expanded) {
        context.getSharedPreferences(PREFS_GENERAL, Context.MODE_PRIVATE)
                .edit().putBoolean("scaling_expanded", expanded).commit();
    }
}
