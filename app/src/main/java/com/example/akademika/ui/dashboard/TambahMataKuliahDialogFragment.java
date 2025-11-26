package com.example.akademika.ui.dashboard;

import android.graphics.Point;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.viewmodel.DashboardViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class TambahMataKuliahDialogFragment extends DialogFragment {

    public static final String KEY_MATAKULIAH = "key_matakuliah";
    private boolean isEdit = false;
    private MataKuliah mataKuliahToEdit;

    // Tambahkan variabel untuk input baru
    private TextInputEditText etNamaMatkul, etRuang, etNamaDosen, etWaktu, etJumlahSks, etBobotTugas, etBobotUts, etBobotUas;
    private TextView tvDialogTitle;
    private DashboardViewModel dashboardViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mataKuliahToEdit = (MataKuliah) getArguments().getSerializable(KEY_MATAKULIAH);
            if (mataKuliahToEdit != null) {
                isEdit = true;
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_tambah_matakuliah, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dashboardViewModel = new ViewModelProvider(requireActivity()).get(DashboardViewModel.class);

        // Inisialisasi semua view, termasuk yang baru
        tvDialogTitle = view.findViewById(R.id.tv_dialog_title);
        etNamaMatkul = view.findViewById(R.id.et_nama_matkul);
        etRuang = view.findViewById(R.id.et_ruang);
        etNamaDosen = view.findViewById(R.id.et_nama_dosen);
        etWaktu = view.findViewById(R.id.et_waktu);
        etJumlahSks = view.findViewById(R.id.et_jumlah_sks);
        etBobotTugas = view.findViewById(R.id.et_bobot_tugas);
        etBobotUts = view.findViewById(R.id.et_bobot_uts);
        etBobotUas = view.findViewById(R.id.et_bobot_uas);
        Button btnSimpan = view.findViewById(R.id.btn_simpan);
        Button btnBatal = view.findViewById(R.id.btn_batal);

        if (isEdit) {
            tvDialogTitle.setText("Edit Jadwal Mata Kuliah");
            btnSimpan.setText("Update");
            etNamaMatkul.setText(mataKuliahToEdit.getNamaMataKuliah());
            etRuang.setText(mataKuliahToEdit.getRuang());
            etNamaDosen.setText(mataKuliahToEdit.getNamaDosen());
            etWaktu.setText(mataKuliahToEdit.getWaktu());
            etJumlahSks.setText(String.valueOf(mataKuliahToEdit.getJumlahSKS()));
            etBobotTugas.setText(String.valueOf(mataKuliahToEdit.getBobotTugas()));
            etBobotUts.setText(String.valueOf(mataKuliahToEdit.getBobotUTS()));
            etBobotUas.setText(String.valueOf(mataKuliahToEdit.getBobotUAS()));
        } else {
            tvDialogTitle.setText("Tambah Jadwal Baru");
        }

        btnSimpan.setOnClickListener(v -> simpanMataKuliah());
        btnBatal.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            Point size = new Point();
            Display display = window.getWindowManager().getDefaultDisplay();
            display.getSize(size);
            window.setLayout((int) (size.x * 0.90), ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
    }

    private void simpanMataKuliah() {
        String namaMatkul = etNamaMatkul.getText().toString().trim();
        String ruang = etRuang.getText().toString().trim();
        String namaDosen = etNamaDosen.getText().toString().trim();
        String waktu = etWaktu.getText().toString().trim();
        String jumlahSksStr = etJumlahSks.getText().toString().trim();
        String bobotTugasStr = etBobotTugas.getText().toString().trim();
        String bobotUtsStr = etBobotUts.getText().toString().trim();
        String bobotUasStr = etBobotUas.getText().toString().trim();

        if (TextUtils.isEmpty(namaMatkul) || TextUtils.isEmpty(waktu)) {
            Toast.makeText(getContext(), "Nama Mata Kuliah dan Waktu wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        int sks = jumlahSksStr.isEmpty() ? 0 : Integer.parseInt(jumlahSksStr);
        int bobotTugas = bobotTugasStr.isEmpty() ? 0 : Integer.parseInt(bobotTugasStr);
        int bobotUts = bobotUtsStr.isEmpty() ? 0 : Integer.parseInt(bobotUtsStr);
        int bobotUas = bobotUasStr.isEmpty() ? 0 : Integer.parseInt(bobotUasStr);

        if (isEdit) {
            mataKuliahToEdit.setNamaMataKuliah(namaMatkul);
            mataKuliahToEdit.setRuang(ruang);
            mataKuliahToEdit.setNamaDosen(namaDosen);
            mataKuliahToEdit.setWaktu(waktu);
            mataKuliahToEdit.setJumlahSKS(sks);
            mataKuliahToEdit.setBobotTugas(bobotTugas);
            mataKuliahToEdit.setBobotUTS(bobotUts);
            mataKuliahToEdit.setBobotUAS(bobotUas);
            dashboardViewModel.update(mataKuliahToEdit);
            Toast.makeText(getContext(), "Jadwal berhasil diupdate", Toast.LENGTH_SHORT).show();
        } else {
            MataKuliah mataKuliahBaru = new MataKuliah(namaMatkul, ruang, namaDosen, waktu, sks, bobotTugas, bobotUts, bobotUas);
            dashboardViewModel.insert(mataKuliahBaru);
            Toast.makeText(getContext(), "Jadwal berhasil disimpan", Toast.LENGTH_SHORT).show();
        }
        dismiss();
    }
}