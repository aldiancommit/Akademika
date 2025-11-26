package com.example.akademika.ui.detail;

import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.akademika.R;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.viewmodel.DetailMataKuliahViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class UpdateProgresDialogFragment extends DialogFragment {

    public static final String ARG_TUGAS = "arg_tugas";
    private Tugas tugas;
    private DetailMataKuliahViewModel detailViewModel;

    private ChipGroup chipGroupStatus;
    private TextInputLayout layoutInputNilai;
    private TextInputEditText etInputNilai;

    public static UpdateProgresDialogFragment newInstance(Tugas tugas) {
        UpdateProgresDialogFragment fragment = new UpdateProgresDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TUGAS, tugas);
        fragment.setArguments(args);
        return fragment;
    }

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
        return inflater.inflate(R.layout.dialog_update_progres, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        detailViewModel = new ViewModelProvider(requireActivity()).get(DetailMataKuliahViewModel.class);

        TextView tvNamaTugas = view.findViewById(R.id.tv_nama_tugas_progres);
        chipGroupStatus = view.findViewById(R.id.chip_group_status);
        layoutInputNilai = view.findViewById(R.id.layout_input_nilai);
        etInputNilai = view.findViewById(R.id.et_input_nilai);
        Button btnSimpan = view.findViewById(R.id.btn_simpan_progres);
        Button btnBatal = view.findViewById(R.id.btn_batal_progres);

        tvNamaTugas.setText(tugas.getNamaTugas());
        setupInitialState();

        chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_graded) {
                layoutInputNilai.setVisibility(View.VISIBLE);
            } else {
                layoutInputNilai.setVisibility(View.GONE);
            }
        });

        btnSimpan.setOnClickListener(v -> saveProgres());
        btnBatal.setOnClickListener(v -> dismiss());
    }

    // --- KODE UNTUK MENGATUR UKURAN DIALOG ---
    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            Point size = new Point();
            Display display = window.getWindowManager().getDefaultDisplay();
            display.getSize(size);
            // Atur lebar dialog menjadi 90% dari lebar layar
            window.setLayout((int) (size.x * 0.90), ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
    }

    private void setupInitialState() {
        switch (tugas.getStatus()) {
            case "ON_PROGRESS":
                chipGroupStatus.check(R.id.chip_on_progress);
                break;
            case "SUBMITTED":
                chipGroupStatus.check(R.id.chip_submitted);
                break;
            case "GRADED":
                chipGroupStatus.check(R.id.chip_graded);
                etInputNilai.setText(String.valueOf(tugas.getNilai()));
                layoutInputNilai.setVisibility(View.VISIBLE);
                break;
            default: // "TO_DO"
                chipGroupStatus.check(R.id.chip_todo);
                break;
        }
    }

    private void saveProgres() {
        int selectedId = chipGroupStatus.getCheckedChipId();

        if (selectedId == R.id.chip_todo) {
            tugas.setStatus("TO_DO");
        } else if (selectedId == R.id.chip_on_progress) {
            tugas.setStatus("ON_PROGRESS");
        } else if (selectedId == R.id.chip_submitted) {
            tugas.setStatus("SUBMITTED");
        } else if (selectedId == R.id.chip_graded) {
            String nilaiStr = etInputNilai.getText().toString();
            if (nilaiStr.isEmpty()) {
                Toast.makeText(getContext(), "Nilai tidak boleh kosong saat status 'Graded'", Toast.LENGTH_SHORT).show();
                return;
            }
            tugas.setStatus("GRADED");
            tugas.setNilai(Integer.parseInt(nilaiStr));
        } else {
            Toast.makeText(getContext(), "Pilih salah satu status progres", Toast.LENGTH_SHORT).show();
            return;
        }

        detailViewModel.updateTugas(tugas);
        Toast.makeText(getContext(), "Progres berhasil diperbarui", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}