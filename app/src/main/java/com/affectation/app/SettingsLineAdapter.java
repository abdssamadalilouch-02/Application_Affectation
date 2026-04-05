package com.affectation.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import java.util.List;

public class SettingsLineAdapter extends RecyclerView.Adapter<SettingsLineAdapter.VH> {

    private final List<ProductionLine> lines;
    private final List<Integer> targets;
    private final String shiftId;
    private final DataManager dataManager;

    private static final int TYPE_STANDARD = 0;
    private static final int TYPE_SPECIAL = 1;

    public SettingsLineAdapter(List<ProductionLine> lines, List<Integer> targets, String shiftId,
            DataManager dataManager) {
        this.lines = lines;
        this.targets = targets;
        this.shiftId = shiftId;
        this.dataManager = dataManager;
    }

    @Override
    public int getItemViewType(int position) {
        return lines.get(position).isSpecial() ? TYPE_SPECIAL : TYPE_STANDARD;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (viewType == TYPE_SPECIAL) ? R.layout.item_special_setting_line : R.layout.item_setting_line;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new VH(v, this);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductionLine line = lines.get(pos);
        h.tvName.setText(line.getName());

        if (line.isSpecial()) {
            h.cbVisible.setChecked(true);
            h.cbVisible.setEnabled(false);

            bindSpecialTarget(h.etTargetCer, line, "cerclage", h);
            bindSpecialTarget(h.etTargetInd, line, "induser", h);
            bindSpecialTarget(h.etTargetMon, line, "montage", h);

        } else {
            h.cbVisible.setChecked(line.isVisible());
            h.cbVisible.setEnabled(true);
            h.cbVisible.setOnCheckedChangeListener((v, isChecked) -> {
                line.setVisible(isChecked);
            });
            bindStandardTarget(h, pos);
        }
    }

    private void bindStandardTarget(VH h, int pos) {
        h.etTarget.setText(targets.get(pos) > 0 ? String.valueOf(targets.get(pos)) : "");
        if (h.targetWatcher != null)
            h.etTarget.removeTextChangedListener(h.targetWatcher);
        h.targetWatcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            public void afterTextChanged(Editable s) {
                int p = h.getAdapterPosition();
                if (p != RecyclerView.NO_POSITION) {
                    try {
                        String txt = s.toString().trim();
                        targets.set(p, txt.isEmpty() ? 0 : Integer.parseInt(txt));
                    } catch (Exception e) {
                    }
                }
            }
        };
        h.etTarget.addTextChangedListener(h.targetWatcher);
    }

    private void bindSpecialTarget(EditText et, ProductionLine line, String subId, VH h) {
        int target = dataManager.loadTarget(h.adapter.shiftId, line.getId() + "_" + subId);
        et.setText(target > 0 ? String.valueOf(target) : "");
        et.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            public void afterTextChanged(Editable s) {
                try {
                    String txt = s.toString().trim();
                    int val = txt.isEmpty() ? 0 : Integer.parseInt(txt);
                    dataManager.saveTarget(h.adapter.shiftId, line.getId() + "_" + subId, val);
                } catch (Exception e) {
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    public List<Integer> getTargets() {
        return targets;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        EditText etTarget, etTargetCer, etTargetInd, etTargetMon;
        CheckBox cbVisible;
        TextWatcher targetWatcher;
        SettingsLineAdapter adapter;

        VH(View v, SettingsLineAdapter adapter) {
            super(v);
            this.adapter = adapter;
            tvName = v.findViewById(R.id.tvLineName);
            etTarget = v.findViewById(R.id.etTarget);
            etTargetCer = v.findViewById(R.id.etTargetCer);
            etTargetInd = v.findViewById(R.id.etTargetInd);
            etTargetMon = v.findViewById(R.id.etTargetMon);
            cbVisible = v.findViewById(R.id.cbVisible);
        }
    }
}
