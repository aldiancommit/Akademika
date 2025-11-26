package com.example.akademika.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.ui.MainActivity;
import com.example.akademika.ui.dashboard.TambahMataKuliahDialogFragment;
import com.example.akademika.viewmodel.DetailMataKuliahViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetailMataKuliahFragment extends Fragment {

    public static final String EXTRA_MATAKULIAH = "extra_matakuliah";

    private DetailMataKuliahViewModel detailViewModel;
    private TugasAdapter tugasAdapter;
    private MataKuliah currentMataKuliah;

    // Komponen UI Header
    private TextView tvNamaMatkul, tvNamaDosen, tvRuang, tvWaktu;
    private Chip chipSks;
    private View progressTugas, progressUts, progressUas;
    private TextView tvBobotTugas, tvBobotUts, tvBobotUas;

    // Komponen UI Lainnya
    private TextView tvNilaiAkhir, labelDaftarTugas;
    private ProgressBar progressBarNilai;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            currentMataKuliah = (MataKuliah) getArguments().getSerializable(EXTRA_MATAKULIAH);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail_matakuliah, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inisialisasi ViewModel
        detailViewModel = new ViewModelProvider(this).get(DetailMataKuliahViewModel.class);

        // Inisialisasi semua View
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar_detail);
        tvNamaMatkul = view.findViewById(R.id.detail_tv_nama_matkul);
        tvNamaDosen = view.findViewById(R.id.detail_tv_dosen);
        tvRuang = view.findViewById(R.id.detail_tv_ruang);
        tvWaktu = view.findViewById(R.id.detail_tv_waktu);
        chipSks = view.findViewById(R.id.detail_chip_sks);
        progressTugas = view.findViewById(R.id.detail_progress_tugas);
        progressUts = view.findViewById(R.id.detail_progress_uts);
        progressUas = view.findViewById(R.id.detail_progress_uas);
        tvBobotTugas = view.findViewById(R.id.detail_tv_bobot_tugas);
        tvBobotUts = view.findViewById(R.id.detail_tv_bobot_uts);
        tvBobotUas = view.findViewById(R.id.detail_tv_bobot_uas);
        tvNilaiAkhir = view.findViewById(R.id.tv_nilai_akhir_sementara);
        progressBarNilai = view.findViewById(R.id.progress_bar_nilai);
        labelDaftarTugas = view.findViewById(R.id.label_daftar_tugas);
        RecyclerView rvTugas = view.findViewById(R.id.rv_tugas);
        LinearLayout layoutEmptyStateTugas = view.findViewById(R.id.layout_empty_state_tugas);
        FloatingActionButton fabAddTugas = view.findViewById(R.id.fab_add_tugas);

        // Setup Adapter dan RecyclerView
        tugasAdapter = new TugasAdapter();
        rvTugas.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTugas.setAdapter(tugasAdapter);
        rvTugas.setNestedScrollingEnabled(false);

        // Proses data jika ada
        if (currentMataKuliah != null) {
            populateHeaderData();

            detailViewModel.getTugasForMataKuliah(currentMataKuliah.getId()).observe(getViewLifecycleOwner(), listTugas -> {
                boolean isEmpty = listTugas == null || listTugas.isEmpty();
                if (!isEmpty) {
                    tugasAdapter.setListTugas(listTugas);
                    rvTugas.setVisibility(View.VISIBLE);
                    layoutEmptyStateTugas.setVisibility(View.GONE);
                    labelDaftarTugas.setText(String.format("Daftar Tugas (%d)", listTugas.size()));
                    calculateAndUpdateProgress(listTugas);
                } else {
                    tugasAdapter.setListTugas(new ArrayList<>());
                    rvTugas.setVisibility(View.GONE);
                    layoutEmptyStateTugas.setVisibility(View.VISIBLE);
                    labelDaftarTugas.setText("Daftar Tugas (0)");
                    calculateAndUpdateProgress(new ArrayList<>());
                }
            });

            fabAddTugas.setOnClickListener(v -> {
                TambahTugasDialogFragment dialog = TambahTugasDialogFragment.newInstance(currentMataKuliah.getId());
                dialog.show(getParentFragmentManager(), "TambahTugasDialog");
            });

            tugasAdapter.setOnItemClickCallback(tugas -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToDetailTugasFragment(tugas);
                }
            });
        }

        // Setup listener untuk Toolbar
        toolbar.inflateMenu(R.menu.detail_menu);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                TambahMataKuliahDialogFragment dialog = new TambahMataKuliahDialogFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(TambahMataKuliahDialogFragment.KEY_MATAKULIAH, currentMataKuliah);
                dialog.setArguments(bundle);
                dialog.show(getParentFragmentManager(), "EditMataKuliahDialog");
                return true;
            }
            return false;
        });
        toolbar.setNavigationOnClickListener(v -> getParentFragmentManager().popBackStack());
    }

    private void populateHeaderData() {
        if (currentMataKuliah == null) return;

        // Isi data jadwal
        tvNamaMatkul.setText(currentMataKuliah.getNamaMataKuliah());
        tvNamaDosen.setText(currentMataKuliah.getNamaDosen());
        tvRuang.setText(currentMataKuliah.getRuang());
        tvWaktu.setText(currentMataKuliah.getWaktu());
        chipSks.setText(String.format("%d SKS", currentMataKuliah.getJumlahSKS()));

        // Atur bobot untuk Progress Bar
        LinearLayout.LayoutParams paramsTugas = (LinearLayout.LayoutParams) progressTugas.getLayoutParams();
        paramsTugas.weight = currentMataKuliah.getBobotTugas();
        progressTugas.setLayoutParams(paramsTugas);

        LinearLayout.LayoutParams paramsUts = (LinearLayout.LayoutParams) progressUts.getLayoutParams();
        paramsUts.weight = currentMataKuliah.getBobotUTS();
        progressUts.setLayoutParams(paramsUts);

        LinearLayout.LayoutParams paramsUas = (LinearLayout.LayoutParams) progressUas.getLayoutParams();
        paramsUas.weight = currentMataKuliah.getBobotUAS();
        progressUas.setLayoutParams(paramsUas);

        // Isi teks keterangan bobot
        tvBobotTugas.setText(String.format("Tugas: %d%%", currentMataKuliah.getBobotTugas()));
        tvBobotUts.setText(String.format("UTS: %d%%", currentMataKuliah.getBobotUTS()));
        tvBobotUas.setText(String.format("UAS: %d%%", currentMataKuliah.getBobotUAS()));
    }

    private void calculateAndUpdateProgress(List<Tugas> tugasList) {
        if (currentMataKuliah == null || (currentMataKuliah.getBobotTugas() + currentMataKuliah.getBobotUTS() + currentMataKuliah.getBobotUAS() == 0)) {
            tvNilaiAkhir.setText("Bobot nilai belum diatur");
            progressBarNilai.setProgress(0);
            return;
        }

        double totalNilaiTugas = 0;
        int jumlahTugasBiasa = 0;
        double nilaiUts = 0;
        double nilaiUas = 0;

        for (Tugas tugas : tugasList) {
            if (tugas.getStatus().equals("GRADED")) {
                String namaTugasLower = tugas.getNamaTugas().toLowerCase();
                if (namaTugasLower.contains("uts")) {
                    nilaiUts = tugas.getNilai();
                } else if (namaTugasLower.contains("uas")) {
                    nilaiUas = tugas.getNilai();
                } else {
                    totalNilaiTugas += tugas.getNilai();
                    jumlahTugasBiasa++;
                }
            }
        }

        double rataRataTugas = (jumlahTugasBiasa > 0) ? (totalNilaiTugas / jumlahTugasBiasa) : 0;

        double nilaiAkhir = (rataRataTugas * currentMataKuliah.getBobotTugas() / 100.0) +
                (nilaiUts * currentMataKuliah.getBobotUTS() / 100.0) +
                (nilaiUas * currentMataKuliah.getBobotUAS() / 100.0);

        tvNilaiAkhir.setText(String.format(Locale.US, "Total Nilai: %.1f", nilaiAkhir));
        progressBarNilai.setProgress((int) Math.round(nilaiAkhir));
    }
}