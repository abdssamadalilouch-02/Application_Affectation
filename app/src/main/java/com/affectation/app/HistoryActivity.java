package com.affectation.app;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HistoryActivity extends BaseActivity implements HistoryAdapter.Listener {

    private static final String TAG = "HistoryActivity";
    private DataManager dataManager;
    private List<HistoryEntry> entries;
    private RecyclerView recycler;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recycler = findViewById(R.id.recyclerHistory);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        tvEmpty = findViewById(R.id.tvEmpty);

        findViewById(R.id.btnDeleteAll).setOnClickListener(v -> showDeleteAllConfirmation());

        dataManager = new DataManager(this);
        refreshList();
    }

    private void refreshList() {
        entries = loadHistory(dataManager);
        if (entries.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            recycler.setAdapter(new HistoryAdapter(entries, this));
        }
    }

    @Override
    public void onDelete(int pos) {
        HistoryEntry entry = entries.get(pos);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Voulez-vous supprimer ce rapport d'historique ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    deleteFile(entry);
                    refreshList();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showDeleteAllConfirmation() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Supprimer l'historique")
                .setMessage("Voulez-vous supprimer TOUS les rapports d'historique ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    dataManager.deleteAllBackups();
                    refreshList();
                    android.widget.Toast.makeText(this, "Historique effacé", android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteFile(HistoryEntry entry) {
        String safeName = entry.getShiftName().replace(" ", "_");
        String fileName = "affectation_" + entry.getDate() + "_" + entry.getTime().replace(":", "-") + "_" + safeName
                + ".xml";
        if (dataManager.deleteBackup(fileName)) {
            android.widget.Toast.makeText(this, "Supprimé", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private List<HistoryEntry> loadHistory(DataManager dataManager) {
        List<HistoryEntry> result = new ArrayList<>();
        File backupDir = dataManager.getBackupDir();
        if (backupDir == null || !backupDir.exists())
            return result;

        File[] files = backupDir.listFiles(f -> f.getName().endsWith(".xml"));
        if (files == null)
            return result;

        for (File file : files) {
            HistoryEntry entry = parseXml(file);
            if (entry != null)
                result.add(entry);
        }

        // Sort newest first
        Collections.sort(result, (a, b) -> (b.getDate() + b.getTime()).compareTo(a.getDate() + a.getTime()));

        return result;
    }

    private HistoryEntry parseXml(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(fis, "UTF-8");

            String shiftName = "", date = "", time = "", start = "", end = "";
            int tHP = 0, tHT = 0, tWP = 0, tWT = 0, tCP = 0, tCT = 0;
            List<String> lineNames = new ArrayList<>();
            List<Integer> workers = new ArrayList<>();
            List<Integer> targets = new ArrayList<>();
            List<Boolean> versements = new ArrayList<>();
            List<Boolean> paletisations = new ArrayList<>();
            List<Integer> cerCounts = new ArrayList<>();
            List<Integer> indCounts = new ArrayList<>();
            List<Integer> monCounts = new ArrayList<>();
            List<Integer> cerTargs = new ArrayList<>();
            List<Integer> indTargs = new ArrayList<>();
            List<Integer> monTargs = new ArrayList<>();

            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if ("shift_backup".equals(tag)) {
                        shiftName = safeAttr(parser, "shift");
                        date = safeAttr(parser, "date");
                        time = safeAttr(parser, "time");
                        start = safeAttr(parser, "start_time");
                        end = safeAttr(parser, "end_time");
                        tHP = safeInt(parser, "total_h_present", 0);
                        tHT = safeInt(parser, "total_h_target", 0);
                        tWP = safeInt(parser, "total_w_present", 0);
                        tWT = safeInt(parser, "total_w_target", 0);
                        tCP = safeInt(parser, "total_cim_present", 0);
                        tCT = safeInt(parser, "total_cim_target", 0);
                    } else if ("line".equals(tag)) {
                        String name = safeAttr(parser, "name");
                        int t = safeInt(parser, "target", 0);
                        int w = safeInt(parser, "workers", 0);
                        boolean vers = Boolean.parseBoolean(safeAttr(parser, "versement"));
                        boolean pal = Boolean.parseBoolean(safeAttr(parser, "paletisation"));

                        lineNames.add(name);
                        workers.add(w);
                        targets.add(t);
                        versements.add(vers);
                        paletisations.add(pal);

                        cerCounts.add(safeInt(parser, "cerclage", 0));
                        indCounts.add(safeInt(parser, "induser", 0));
                        monCounts.add(safeInt(parser, "montage", 0));
                        cerTargs.add(safeInt(parser, "target_cerclage", 0));
                        indTargs.add(safeInt(parser, "target_induser", 0));
                        monTargs.add(safeInt(parser, "target_montage", 0));
                    }
                }
                event = parser.next();
            }
            return new HistoryEntry(shiftName, date, time, start, end, lineNames, workers, targets, versements,
                    paletisations, cerCounts, indCounts, monCounts, cerTargs, indTargs, monTargs,
                    tHP, tHT, tWP, tWT, tCP, tCT);
        } catch (Exception e) {
            Log.e(TAG, "Error parsing " + file.getName(), e);
            return null;
        }
    }

    private String safeAttr(XmlPullParser p, String attr) {
        String val = p.getAttributeValue(null, attr);
        return val != null ? val : "";
    }

    private int safeInt(XmlPullParser p, String attr, int def) {
        String val = p.getAttributeValue(null, attr);
        if (val == null || val.isEmpty())
            return def;
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return def;
        }
    }
}
