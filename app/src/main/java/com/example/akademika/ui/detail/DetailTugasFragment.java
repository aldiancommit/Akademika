package com.example.akademika.ui.detail;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.akademika.R;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.viewmodel.DetailMataKuliahViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DetailTugasFragment extends Fragment {

    public static final String ARG_TUGAS = "arg_tugas";
    private Tugas tugas;
    private DetailMataKuliahViewModel detailViewModel;

    private TextView tvNamaTugas, tvDeadline, tvSisaWaktu;
    private ChipGroup chipGroupStatus;
    private TextInputLayout layoutInputNilai;
    private TextInputEditText etInputNilai, etCatatan;
    private Button btnSimpan;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tugas = (Tugas) getArguments().getSerializable(ARG_TUGAS);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail_tugas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        detailViewModel = new ViewModelProvider(requireActivity()).get(DetailMataKuliahViewModel.class);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar_tugas);
        tvNamaTugas = view.findViewById(R.id.detail_tugas_nama);
        tvDeadline = view.findViewById(R.id.detail_tugas_deadline);
        tvSisaWaktu = view.findViewById(R.id.detail_tugas_sisa_waktu);
        chipGroupStatus = view.findViewById(R.id.chip_group_status_detail);
        layoutInputNilai = view.findViewById(R.id.layout_input_nilai_detail);
        etInputNilai = view.findViewById(R.id.et_input_nilai_detail);
        etCatatan = view.findViewById(R.id.et_catatan);
        btnSimpan = view.findViewById(R.id.btn_simpan_detail_tugas);

        populateInitialData();

        // --- MENGHUBUNGKAN TOMBOL EDIT BARU ---
        toolbar.inflateMenu(R.menu.detail_menu); // Menggunakan menu yang sama
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                // Buka dialog edit yang baru
                EditTugasDialogFragment dialog = EditTugasDialogFragment.newInstance(tugas);
                dialog.show(getParentFragmentManager(), "EditTugasDialog");
                return true;
            }
            return false;
        });

        toolbar.setNavigationOnClickListener(v -> getParentFragmentManager().popBackStack());
        chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> handleChipSelection(checkedId));
        btnSimpan.setOnClickListener(v -> saveChanges());
    }

    private void populateInitialData() {
        if (tugas == null) return;

        tvNamaTugas.setText(tugas.getNamaTugas());
        tvDeadline.setText(tugas.getDeadline());
        etCatatan.setText(tugas.getCatatan());

        updateDeadlineVisuals(tugas.getDeadline());

        switch (tugas.getStatus()) {
            case "ON_PROGRESS":
                chipGroupStatus.check(R.id.chip_on_progress_detail);
                break;
            case "SUBMITTED":
                chipGroupStatus.check(R.id.chip_submitted_detail);
                break;
            case "GRADED":
                chipGroupStatus.check(R.id.chip_graded_detail);
                etInputNilai.setText(String.valueOf(tugas.getNilai()));
                layoutInputNilai.setVisibility(View.VISIBLE);
                break;
            default: // "TO_DO"
                chipGroupStatus.check(R.id.chip_todo_detail);
                break;
        }
    }

    private void handleChipSelection(int checkedId) {
        if (checkedId == R.id.chip_graded_detail) {
            layoutInputNilai.setVisibility(View.VISIBLE);
        } else {
            layoutInputNilai.setVisibility(View.GONE);
        }
    }

    private void saveChanges() {
        if (tugas == null) return;

        int selectedId = chipGroupStatus.getCheckedChipId();
        String catatan = etCatatan.getText().toString();

        // Tentukan status baru
        if (selectedId == R.id.chip_todo_detail) {
            tugas.setStatus("TO_DO");
        } else if (selectedId == R.id.chip_on_progress_detail) {
            tugas.setStatus("ON_PROGRESS");
        } else if (selectedId == R.id.chip_submitted_detail) {
            tugas.setStatus("SUBMITTED");
        } else if (selectedId == R.id.chip_graded_detail) {
            String nilaiStr = etInputNilai.getText().toString();
            if (nilaiStr.isEmpty()) {
                Toast.makeText(getContext(), "Nilai tidak boleh kosong untuk status 'Graded'", Toast.LENGTH_SHORT).show();
                return;
            }
            tugas.setStatus("GRADED");
            tugas.setNilai(Integer.parseInt(nilaiStr));
        } else {
            Toast.makeText(getContext(), "Pilih salah satu status progres", Toast.LENGTH_SHORT).show();
            return;
        }

        tugas.setCatatan(catatan);
        detailViewModel.updateTugas(tugas);

        Toast.makeText(getContext(), "Perubahan berhasil disimpan", Toast.LENGTH_SHORT).show();
        getParentFragmentManager().popBackStack();
    }

    private void updateDeadlineVisuals(String deadlineStr) {
        if (deadlineStr == null || deadlineStr.isEmpty()) {
            tvSisaWaktu.setVisibility(View.GONE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        try {
            Date deadlineDate = sdf.parse(deadlineStr);
            Date today = new Date();
            long todayMillis = sdf.parse(sdf.format(today)).getTime();
            long diffMillis = deadlineDate.getTime() - todayMillis;
            long diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis);

            tvSisaWaktu.setVisibility(View.VISIBLE);

            if (diffDays < 0) {
                tvSisaWaktu.setText("Lewat " + Math.abs(diffDays) + " hari");
                tvSisaWaktu.setTextColor(Color.RED);
            } else if (diffDays == 0) {
                tvSisaWaktu.setText("Deadline hari ini!");
                tvSisaWaktu.setTextColor(Color.parseColor("#FF8C00"));
            } else if (diffDays <= 3) {
                tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                tvSisaWaktu.setTextColor(Color.parseColor("#FF8C00"));
            } else {
                tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                tvSisaWaktu.setTextColor(ContextCompat.getColor(getContext(), R.color.bright_text_secondary));
            }
        } catch (ParseException e) {
            e.printStackTrace();
            tvSisaWaktu.setVisibility(View.GONE);
        }
    }
}