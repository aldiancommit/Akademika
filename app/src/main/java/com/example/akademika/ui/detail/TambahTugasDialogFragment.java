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
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.akademika.R;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.viewmodel.DetailMataKuliahViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class TambahTugasDialogFragment extends DialogFragment {

    public static final String ARG_ID_MATAKULIAH = "arg_id_matakuliah";
    private String idMataKuliah; // ID Matkul berupa String
    private TextInputEditText etNamaTugas;
    private MaterialButton btnPilihDeadline;
    private DetailMataKuliahViewModel detailViewModel;

    public static TambahTugasDialogFragment newInstance(String idMataKuliah) {
        TambahTugasDialogFragment fragment = new TambahTugasDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ID_MATAKULIAH, idMataKuliah); // Gunakan putString
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            idMataKuliah = getArguments().getString(ARG_ID_MATAKULIAH); // Gunakan getString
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

        etNamaTugas = view.findViewById(R.id.et_nama_tugas);
        btnPilihDeadline = view.findViewById(R.id.btn_pilih_deadline);
        Button btnSimpan = view.findViewById(R.id.btn_simpan_tugas);
        Button btnBatal = view.findViewById(R.id.btn_batal_tugas);

        btnPilihDeadline.setOnClickListener(v -> showDatePickerDialog());
        btnSimpan.setOnClickListener(v -> simpanTugas());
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

        if (TextUtils.isEmpty(namaTugas) || deadline.equals("Pilih Tanggal Deadline")) {
            Toast.makeText(getContext(), "Nama Tugas dan Deadline wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        Tugas tugasBaru = new Tugas(idMataKuliah, namaTugas, deadline, 0, "TO_DO", "");
        detailViewModel.insertTugas(tugasBaru);
        Toast.makeText(getContext(), "Tugas berhasil disimpan", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}