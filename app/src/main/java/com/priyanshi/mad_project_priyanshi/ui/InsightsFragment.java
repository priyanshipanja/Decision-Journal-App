package com.priyanshi.mad_project_priyanshi.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.AppDatabase;
import com.priyanshi.mad_project_priyanshi.data.Decision;
import com.priyanshi.mad_project_priyanshi.data.InsightEngine;

import java.util.List;
import java.util.Locale;

public class InsightsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_insights, container, false);

        List<Decision> reviewed = AppDatabase.getInstance(requireContext())
                .decisionDao().getReviewed();
        InsightEngine.Result result = InsightEngine.analyze(reviewed);

        TextView tvBasedOn = view.findViewById(R.id.tvBasedOn);
        TextView tvHeadline = view.findViewById(R.id.tvHeadline);
        TextView tvHeadlineDetail = view.findViewById(R.id.tvHeadlineDetail);
        TextView tvCalibration = view.findViewById(R.id.tvCalibration);
        TextView tvOptimism = view.findViewById(R.id.tvOptimism);
        TextView tvNoBars = view.findViewById(R.id.tvNoBars);

        tvBasedOn.setText("Based on " + result.reviewedCount + " reviewed "
                + (result.reviewedCount == 1 ? "decision" : "decisions"));
        tvHeadline.setText(result.headline);
        tvHeadlineDetail.setText(result.headlineDetail);
        tvCalibration.setText(result.calibrationText);
        tvOptimism.setText(result.optimismText);

        int[] rowIds = {R.id.row1, R.id.row2, R.id.row3, R.id.row4};
        int[] labelIds = {R.id.tvBarLabel1, R.id.tvBarLabel2, R.id.tvBarLabel3, R.id.tvBarLabel4};
        int[] valueIds = {R.id.tvBarValue1, R.id.tvBarValue2, R.id.tvBarValue3, R.id.tvBarValue4};
        int[] barIds = {R.id.bar1, R.id.bar2, R.id.bar3, R.id.bar4};

        int shown = Math.min(result.categoryStats.size(), 4);
        tvNoBars.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < shown; i++) {
            InsightEngine.CategoryStat s = result.categoryStats.get(i);

            view.findViewById(rowIds[i]).setVisibility(View.VISIBLE);
            ((TextView) view.findViewById(labelIds[i])).setText(s.category);

            String ratioText = String.format(Locale.US, "%.1f×", s.ratio);
            String valueText;
            int colorRes;
            if (s.ratio > 1.15) {
                valueText = ratioText + " longer";
                colorRes = R.color.amber;
            } else if (s.ratio < 0.85) {
                valueText = ratioText + " (faster)";
                colorRes = R.color.teal;
            } else {
                valueText = "On target";
                colorRes = R.color.teal;
            }

            int color = ContextCompat.getColor(requireContext(), colorRes);
            TextView tvValue = view.findViewById(valueIds[i]);
            tvValue.setText(valueText);
            tvValue.setTextColor(color);

            ProgressBar bar = view.findViewById(barIds[i]);
            bar.setProgress(Math.min(100, (int) Math.round(s.ratio * 62.5)));
            bar.setProgressTintList(ColorStateList.valueOf(color));
        }

        return view;
    }
}