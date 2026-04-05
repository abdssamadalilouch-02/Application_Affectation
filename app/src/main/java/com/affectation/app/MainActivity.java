package com.affectation.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.content.SharedPreferences;
import java.util.Calendar;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity implements ProductionLineAdapter.Listener {

    private static final int REQ_SETTINGS = 100;

    private DataManager dataManager;
    private List<Shift> shifts;
    private List<ProductionLine> lines;
    private List<Integer> targets;
    private int currentShiftIndex = 0;
    private List<ProductionLine> currentVisibleLines;
    private List<Integer> currentVisibleTargets;

    private LinearLayout shiftTabContainer, summaryBar;
    private RecyclerView recyclerLines;
    private TextView tvTotal, tvShiftTime;
    private ProductionLineAdapter adapter;
    private boolean showingReste = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dataManager = new DataManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        shiftTabContainer = findViewById(R.id.shiftTabContainer);
        recyclerLines = findViewById(R.id.recyclerLines);
        tvTotal = findViewById(R.id.tvTotal);
        tvShiftTime = findViewById(R.id.tvShiftTime);
        summaryBar = findViewById(R.id.summaryBar);

        summaryBar.setOnClickListener(v -> {
            showingReste = !showingReste;
            updateSummary();
        });

        recyclerLines.setLayoutManager(new LinearLayoutManager(this));

        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, 1, 1, "Historique")
                .setIcon(android.R.drawable.ic_menu_recent_history)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        menu.add(Menu.NONE, 3, 3, "Sauvegarder")
                .setIcon(android.R.drawable.ic_menu_save)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        menu.add(Menu.NONE, 2, 2, "Paramètres")
                .setIcon(android.R.drawable.ic_menu_preferences)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (item.getItemId() == 3) {
            dataManager.backupShiftToXml(shifts.get(currentShiftIndex), lines);
            android.widget.Toast.makeText(this, "Rapport sauvegardé", android.widget.Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == 2) {
            startActivityForResult(new Intent(this, SettingsActivity.class), REQ_SETTINGS);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SETTINGS) {
            loadData();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        shifts = dataManager.loadShifts();
        lines = dataManager.loadLines();

        if (shifts.isEmpty())
            return;

        checkShiftBoundary();

        currentShiftIndex = getCurrentShiftIndexByTime();
        if (currentShiftIndex >= shifts.size())
            currentShiftIndex = 0;

        buildShiftTabs();
        loadCurrentShift();
    }

    private int getCurrentShiftIndexByTime() {
        Calendar cal = Calendar.getInstance();
        int nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);

        for (int i = 0; i < shifts.size(); i++) {
            Shift s = shifts.get(i);
            int start = parseMins(s.getStartTime());
            int end = parseMins(s.getEndTime());

            if (start < end) {
                if (nowMins >= start && nowMins < end)
                    return i;
            } else {
                // Crosses midnight
                if (nowMins >= start || nowMins < end)
                    return i;
            }
        }
        return 0;
    }

    private int parseMins(String hhmm) {
        try {
            String[] p = hhmm.split(":");
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    private void checkShiftBoundary() {
        if (shifts.isEmpty())
            return;
        SharedPreferences prefs = getSharedPreferences("app_state", MODE_PRIVATE);
        int lastShiftIdx = prefs.getInt("last_active_shift_idx", -1);
        int currentIdx = getCurrentShiftIndexByTime();

        if (lastShiftIdx != -1 && lastShiftIdx != currentIdx && lastShiftIdx < shifts.size()) {
            // Boundary crossed!
            Shift prevShift = shifts.get(lastShiftIdx);
            dataManager.backupShiftToXml(prevShift, lines);
            dataManager.resetCounts(prevShift.getId(), lines);
        }
        prefs.edit().putInt("last_active_shift_idx", currentIdx).apply();
    }

    private void buildShiftTabs() {
        shiftTabContainer.removeAllViews();
        for (int i = 0; i < shifts.size(); i++) {
            final int idx = i;
            Shift shift = shifts.get(i);
            MaterialButton tab = new MaterialButton(this);
            String label = shift.getName() + " (" + shift.getStartTime() + " - " + shift.getEndTime() + ")";
            tab.setText(label);
            tab.setTextSize(10f); // smaller to fit
            tab.setAllCaps(false);
            tab.setCornerRadius(16);

            // Apply style
            if (i == currentShiftIndex) {
                tab.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.tab_active)));
                tab.setTextColor(ContextCompat.getColor(this, R.color.tab_active_text));
            } else {
                tab.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.tab_inactive)));
                tab.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive_text));
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 12, 6);
            tab.setLayoutParams(lp);
            tab.setCornerRadius(48);

            tab.setOnClickListener(v -> switchToShift(idx));
            shiftTabContainer.addView(tab);
        }
    }

    private void switchToShift(int newIndex) {
        if (newIndex == currentShiftIndex)
            return;

        // Just UI switch, no reset! Reset only happens on boundary cross in
        // loadData/onResume
        currentShiftIndex = newIndex;
        buildShiftTabs();
        loadCurrentShift();
    }

    private void loadCurrentShift() {
        if (shifts.isEmpty() || currentShiftIndex >= shifts.size())
            return;
        Shift shift = shifts.get(currentShiftIndex);

        currentVisibleLines = new ArrayList<>();
        currentVisibleTargets = new ArrayList<>();

        for (ProductionLine line : lines) {
            if (line.isVisible()) {
                int count = dataManager.loadCount(shift.getId(), line.getId());
                line.setCurrentWorkers(count);
                currentVisibleLines.add(line);
                currentVisibleTargets.add(dataManager.loadTarget(shift.getId(), line.getId()));
            }
        }

        String startTime = shift.getStartTime() != null ? shift.getStartTime() : "08:00";
        String endTime = shift.getEndTime() != null ? shift.getEndTime() : "16:00";
        tvShiftTime.setText(startTime + " - " + endTime);

        adapter = new ProductionLineAdapter(currentVisibleLines, currentVisibleTargets, this, shift.getId(),
                dataManager);
        recyclerLines.setAdapter(adapter);
        updateSummary();
    }

    @Override
    public void onPersonnelChanged() {
        updateSummary();
    }

    @Override
    public void onPlus(int pos) {
        if (pos < 0 || pos >= currentVisibleLines.size())
            return;
        Shift shift = shifts.get(currentShiftIndex);
        ProductionLine line = currentVisibleLines.get(pos);
        line.setCurrentWorkers(line.getCurrentWorkers() + 1);
        dataManager.saveCount(shift.getId(), line.getId(), line.getCurrentWorkers());
        adapter.notifyItemChanged(pos);
        updateSummary();
    }

    @Override
    public void onMinus(int pos) {
        if (pos < 0 || pos >= currentVisibleLines.size())
            return;
        Shift shift = shifts.get(currentShiftIndex);
        ProductionLine line = currentVisibleLines.get(pos);
        if (line.getCurrentWorkers() > 0) {
            line.setCurrentWorkers(line.getCurrentWorkers() - 1);
            dataManager.saveCount(shift.getId(), line.getId(), line.getCurrentWorkers());
            adapter.notifyItemChanged(pos);
            updateSummary();
        }
    }

    @Override
    public void onSpecialPlus(int pos, String subId) {
        if (pos < 0 || pos >= currentVisibleLines.size())
            return;
        Shift shift = shifts.get(currentShiftIndex);
        ProductionLine line = currentVisibleLines.get(pos);
        String key = line.getId() + "_" + subId;
        int current = dataManager.loadCount(shift.getId(), key);
        dataManager.saveCount(shift.getId(), key, current + 1);
        adapter.notifyItemChanged(pos);
        updateSummary();
    }

    @Override
    public void onSpecialMinus(int pos, String subId) {
        if (pos < 0 || pos >= currentVisibleLines.size())
            return;
        Shift shift = shifts.get(currentShiftIndex);
        ProductionLine line = currentVisibleLines.get(pos);
        String key = line.getId() + "_" + subId;
        int current = dataManager.loadCount(shift.getId(), key);
        if (current > 0) {
            dataManager.saveCount(shift.getId(), key, current - 1);
            adapter.notifyItemChanged(pos);
            updateSummary();
        }
    }

    private void updateSummary() {
        if (shifts.isEmpty())
            return;
        Shift shift = shifts.get(currentShiftIndex);
        int totalPersonnelPresent = 0;
        int totalStandardWorkersManual = 0;
        int totalStandardWorkersTarget = 0;
        int totalSpecialWorkersManual = 0;
        int totalSpecialWorkersTarget = 0;
        int visibleStandardCount = 0;

        for (ProductionLine line : lines) {
            if (line.isVisible()) {
                if (line.isSpecial()) {
                    totalSpecialWorkersManual += dataManager.loadCount(shift.getId(), line.getId() + "_cerclage");
                    totalSpecialWorkersManual += dataManager.loadCount(shift.getId(), line.getId() + "_induser");
                    totalSpecialWorkersManual += dataManager.loadCount(shift.getId(), line.getId() + "_montage");
                    totalSpecialWorkersTarget += dataManager.loadTarget(shift.getId(), line.getId() + "_cerclage");
                    totalSpecialWorkersTarget += dataManager.loadTarget(shift.getId(), line.getId() + "_induser");
                    totalSpecialWorkersTarget += dataManager.loadTarget(shift.getId(), line.getId() + "_montage");
                } else {
                    visibleStandardCount++;
                    if (dataManager.loadPersonnel(shift.getId(), line.getId(), "versement"))
                        totalPersonnelPresent++;
                    if (dataManager.loadPersonnel(shift.getId(), line.getId(), "paletisation"))
                        totalPersonnelPresent++;

                    totalStandardWorkersManual += line.getCurrentWorkers();
                    totalStandardWorkersTarget += dataManager.loadTarget(shift.getId(), line.getId());
                }
            }
        }

        if (showingReste) {
            int hTarget = (visibleStandardCount * 2);
            int wTarget = totalStandardWorkersTarget;
            int cTarget = totalSpecialWorkersTarget;

            CharSequence hText = formatDiff(hTarget, totalPersonnelPresent);
            CharSequence wText = formatDiff(wTarget, totalStandardWorkersManual);
            CharSequence cText = formatDiff(cTarget, totalSpecialWorkersManual);

            tvTotal.setText(android.text.TextUtils.concat("Reste H: ", hText, " | W: ", wText, " | CIM: ", cText));
        } else {
            String summary = String.format("H: %d/%d | W: %d/%d | CIM: %d/%d",
                    totalPersonnelPresent, (visibleStandardCount * 2),
                    totalStandardWorkersManual, totalStandardWorkersTarget,
                    totalSpecialWorkersManual, totalSpecialWorkersTarget);
            tvTotal.setText(summary);
        }
    }

    private android.text.Spanned formatDiff(int target, int present) {
        int diff = target - present;
        String color;
        String text;
        if (diff < 0) {
            color = "#3498DB"; // Blue for surplus (+)
            text = "+" + Math.abs(diff);
        } else if (diff > 0) {
            color = "#E74C3C"; // Red for deficit (-)
            text = "-" + diff;
        } else {
            color = "#2ECC71"; // Green for balanced
            text = "0";
        }
        String html = "<font color='" + color + "'><b>" + text + "</b></font>";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            return android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_LEGACY);
        } else {
            return android.text.Html.fromHtml(html);
        }
    }
}
