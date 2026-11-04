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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.AppDatabase;
import com.priyanshi.mad_project_priyanshi.data.Decision;

import java.util.List;

public class ListFragment extends Fragment {

    private DecisionAdapter adapter;
    private TextView tvSubtitle, tvEmpty;
    private MaterialButtonToggleGroup toggleGroup;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);

        tvSubtitle = view.findViewById(R.id.tvSubtitle);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        toggleGroup = view.findViewById(R.id.toggleGroup);

        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DecisionAdapter(decision -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, ReviewFragment.newInstance(decision.id))
                    .addToBackStack(null)
                    .commit();
        });
        recycler.setAdapter(adapter);

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                loadData();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        List<Decision> pending = db.decisionDao().getPending();

        int due = 0;
        long now = System.currentTimeMillis();
        for (Decision d : pending) {
            if (d.reviewDate <= now) {
                due++;
            }
        }
        tvSubtitle.setText(due + (due == 1 ? " review due" : " reviews due"));

        boolean showPending = toggleGroup.getCheckedButtonId() == R.id.btnPending;
        List<Decision> list = showPending ? pending : db.decisionDao().getReviewed();
        adapter.setItems(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}