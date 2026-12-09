package com.floodresponse.citizen.ui.myreports;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.floodresponse.citizen.R;
import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.model.IncidentStatus;
import com.floodresponse.citizen.data.model.PriorityLevel;

import java.util.ArrayList;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(FloodReport report);
    }

    private final List<FloodReport> reportList = new ArrayList<>();
    private final OnReportClickListener listener;

    public ReportsAdapter(OnReportClickListener listener) {
        this.listener = listener;
    }

    public void setReports(List<FloodReport> reports) {
        this.reportList.clear();
        if (reports != null) {
            this.reportList.addAll(reports);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report_card, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        FloodReport report = reportList.get(position);
        holder.bind(report, listener);
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvId;
        private final TextView tvStatus;
        private final TextView tvDescription;
        private final TextView tvPriority;
        private final TextView tvWaterLevel;
        private final TextView tvDate;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_item_id);
            tvStatus = itemView.findViewById(R.id.tv_item_status);
            tvDescription = itemView.findViewById(R.id.tv_item_description);
            tvPriority = itemView.findViewById(R.id.tv_item_priority);
            tvWaterLevel = itemView.findViewById(R.id.tv_item_water_level);
            tvDate = itemView.findViewById(R.id.tv_item_date);
        }

        public void bind(FloodReport report, OnReportClickListener listener) {
            tvId.setText("Incident #" + report.getId());
            tvDescription.setText(report.getDescription());
            tvWaterLevel.setText(report.getWaterLevel());
            tvDate.setText(report.getFormattedDate());

            // Status Styling
            IncidentStatus status = report.getStatus();
            if (status == null) status = IncidentStatus.PENDING;

            if (status == IncidentStatus.PENDING) {
                tvStatus.setText("PENDING");
                tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_pending_text));
            } else if (status == IncidentStatus.ASSIGNED) {
                tvStatus.setText("ASSIGNED");
                tvStatus.setBackgroundResource(R.drawable.bg_status_assigned);
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_assigned_text));
            } else if (status == IncidentStatus.IN_PROGRESS) {
                tvStatus.setText("IN PROGRESS");
                tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_in_progress_text));
            } else {
                tvStatus.setText("COMPLETED");
                tvStatus.setBackgroundResource(R.drawable.bg_status_completed);
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.status_completed_text));
            }

            // Priority Styling
            PriorityLevel pLevel = report.getInitialPriorityLevel();
            if (pLevel != null) {
                tvPriority.setVisibility(View.VISIBLE);
                tvPriority.setText(pLevel.name() + " PRIORITY");
                if (pLevel == PriorityLevel.CRITICAL) {
                    tvPriority.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_critical));
                } else if (pLevel == PriorityLevel.HIGH) {
                    tvPriority.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_high));
                } else if (pLevel == PriorityLevel.MEDIUM) {
                    tvPriority.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_medium));
                } else {
                    tvPriority.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_low));
                }
            } else {
                tvPriority.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReportClick(report);
                }
            });
        }
    }
}
