package com.affectation.app;

import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProductionLineAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onPersonnelChanged();

        void onPlus(int position);

        void onMinus(int position);

        void onSpecialPlus(int position, String subId);

        void onSpecialMinus(int position, String subId);
    }

    private static final int TYPE_STANDARD = 0;
    private static final int TYPE_SPECIAL = 1;

    private final List<ProductionLine> lines;
    private final List<Integer> targets;
    private final Listener listener;
    private final String shiftId;
    private final DataManager dataManager;

    public ProductionLineAdapter(List<ProductionLine> lines, List<Integer> targets, Listener listener, String shiftId,
            DataManager dataManager) {
        this.lines = lines;
        this.targets = targets;
        this.listener = listener;
        this.shiftId = shiftId;
        this.dataManager = dataManager;
    }

    @Override
    public int getItemViewType(int position) {
        return lines.get(position).isSpecial() ? TYPE_SPECIAL : TYPE_STANDARD;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SPECIAL) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_special_line, parent, false);
            return new SpecialVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_production_line, parent, false);
            return new StandardVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
        ProductionLine line = lines.get(pos);

        if (holder instanceof SpecialVH) {
            SpecialVH h = (SpecialVH) holder;
            h.tvName.setText(line.getName());

            bindSpecialCounter(h.tvCountCer, h.btnPlusCer, h.btnMinusCer, line, "cerclage", pos);
            bindSpecialCounter(h.tvCountInd, h.btnPlusInd, h.btnMinusInd, line, "induser", pos);
            bindSpecialCounter(h.tvCountMon, h.btnPlusMon, h.btnMinusMon, line, "montage", pos);
            applyScales(h);

        } else if (holder instanceof StandardVH) {
            StandardVH h = (StandardVH) holder;
            int target = targets.get(pos);
            int current = line.getCurrentWorkers();

            h.tvName.setText(line.getName());
            h.tvCount.setText(current + "/" + target);

            int ringRes;
            if (target == 0)
                ringRes = R.drawable.status_ring;
            else if (current >= target)
                ringRes = R.drawable.status_ring;
            else if (current >= target - 1)
                ringRes = R.drawable.status_ring_orange;
            else
                ringRes = R.drawable.status_ring_red;
            h.tvCount.setBackgroundResource(ringRes);

            h.cbVersement.setOnCheckedChangeListener(null);
            h.cbPaletisation.setOnCheckedChangeListener(null);
            h.cbVersement.setChecked(dataManager.loadPersonnel(shiftId, line.getId(), "versement"));
            h.cbPaletisation.setChecked(dataManager.loadPersonnel(shiftId, line.getId(), "paletisation"));

            h.cbVersement.setOnCheckedChangeListener((v, isChecked) -> {
                dataManager.savePersonnel(shiftId, line.getId(), "versement", isChecked);
                listener.onPersonnelChanged();
            });
            h.cbPaletisation.setOnCheckedChangeListener((v, isChecked) -> {
                dataManager.savePersonnel(shiftId, line.getId(), "paletisation", isChecked);
                listener.onPersonnelChanged();
            });

            h.btnPlus.setOnClickListener(v -> listener.onPlus(h.getAdapterPosition()));
            h.btnMinus.setOnClickListener(v -> listener.onMinus(h.getAdapterPosition()));

            applyScales(h);
        }
    }

    private void applyScales(RecyclerView.ViewHolder holder) {
        float cScale = dataManager.getCircleScale();
        float bScale = dataManager.getButtonScale();

        if (holder instanceof StandardVH) {
            StandardVH h = (StandardVH) holder;
            int bSize = dpToPx(40, bScale);
            int cSize = dpToPx(52, cScale);

            h.btnPlus.getLayoutParams().width = bSize;
            h.btnPlus.getLayoutParams().height = bSize;
            h.btnMinus.getLayoutParams().width = bSize;
            h.btnMinus.getLayoutParams().height = bSize;

            h.tvCount.getLayoutParams().width = cSize;
            h.tvCount.getLayoutParams().height = cSize;
        } else if (holder instanceof SpecialVH) {
            SpecialVH h = (SpecialVH) holder;
            int bSize = dpToPx(34, bScale);
            int cSize = dpToPx(44, cScale);

            h.btnPlusCer.getLayoutParams().width = bSize;
            h.btnPlusCer.getLayoutParams().height = bSize;
            h.btnMinusCer.getLayoutParams().width = bSize;
            h.btnMinusCer.getLayoutParams().height = bSize;
            h.tvCountCer.getLayoutParams().width = cSize;
            h.tvCountCer.getLayoutParams().height = cSize;

            h.btnPlusInd.getLayoutParams().width = bSize;
            h.btnPlusInd.getLayoutParams().height = bSize;
            h.btnMinusInd.getLayoutParams().width = bSize;
            h.btnMinusInd.getLayoutParams().height = bSize;
            h.tvCountInd.getLayoutParams().width = cSize;
            h.tvCountInd.getLayoutParams().height = cSize;

            h.btnPlusMon.getLayoutParams().width = bSize;
            h.btnPlusMon.getLayoutParams().height = bSize;
            h.btnMinusMon.getLayoutParams().width = bSize;
            h.btnMinusMon.getLayoutParams().height = bSize;
            h.tvCountMon.getLayoutParams().width = cSize;
            h.tvCountMon.getLayoutParams().height = cSize;
        }
    }

    private int dpToPx(int dp, float scale) {
        float scaledDp = dp * scale;
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, scaledDp,
                dataManager.getContext().getResources().getDisplayMetrics());
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    private void bindSpecialCounter(TextView tv, MaterialButton plus, MaterialButton minus,
            ProductionLine line, String subId, int pos) {
        int current = dataManager.loadCount(shiftId, line.getId() + "_" + subId);
        int target = dataManager.loadTarget(shiftId, line.getId() + "_" + subId);
        tv.setText(current + "/" + target);

        int ringRes;
        if (target == 0)
            ringRes = R.drawable.status_ring;
        else if (current >= target)
            ringRes = R.drawable.status_ring;
        else if (current >= target - 1)
            ringRes = R.drawable.status_ring_orange;
        else
            ringRes = R.drawable.status_ring_red;
        tv.setBackgroundResource(ringRes);

        plus.setOnClickListener(v -> listener.onSpecialPlus(pos, subId));
        minus.setOnClickListener(v -> listener.onSpecialMinus(pos, subId));
    }

    static class StandardVH extends RecyclerView.ViewHolder {
        TextView tvName, tvCount;
        CheckBox cbVersement, cbPaletisation;
        MaterialButton btnPlus, btnMinus;

        StandardVH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvLineName);
            tvCount = v.findViewById(R.id.tvCount);
            cbVersement = v.findViewById(R.id.cbVersement);
            cbPaletisation = v.findViewById(R.id.cbPaletisation);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
        }
    }

    static class SpecialVH extends RecyclerView.ViewHolder {
        TextView tvName, tvCountCer, tvCountInd, tvCountMon;
        MaterialButton btnPlusCer, btnMinusCer, btnPlusInd, btnMinusInd, btnPlusMon, btnMinusMon;

        SpecialVH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvLineName);
            tvCountCer = v.findViewById(R.id.tvCountCer);
            tvCountInd = v.findViewById(R.id.tvCountInd);
            tvCountMon = v.findViewById(R.id.tvCountMon);
            btnPlusCer = v.findViewById(R.id.btnPlusCer);
            btnMinusCer = v.findViewById(R.id.btnMinusCer);
            btnPlusInd = v.findViewById(R.id.btnPlusInd);
            btnMinusInd = v.findViewById(R.id.btnMinusInd);
            btnPlusMon = v.findViewById(R.id.btnPlusMon);
            btnMinusMon = v.findViewById(R.id.btnMinusMon);
        }
    }
}
