package com.priyanshi.mad_project_priyanshi.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.AppDatabase;
import com.priyanshi.mad_project_priyanshi.data.Decision;

public class ReviewFragment extends Fragment {

    private static final String ARG_ID = "decision_id";

    private Decision decision;
    private MaterialButtonToggleGroup actualGroup;
    private TextInputEditText etActualDays, etLesson;

    public static ReviewFragment newInstance(long decisionId) {
        ReviewFragment fragment = new ReviewFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, decisionId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_review, container, false);

        long id = requireArguments().getLong(ARG_ID);
        decision = AppDatabase.getInstance(requireContext()).decisionDao().getById(id);

        TextView tvCategory = view.findViewById(R.id.tvReviewCategory);
        TextView tvTitle = view.findViewById(R.id.tvReviewTitle);
        TextView tvPrediction = view.findViewById(R.id.tvPrediction);
        TextView tvPreMortem = view.findViewById(R.id.tvPreMortem);
        actualGroup = view.findViewById(R.id.actualScoreGroup);
        etActualDays = view.findViewById(R.id.etActualDays);
        etLesson = view.findViewById(R.id.etLesson);
        MaterialButton btnSave = view.findViewById(R.id.btnSaveReview);

        tvCategory.setText("REVIEW · " + decision.category.toUpperCase());
        tvTitle.setText(decision.title);
        tvPrediction.setText("Expected " + decision.expectedScore + "/5 · Confidence "
                + decision.confidence + "% · Estimate " + decision.estimatedDays + " days");

        if (decision.preMortem == null || decision.preMortem.isEmpty()) {
            tvPreMortem.setVisibility(View.GONE);
        } else {
            tvPreMortem.setText("Pre-mortem: " + decision.preMortem);
        }

        if (decision.reviewedAt != null) {
            showExistingReview(btnSave);
        } else {
            btnSave.setOnClickListener(v -> saveReview());
        }

        return view;
    }

    private void showExistingReview(MaterialButton btnSave) {
        int[] ids = {R.id.actual1, R.id.actual2, R.id.actual3, R.id.actual4, R.id.actual5};
        actualGroup.check(ids[decision.actualScore - 1]);
        etActualDays.setText(String.valueOf(decision.actualDays));
        etLesson.setText(decision.lesson);

        for (int i = 0; i < actualGroup.getChildCount(); i++) {
            actualGroup.getChildAt(i).setEnabled(false);
        }
        etActualDays.setEnabled(false);
        etLesson.setEnabled(false);
        btnSave.setText("Already reviewed");
        btnSave.setEnabled(false);
    }

    private void saveReview() {
        String daysText = etActualDays.getText().toString().trim();
        if (daysText.isEmpty()) {
            etActualDays.setError("Please enter the days taken");
            return;
        }

        decision.actualScore = getSelectedScore();
        decision.actualDays = Integer.parseInt(daysText);
        decision.lesson = etLesson.getText().toString().trim();
        decision.reviewedAt = System.currentTimeMillis();

        AppDatabase.getInstance(requireContext()).decisionDao().update(decision);

        Toast.makeText(requireContext(), "Review saved", Toast.LENGTH_SHORT).show();
        requireActivity().getSupportFragmentManager().popBackStack();
    }

    private int getSelectedScore() {
        int id = actualGroup.getCheckedButtonId();
        if (id == R.id.actual1) return 1;
        if (id == R.id.actual2) return 2;
        if (id == R.id.actual4) return 4;
        if (id == R.id.actual5) return 5;
        return 3;
    }
}