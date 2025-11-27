package com.example.akademika.ui.matakuliah;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.ui.MainActivity;
import com.example.akademika.ui.dashboard.TambahMataKuliahDialogFragment;
import com.example.akademika.viewmodel.DashboardViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

// 🟢 PERBAIKAN IMPORT ADAPTER: Sesuaikan package yang benar
import com.example.akademika.ui.matakuliah.MataKuliahAdapter;

public class DaftarMataKuliahFragment extends Fragment {

    private DashboardViewModel dashboardViewModel;
    private MataKuliahAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_daftar_matakuliah, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar_matakuliah);
        RecyclerView rvMataKuliah = view.findViewById(R.id.rv_matakuliah_list);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_matkul);
        LinearLayout layoutEmptyState = view.findViewById(R.id.layout_empty_state_matkul);

        adapter = new MataKuliahAdapter();
        rvMataKuliah.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMataKuliah.setAdapter(adapter);

        // ViewModel seharusnya sudah di-define di level Activity untuk efisiensi
        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        // Menangani klik biasa untuk navigasi ke detail
        adapter.setOnItemClickCallback(data -> {
            if (getActivity() instanceof MainActivity) {
                // Catatan: Pastikan MainActivity memiliki method navigateToDetailFragment(MataKuliah)
                ((MainActivity) getActivity()).navigateToDetailFragment(data);
            }
        });

        // Menangani klik lama untuk menampilkan opsi Edit & Hapus
        adapter.setOnItemLongClickCallback(this::showEditDeleteDialog);

        // Observasi LiveData Mata Kuliah dari API
        dashboardViewModel.getAllMataKuliah().observe(getViewLifecycleOwner(), mataKuliahs -> {
            if (mataKuliahs != null && !mataKuliahs.isEmpty()) {
                adapter.setListMataKuliah(mataKuliahs);
                rvMataKuliah.setVisibility(View.VISIBLE);
                layoutEmptyState.setVisibility(View.GONE);
            } else {
                adapter.setListMataKuliah(new ArrayList<>());
                rvMataKuliah.setVisibility(View.GONE);
                layoutEmptyState.setVisibility(View.VISIBLE);
            }
        });

        fabAdd.setOnClickListener(v -> {
            // Membuka dialog untuk Tambah Mata Kuliah
            new TambahMataKuliahDialogFragment().show(getParentFragmentManager(), "TambahDialog");
        });

        toolbar.setNavigationOnClickListener(v -> getParentFragmentManager().popBackStack());
    }

    // Metode untuk menampilkan dialog opsi Edit & Hapus
    private void showEditDeleteDialog(MataKuliah mataKuliah) {
        final CharSequence[] options = {"Edit", "Hapus", "Batal"};
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Pilih Aksi untuk:\n" + mataKuliah.getNamaMataKuliah());
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Edit")) {
                // Opsi Edit
                TambahMataKuliahDialogFragment editDialog = new TambahMataKuliahDialogFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable(TambahMataKuliahDialogFragment.KEY_MATAKULIAH, mataKuliah);
                editDialog.setArguments(bundle);
                editDialog.show(getParentFragmentManager(), "EditDialog");
            } else if (options[item].equals("Hapus")) {
                // Opsi Hapus
                new AlertDialog.Builder(requireContext())
                        .setTitle("Konfirmasi Hapus")
                        .setMessage("Apakah Anda yakin ingin menghapus jadwal '" + mataKuliah.getNamaMataKuliah() + "'?")
                        .setPositiveButton("Hapus", (d, which) -> {
                            dashboardViewModel.delete(mataKuliah);
                            Toast.makeText(getContext(), "Jadwal berhasil dihapus", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            } else if (options[item].equals("Batal")) {
                dialog.dismiss();
            }
        });
        builder.show();
    }
}