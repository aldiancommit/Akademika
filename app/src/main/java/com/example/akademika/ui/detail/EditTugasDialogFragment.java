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

public class EditTugasDialogFragment extends DialogFragment {

    public static final String ARG_TUGAS_EDIT = "arg_tugas_edit";
    private Tugas tugasToEdit;

    private TextInputEditText etNamaTugas;
    private MaterialButton btnPilihDeadline;
    private DetailMataKuliahViewModel detailViewModel;

    public static EditTugasDialogFragment newInstance(Tugas tugas) {
        EditTugasDialogFragment fragment = new EditTugasDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TUGAS_EDIT, tugas);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tugasToEdit = (Tugas) getArguments().getSerializable(ARG_TUGAS_EDIT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_edit_tugas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        detailViewModel = new ViewModelProvider(requireActivity()).get(DetailMataKuliahViewModel.class);

        etNamaTugas = view.findViewById(R.id.et_edit_nama_tugas);
        btnPilihDeadline = view.findViewById(R.id.btn_edit_pilih_deadline);
        Button btnSimpan = view.findViewById(R.id.btn_simpan_edit_tugas);
        Button btnBatal = view.findViewById(R.id.btn_batal_edit_tugas);

        // Isi form dengan data yang sudah ada
        if (tugasToEdit != null) {
            etNamaTugas.setText(tugasToEdit.getNamaTugas());
            btnPilihDeadline.setText(tugasToEdit.getDeadline());
        }

        btnPilihDeadline.setOnClickListener(v -> showDatePickerDialog());
        btnSimpan.setOnClickListener(v -> saveEditedTugas());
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
        builder.setTitleText("Pilih Tanggal Deadline Baru");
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

        datePicker.show(getParentFragmentManager(), "DATE_PICKER_EDIT");
    }

    private void saveEditedTugas() {
        String namaTugasBaru = etNamaTugas.getText().toString().trim();
        String deadlineBaru = btnPilihDeadline.getText().toString().trim();

        if (TextUtils.isEmpty(namaTugasBaru) || deadlineBaru.equals("Pilih Tanggal Deadline")) {
            Toast.makeText(getContext(), "Nama Tugas dan Deadline tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update objek tugas yang ada
        tugasToEdit.setNamaTugas(namaTugasBaru);
        tugasToEdit.setDeadline(deadlineBaru);

        // Panggil metode update dari ViewModel
        detailViewModel.updateTugas(tugasToEdit);

        Toast.makeText(getContext(), "Tugas berhasil diupdate", Toast.LENGTH_SHORT).show();
        dismiss();
    }
}