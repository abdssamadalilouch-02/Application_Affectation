package com.affectation.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class SettingsActivity extends BaseActivity {

    private DataManager dataManager;
    private List<Shift> shifts;
    private List<ProductionLine> lines;
    private List<Integer> targets = new ArrayList<>();
    private int currentShiftIndex = 0;

    private LinearLayout shiftTabContainer;
    private RecyclerView recyclerSettings;
    private SettingsLineAdapter settingsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dataManager = new DataManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        shiftTabContainer = findViewById(R.id.shiftTabContainer);
        recyclerSettings = findViewById(R.id.recyclerSettings);
        recyclerSettings.setLayoutManager(new LinearLayoutManager(this));

        final MaterialButton btnManageShifts = findViewById(R.id.btnManageShifts);
        final MaterialButton btnManageLines = findViewById(R.id.btnManageLines);
        final MaterialButton btnSave = findViewById(R.id.btnSave);

        btnManageShifts.setOnClickListener(v -> showManageShiftsDialog());
        btnManageLines.setOnClickListener(v -> showManageLinesDialog());
        btnSave.setOnClickListener(v -> saveSettings());

        final Slider sliderFont = findViewById(R.id.sliderFont);
        sliderFont.setValue(dataManager.getFontScale());
        sliderFont.addOnChangeListener((s, value, fromUser) -> {
            if (fromUser)
                dataManager.setFontScale(value);
        });
        sliderFont.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider s) {
            }

            @Override
            public void onStopTrackingTouch(@NonNull Slider s) {
                recreate();
            }
        });

        final Slider sliderCircle = findViewById(R.id.sliderCircle);
        sliderCircle.setValue(dataManager.getCircleScale());
        sliderCircle.addOnChangeListener((s, value, fromUser) -> {
            if (fromUser)
                dataManager.setCircleScale(value);
        });
        sliderCircle.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider s) {
            }

            @Override
            public void onStopTrackingTouch(@NonNull Slider s) {
                recreate();
            }
        });

        final Slider sliderButton = findViewById(R.id.sliderButton);
        sliderButton.setValue(dataManager.getButtonScale());
        sliderButton.addOnChangeListener((s, value, fromUser) -> {
            if (fromUser)
                dataManager.setButtonScale(value);
        });
        sliderButton.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
            @Override
            public void onStartTrackingTouch(@NonNull Slider s) {
            }

            @Override
            public void onStopTrackingTouch(@NonNull Slider s) {
                recreate();
            }
        });

        loadData();
        setupCollapsibleScaling();
    }

    private void setupCollapsibleScaling() {
        final LinearLayout header = findViewById(R.id.headerUiScaling);
        final LinearLayout layout = findViewById(R.id.layoutUiScaling);
        final ImageView icon = findViewById(R.id.ivToggleScaling);

        boolean expanded = dataManager.isScalingExpanded();
        layout.setVisibility(expanded ? View.VISIBLE : View.GONE);
        icon.setRotation(expanded ? 180 : 0);

        header.setOnClickListener(v -> {
            boolean newState = layout.getVisibility() == View.GONE;
            layout.setVisibility(newState ? View.VISIBLE : View.GONE);
            icon.animate().rotation(newState ? 180 : 0).setDuration(200).start();
            dataManager.setScalingExpanded(newState);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadData() {
        shifts = dataManager.loadShifts();
        lines = dataManager.loadLines();
        if (currentShiftIndex >= shifts.size())
            currentShiftIndex = 0;
        buildShiftTabs();
        loadTargets();
    }

    private void buildShiftTabs() {
        shiftTabContainer.removeAllViews();
        for (int i = 0; i < shifts.size(); i++) {
            final int idx = i;
            MaterialButton tab = new MaterialButton(this);
            String label = shifts.get(i).getName() + "\n(" + shifts.get(i).getStartTime() + " - "
                    + shifts.get(i).getEndTime() + ")";
            tab.setText(label);
            tab.setAllCaps(false);
            tab.setTextSize(11f);
            tab.setLineSpacing(0f, 0.9f);
            tab.setCornerRadius(16);
            tab.setMinHeight(160); // approx 60dp
            tab.setPadding(24, 12, 24, 12);

            ColorStateList tint = ColorStateList.valueOf(
                    i == currentShiftIndex ? ContextCompat.getColor(this, R.color.tab_active)
                            : ContextCompat.getColor(this, R.color.tab_inactive));
            tab.setBackgroundTintList(tint);
            int textColor = i == currentShiftIndex ? ContextCompat.getColor(this, R.color.tab_active_text)
                    : ContextCompat.getColor(this, R.color.tab_inactive_text);
            tab.setTextColor(textColor);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 12, 6);
            tab.setLayoutParams(lp);
            tab.setOnClickListener(v -> {
                currentShiftIndex = idx;
                buildShiftTabs();
                loadTargets();
            });
            shiftTabContainer.addView(tab);
        }
    }

    private void loadTargets() {
        Shift shift = shifts.get(currentShiftIndex);
        targets = new ArrayList<>();
        for (ProductionLine line : lines) {
            targets.add(dataManager.loadTarget(shift.getId(), line.getId()));
        }
        settingsAdapter = new SettingsLineAdapter(lines, targets, shift.getId(), dataManager);
        recyclerSettings.setAdapter(settingsAdapter);
    }

    private void saveSettings() {
        Shift shift = shifts.get(currentShiftIndex);
        List<Integer> t = settingsAdapter.getTargets();
        for (int i = 0; i < lines.size(); i++) {
            dataManager.saveTarget(shift.getId(), lines.get(i).getId(), t.get(i));
        }
        dataManager.saveLines(lines); // Save visibility
        Toast.makeText(this, "Paramètres enregistrés", Toast.LENGTH_SHORT).show();
    }

    // ─── Manage Shifts ────────────────────────────────────────────────────────

    private void showManageShiftsDialog() {
        String[] options = { "Ajouter une équipe", "Renommer", "Supprimer" };
        new AlertDialog.Builder(this)
                .setTitle("Gérer les équipes")
                .setItems(options, (dialog, which) -> {
                    if (which == 0)
                        showAddShiftDialog();
                    else if (which == 1)
                        showRenameShiftDialog();
                    else
                        showDeleteShiftDialog();
                }).show();
    }

    private void showAddShiftDialog() {
        showShiftEditDialog(null, "Ajouter une équipe", (id, name, start, end) -> {
            Shift s = new Shift(id, name);
            s.setStartTime(start);
            s.setEndTime(end);
            shifts.add(s);
            dataManager.saveShifts(shifts);
            loadData();
        });
    }

    private void showRenameShiftDialog() {
        String[] names = new String[shifts.size()];
        for (int i = 0; i < shifts.size(); i++)
            names[i] = shifts.get(i).getName();
        new AlertDialog.Builder(this)
                .setTitle("Choisir l'équipe à modifier")
                .setItems(names, (d, idx) -> {
                    Shift s = shifts.get(idx);
                    showShiftEditDialog(s, "Modifier l'équipe", (id, name, start, end) -> {
                        s.setName(name);
                        s.setStartTime(start);
                        s.setEndTime(end);
                        dataManager.saveShifts(shifts);
                        loadData();
                    });
                }).show();
    }

    interface ShiftEditCallback {
        void onSave(String id, String name, String start, String end);
    }

    private void showShiftEditDialog(Shift existing, String title, ShiftEditCallback callback) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText etName = new EditText(this);
        etName.setHint("Nom de l'équipe");
        if (existing != null)
            etName.setText(existing.getName());
        layout.addView(etName);

        final MaterialButton btnStart = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnStart.setText("Début: " + (existing != null ? existing.getStartTime() : "08:00"));
        final String[] startTime = { existing != null ? existing.getStartTime() : "08:00" };
        btnStart.setOnClickListener(v -> showTimePicker(startTime[0], (view, h, m) -> {
            startTime[0] = String.format(Locale.getDefault(), "%02d:%02d", h, m);
            btnStart.setText("Début: " + startTime[0]);
        }));
        layout.addView(btnStart);

        final MaterialButton btnEnd = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnEnd.setText("Fin: " + (existing != null ? existing.getEndTime() : "16:00"));
        final String[] endTime = { existing != null ? existing.getEndTime() : "16:00" };
        btnEnd.setOnClickListener(v -> showTimePicker(endTime[0], (view, h, m) -> {
            endTime[0] = String.format(Locale.getDefault(), "%02d:%02d", h, m);
            btnEnd.setText("Fin: " + endTime[0]);
        }));
        layout.addView(btnEnd);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(layout)
                .setPositiveButton("Enregistrer", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        String id = existing != null ? existing.getId() : "shift_" + UUID.randomUUID();
                        callback.onSave(id, name, startTime[0], endTime[0]);
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showTimePicker(String current, android.app.TimePickerDialog.OnTimeSetListener callback) {
        String[] parts = current.split(":");
        int h = Integer.parseInt(parts[0]);
        int m = Integer.parseInt(parts[1]);
        new android.app.TimePickerDialog(this, callback, h, m, true).show();
    }

    private void showDeleteShiftDialog() {
        if (shifts.size() <= 1) {
            Toast.makeText(this, "Impossible de supprimer la dernière équipe", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[shifts.size()];
        for (int i = 0; i < shifts.size(); i++)
            names[i] = shifts.get(i).getName();
        new AlertDialog.Builder(this)
                .setTitle("Supprimer une équipe")
                .setItems(names, (d, idx) -> {
                    shifts.remove(idx);
                    if (currentShiftIndex >= shifts.size())
                        currentShiftIndex = shifts.size() - 1;
                    dataManager.saveShifts(shifts);
                    loadData();
                }).show();
    }

    // ─── Manage Lines ─────────────────────────────────────────────────────────

    private void showManageLinesDialog() {
        String[] options = { "Ajouter une ligne", "Renommer", "Supprimer" };
        new AlertDialog.Builder(this)
                .setTitle("Gérer les lignes")
                .setItems(options, (dialog, which) -> {
                    if (which == 0)
                        showAddLineDialog();
                    else if (which == 1)
                        showRenameLineDialog();
                    else
                        showDeleteLineDialog();
                }).show();
    }

    private void showAddLineDialog() {
        EditText et = new EditText(this);
        et.setHint("Nom de la ligne");
        new AlertDialog.Builder(this)
                .setTitle("Ajouter une ligne")
                .setView(et)
                .setPositiveButton("Ajouter", (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (!name.isEmpty()) {
                        lines.add(new ProductionLine("line_" + UUID.randomUUID(), name));
                        dataManager.saveLines(lines);
                        loadData();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void showRenameLineDialog() {
        List<ProductionLine> renameableLines = new ArrayList<>();
        for (ProductionLine l : lines) {
            if (!l.isSpecial())
                renameableLines.add(l);
        }
        String[] names = new String[renameableLines.size()];
        for (int i = 0; i < renameableLines.size(); i++)
            names[i] = renameableLines.get(i).getName();
        new AlertDialog.Builder(this)
                .setTitle("Choisir la ligne à renommer")
                .setItems(names, (d, idx) -> {
                    ProductionLine lineToRename = renameableLines.get(idx);
                    EditText et = new EditText(this);
                    et.setText(lineToRename.getName());
                    new AlertDialog.Builder(this)
                            .setTitle("Renommer")
                            .setView(et)
                            .setPositiveButton("OK", (d2, w) -> {
                                String name = et.getText().toString().trim();
                                if (!name.isEmpty()) {
                                    lineToRename.setName(name);
                                    dataManager.saveLines(lines);
                                    loadData();
                                }
                            })
                            .setNegativeButton("Annuler", null).show();
                }).show();
    }

    private void showDeleteLineDialog() {
        if (lines.size() <= 1) {
            Toast.makeText(this, "Impossible de supprimer la dernière ligne", Toast.LENGTH_SHORT).show();
            return;
        }
        List<ProductionLine> deletableLines = new ArrayList<>();
        for (ProductionLine l : lines) {
            if (!l.isSpecial())
                deletableLines.add(l);
        }
        String[] names = new String[deletableLines.size()];
        for (int i = 0; i < deletableLines.size(); i++)
            names[i] = deletableLines.get(i).getName();
        new AlertDialog.Builder(this)
                .setTitle("Supprimer une ligne")
                .setItems(names, (d, idx) -> {
                    lines.remove(deletableLines.get(idx));
                    dataManager.saveLines(lines);
                    loadData();
                }).show();
    }

}
