package com.priyanshi.mad_project_priyanshi.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.Decision;

import java.util.ArrayList;
import java.util.List;

public class DecisionAdapter extends RecyclerView.Adapter<DecisionAdapter.Holder> {

    public interface OnItemClick {
        void onClick(Decision decision);
    }

    private List<Decision> items = new ArrayList<>();
    private final OnItemClick listener;

    public DecisionAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void setItems(List<Decision> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_decision, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Decision d = items.get(position);
        h.tvCategory.setText(d.category);
        h.tvTitle.setText(d.title);

        if (d.reviewedAt != null) {
            h.tvBadge.setText("Reviewed");
            h.tvBadge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.teal));
            h.tvDetail.setText("Expected " + d.expectedScore + "/5  →  Actual " + d.actualScore + "/5");
        } else {
            long msLeft = d.reviewDate - System.currentTimeMillis();
            long daysLeft = (long) Math.ceil(msLeft / 86400000.0);
            if (daysLeft <= 0) {
                h.tvBadge.setText("Due today");
                h.tvBadge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.amber));
            } else {
                h.tvBadge.setText("In " + daysLeft + (daysLeft == 1 ? " day" : " days"));
                h.tvBadge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.muted));
            }
            h.tvDetail.setText("Expected " + d.expectedScore + "/5 · confidence " + d.confidence + "%");
        }

        h.itemView.setOnClickListener(v -> listener.onClick(d));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvBadge, tvTitle, tvDetail;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDetail = itemView.findViewById(R.id.tvDetail);
        }
    }
}