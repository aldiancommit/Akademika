package com.example.akademika.ui.detail;

import android.graphics.Point;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.data.repository.AkademikaRepository;
import com.example.akademika.viewmodel.DetailMataKuliahViewModel;
import com.example.akademika.viewmodel.MataKuliahListViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TambahTugasDialogFragment extends DialogFragment {

    public static final String ARG_ID_MATAKULIAH = "arg_id_matakuliah";

    private String selectedIdMataKuliah;
    private List<MataKuliah> listMataKuliah = new ArrayList<>();

    private TextInputEditText etNamaTugas;
    private MaterialButton btnPilihDeadline;
    private Spinner spinnerMataKuliah;

    private DetailMataKuliahViewModel detailViewModel;
    private MataKuliahListViewModel matkulListViewModel;

    public static TambahTugasDialogFragment newInstance(@Nullable String idMataKuliah) {
        TambahTugasDialogFragment fragment = new TambahTugasDialogFragment();
        if (idMataKuliah != null) {
            Bundle args = new Bundle();
            args.putString(ARG_ID_MATAKULIAH, idMataKuliah);
            fragment.setArguments(args);
        }
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            selectedIdMataKuliah = getArguments().getString(ARG_ID_MATAKULIAH);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_tambah_tugas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        detailViewModel = new ViewModelProvider(requireActivity()).get(DetailMataKuliahViewModel.class);
        // Menggunakan ViewModel baru untuk mengambil list Matkul
        matkulListViewModel = new ViewModelProvider(this).get(MataKuliahListViewModel.class);

        etNamaTugas = view.findViewById(R.id.et_nama_tugas);
        btnPilihDeadline = view.findViewById(R.id.btn_pilih_deadline);
        spinnerMataKuliah = view.findViewById(R.id.spinner_matakuliah);
        Button btnSimpan = view.findViewById(R.id.btn_simpan_tugas);
        Button btnBatal = view.findViewById(R.id.btn_batal_tugas);

        btnPilihDeadline.setOnClickListener(v -> showDatePickerDialog());
        btnSimpan.setOnClickListener(v -> simpanTugas());
        btnBatal.setOnClickListener(v -> dismiss());

        // Logika Tampilan Spinner / Input Nama Matkul
        if (selectedIdMataKuliah == null) {
            // Mode Dashboard: Tampilkan Spinner
            spinnerMataKuliah.setVisibility(View.VISIBLE);
            observeMatakuliah();
        } else {
            // Mode Detail Matkul: Sembunyikan Spinner, ID sudah ada
            spinnerMataKuliah.setVisibility(View.GONE);
        }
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

    private void observeMatakuliah() {
        matkulListViewModel.getAllMataKuliah().observe(getViewLifecycleOwner(), mataKuliahs -> {
            if (mataKuliahs != null && !mataKuliahs.isEmpty()) {
                listMataKuliah = mataKuliahs;

                // Siapkan nama Matkul untuk Spinner
                List<String> names = new ArrayList<>();
                for (MataKuliah mk : mataKuliahs) {
                    names.add(mk.getNamaMataKuliah());
                }

                // Gunakan layout kustom untuk Spinner
                ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                        R.layout.spinner_selected_item, names);

                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                spinnerMataKuliah.setAdapter(adapter);

            } else {
                Toast.makeText(getContext(), "Belum ada mata kuliah terdaftar! Tambahkan dulu.", Toast.LENGTH_LONG).show();
                dismiss();
            }
        });
    }

    private void showDatePickerDialog() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Pilih Tanggal Deadline");
        builder.setSelection(MaterialDatePicker.todayInUtcMilliseconds());

        final MaterialDatePicker<Long> datePicker = builder.build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            TimeZone timeZoneUTC = TimeZone.getDefault();
            int offsetFromUTC = timeZoneUTC.getOffset(new Date().getTime()) * -1;
            Date date = new Date(selection + offsetFromUTC);
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            String formattedDate = sdf.format(date);
            btnPilihDeadline.setText(formattedDate);
        });

        datePicker.show(getParentFragmentManager(), "DATE_PICKER");
    }

    private void simpanTugas() {
        String namaTugas = etNamaTugas.getText().toString().trim();
        String deadline = btnPilihDeadline.getText().toString().trim();

        String finalMatkulId;

        if (selectedIdMataKuliah != null) {
            // Mode Detail: Gunakan ID yang sudah ada
            finalMatkulId = selectedIdMataKuliah;
        } else {
            // Mode Dashboard: Ambil ID dari Spinner
            if (spinnerMataKuliah.getSelectedItem() == null || listMataKuliah.isEmpty()) {
                Toast.makeText(getContext(), "Pilih mata kuliah terlebih dahulu", Toast.LENGTH_SHORT).show();
                return;
            }
            // Mengambil ID dari objek MataKuliah yang dipilih di Spinner
            int selectedIndex = spinnerMataKuliah.getSelectedItemPosition();
            finalMatkulId = listMataKuliah.get(selectedIndex).getId();
        }

        if (TextUtils.isEmpty(namaTugas) || deadline.equals("Pilih Tanggal Deadline")) {
            Toast.makeText(getContext(), "Nama Tugas dan Deadline wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        Tugas tugasBaru = new Tugas(finalMatkulId, namaTugas, deadline, 0, "TO_DO", "");

        // Panggil insertTugas dengan callback untuk menutup dialog setelah sukses POST
        detailViewModel.insertTugas(tugasBaru, new AkademikaRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(getContext(), "Tugas berhasil disimpan", Toast.LENGTH_SHORT).show();
                dismiss();
                // DashboardFragment akan me-refresh datanya di onResume
            }

            @Override
            public void onError(String message) {
                Toast.makeText(getContext(), "Gagal menyimpan tugas: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }
}