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

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.AppDatabase;
import com.priyanshi.mad_project_priyanshi.data.Decision;

public class AddFragment extends Fragment {

    private TextInputEditText etTitle, etEstDays, etReviewDays, etPreMortem;
    private ChipGroup chipGroup;
    private MaterialButtonToggleGroup scoreGroup;
    private Slider slider;
    private TextView tvConfidence;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add, container, false);

        etTitle = view.findViewById(R.id.etTitle);
        etEstDays = view.findViewById(R.id.etEstDays);
        etReviewDays = view.findViewById(R.id.etReviewDays);
        etPreMortem = view.findViewById(R.id.etPreMortem);
        chipGroup = view.findViewById(R.id.chipGroup);
        scoreGroup = view.findViewById(R.id.scoreGroup);
        slider = view.findViewById(R.id.sliderConfidence);
        tvConfidence = view.findViewById(R.id.tvConfidence);

        slider.addOnChangeListener((s, value, fromUser) ->
                tvConfidence.setText("Confidence: " + (int) value + "%"));

        view.findViewById(R.id.btnSave).setOnClickListener(v -> saveDecision());

        return view;
    }

    private void saveDecision() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Please enter a title");
            return;
        }

        Decision d = new Decision();
        d.title = title;
        d.category = getSelectedCategory();
        d.expectedScore = getSelectedScore();
        d.confidence = (int) slider.getValue();
        d.estimatedDays = parseNumber(etEstDays, 7);
        d.preMortem = etPreMortem.getText().toString().trim();
        d.createdAt = System.currentTimeMillis();

        int reviewDays = parseNumber(etReviewDays, 7);
        d.reviewDate = d.createdAt + reviewDays * 86400000L;

        AppDatabase.getInstance(requireContext()).decisionDao().insert(d);

        Toast.makeText(requireContext(), "Decision saved", Toast.LENGTH_SHORT).show();

        BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(R.id.nav_journal);
    }

    private String getSelectedCategory() {
        int id = chipGroup.getCheckedChipId();
        if (id == View.NO_ID) {
            return "Technical";
        }
        Chip chip = chipGroup.findViewById(id);
        return chip.getText().toString();
    }

    private int getSelectedScore() {
        int id = scoreGroup.getCheckedButtonId();
        if (id == R.id.score1) return 1;
        if (id == R.id.score2) return 2;
        if (id == R.id.score4) return 4;
        if (id == R.id.score5) return 5;
        return 3;
    }

    private int parseNumber(TextInputEditText field, int fallback) {
        try {
            return Integer.parseInt(field.getText().toString().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}