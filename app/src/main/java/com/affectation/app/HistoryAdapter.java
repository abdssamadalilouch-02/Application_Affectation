package com.affectation.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    public interface Listener {
        void onDelete(int position);
    }

    private final List<HistoryEntry> entries;
    private final Listener listener;

    public HistoryAdapter(List<HistoryEntry> entries, Listener listener) {
        this.entries = entries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_entry, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        HistoryEntry entry = entries.get(pos);

        h.tvShiftName.setText(entry.getShiftName());
        String timeInfo = entry.getDate() + "   " + entry.getTime();
        String s = entry.getStartTime();
        String e = entry.getEndTime();
        if (s != null && !s.isEmpty() && !s.equals("00:00")) {
            timeInfo += "   (" + s + " - " + e + ")";
        }
        h.tvDate.setText(timeInfo);
        if (entry.getTotalHTarget() > 0) {
            String totalText = "H: " + entry.getTotalHPresent() + "/" + entry.getTotalHTarget() +
                    "  W: " + entry.getTotalWPresent() + "/" + entry.getTotalWTarget() +
                    "  CIM: " + entry.getTotalCIMPresent() + "/" + entry.getTotalCIMTarget();
            h.tvTotal.setText(totalText);
        } else {
            h.tvTotal.setText("Total: " + entry.getTotalWorkers());
        }

        // Expand/collapse icon rotation
        h.ivExpand.setRotation(entry.isExpanded() ? 180f : 0f);

        h.btnDelete.setOnClickListener(v -> listener.onDelete(pos));

        // Populate detail rows
        h.detailContainer.removeAllViews();
        if (entry.isExpanded()) {
            h.detailContainer.setVisibility(View.VISIBLE);
            Context ctx = h.detailContainer.getContext();
            List<String> names = entry.getLineNames();
            List<Integer> workers = entry.getWorkers();
            List<Integer> targets = entry.getLineTotals();
            List<Boolean> versements = entry.getVersementStatuses();
            List<Boolean> paletisations = entry.getPaletisationStatuses();

            int size = names.size();
            for (int i = 0; i < size; i++) {
                if (i >= workers.size() || i >= targets.size())
                    break;
                TextView row = new TextView(ctx);
                row.setPadding(16, 8, 16, 8);

                String name = names.get(i);
                String info;
                if (ProductionLine.ID_SPECIAL.equals(name) || "Cer_IND_Montage".equals(name)) {
                    int c = i < entry.getCerclageCounts().size() ? entry.getCerclageCounts().get(i) : 0;
                    int ct = i < entry.getCerclageTargets().size() ? entry.getCerclageTargets().get(i) : 0;
                    int ind = i < entry.getInduserCounts().size() ? entry.getInduserCounts().get(i) : 0;
                    int indt = i < entry.getInduserTargets().size() ? entry.getInduserTargets().get(i) : 0;
                    int mon = i < entry.getMontageCounts().size() ? entry.getMontageCounts().get(i) : 0;
                    int mont = i < entry.getMontageTargets().size() ? entry.getMontageTargets().get(i) : 0;

                    info = name + "   :   Cer: " + c + "/" + ct + "  Ind: " + ind + "/" + indt + "  Mon: " + mon + "/"
                            + mont;
                } else {
                    String versStr = (versements != null && i < versements.size() && versements.get(i)) ? "1" : "0";
                    String palStr = (paletisations != null && i < paletisations.size() && paletisations.get(i)) ? "1"
                            : "0";
                    info = name + "   :   " + workers.get(i) + " / " + targets.get(i) +
                            "  homme paletisation : " + palStr + "  Versement : " + versStr;
                }
                row.setText(info);
                row.setTextColor(ContextCompat.getColor(ctx, R.color.white));
                row.setTextSize(13f);
                h.detailContainer.addView(row);
            }
        } else {
            h.detailContainer.setVisibility(View.GONE);
        }

        // Toggle expand on card tap
        h.cardHeader.setOnClickListener(v -> {
            entry.setExpanded(!entry.isExpanded());
            notifyItemChanged(pos);
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        View cardHeader;
        TextView tvShiftName, tvDate, tvTotal;
        ImageView ivExpand;
        View btnDelete;
        LinearLayout detailContainer;

        VH(View v) {
            super(v);
            cardHeader = v.findViewById(R.id.cardHeader);
            tvShiftName = v.findViewById(R.id.tvShiftName);
            tvDate = v.findViewById(R.id.tvDate);
            tvTotal = v.findViewById(R.id.tvTotal);
            ivExpand = v.findViewById(R.id.ivExpand);
            btnDelete = v.findViewById(R.id.btnDelete);
            detailContainer = v.findViewById(R.id.detailContainer);
        }
    }
}
