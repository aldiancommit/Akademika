package com.example.akademika.ui.dashboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.akademika.R;
import com.example.akademika.data.repository.AkademikaRepository;
import com.example.akademika.ui.MainActivity;
import com.example.akademika.ui.auth.SessionManager;
import com.example.akademika.ui.detail.TambahTugasDialogFragment;
import com.example.akademika.ui.detail.TugasAdapter;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton; // ⬅️ IMPORT
import java.util.ArrayList;

public class DashboardFragment extends Fragment {

    private TextView tvGreetingLine1, tvGreetingLine2;
    private SessionManager sessionManager;
    private AkademikaRepository repository;
    private TugasAdapter tugasAdapter;
    private RecyclerView rvDashboardTugas;
    private LinearLayout layoutEmptyTugas;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        repository = new AkademikaRepository(requireActivity().getApplication());

        // Init View
        tvGreetingLine1 = view.findViewById(R.id.tv_greeting_line1);
        tvGreetingLine2 = view.findViewById(R.id.tv_greeting_line2);
        ImageView imgProfile = view.findViewById(R.id.img_profile);
        MaterialCardView cardJadwalMatkul = view.findViewById(R.id.card_tambah_matkul);
        FloatingActionButton fabAddTask = view.findViewById(R.id.fab_add_task); // ⬅️ INIT FAB

        // Init RecyclerView Tugas
        rvDashboardTugas = view.findViewById(R.id.rv_dashboard_tugas);
        layoutEmptyTugas = view.findViewById(R.id.layout_empty_dashboard_tugas);

        // 1. Sapaan
        String username = sessionManager.getUsername();
        if (username != null) {
            tvGreetingLine1.setText("Selamat Datang,");
            tvGreetingLine2.setText(username + "!");
        }

        // 2. Logout
        imgProfile.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin keluar?")
                    .setPositiveButton("Logout", (dialog, which) -> sessionManager.logoutUser())
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // 3. Navigasi Jadwal Matkul
        cardJadwalMatkul.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDaftarMataKuliah();
            }
        });

        // 4. FAB - Tambah Tugas dari Dashboard
        fabAddTask.setOnClickListener(v -> {
            // Panggil dialog tanpa ID Matkul, dialog akan menampilkan Spinner
            TambahTugasDialogFragment dialog = TambahTugasDialogFragment.newInstance(null);
            dialog.show(getParentFragmentManager(), "TambahTugasDashboardDialog");
        });

        setupRecyclerView();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDataTugas();
    }

    private void setupRecyclerView() {
        tugasAdapter = new TugasAdapter();
        rvDashboardTugas.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDashboardTugas.setAdapter(tugasAdapter);
        rvDashboardTugas.setNestedScrollingEnabled(false);

        tugasAdapter.setOnItemClickCallback(tugas -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDetailTugasFragment(tugas);
            }
        });
    }

    private void loadDataTugas() {
        repository.getAllTugas().observe(getViewLifecycleOwner(), listTugas -> {
            if (listTugas != null && !listTugas.isEmpty()) {
                tugasAdapter.setListTugas(listTugas);
                rvDashboardTugas.setVisibility(View.VISIBLE);
                layoutEmptyTugas.setVisibility(View.GONE);
            } else {
                tugasAdapter.setListTugas(new ArrayList<>());
                rvDashboardTugas.setVisibility(View.GONE);
                layoutEmptyTugas.setVisibility(View.VISIBLE);
            }
        });
    }
}