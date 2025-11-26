package com.example.akademika.ui.dashboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.akademika.R;
import com.example.akademika.ui.MainActivity;
import com.example.akademika.ui.auth.SessionManager;
import com.google.android.material.card.MaterialCardView;

public class DashboardFragment extends Fragment {

    private TextView tvGreetingLine1, tvGreetingLine2;
    private SessionManager sessionManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Menghubungkan layout XML fragment_dashboard
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inisialisasi SessionManager
        sessionManager = new SessionManager(requireContext());

        // Hubungkan Komponen View
        tvGreetingLine1 = view.findViewById(R.id.tv_greeting_line1);
        tvGreetingLine2 = view.findViewById(R.id.tv_greeting_line2);
        ImageView imgProfile = view.findViewById(R.id.img_profile);

        MaterialCardView cardJadwalMatkul = view.findViewById(R.id.card_tambah_matkul);
        MaterialCardView cardLihatTugas = view.findViewById(R.id.card_lihat_tugas);
        MaterialCardView cardProgresIpk = view.findViewById(R.id.card_progres_ipk);
        MaterialCardView cardPengaturan = view.findViewById(R.id.card_pengaturan);

        // --- 1. Logika Sapaan Pengguna ---
        String username = sessionManager.getUsername();
        if (username != null) {
            tvGreetingLine1.setText("Selamat Datang,");
            tvGreetingLine2.setText(username + "!");
        }

        // --- 2. Logika Logout (Klik Foto Profil) ---
        imgProfile.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin keluar?")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        sessionManager.logoutUser();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // --- 3. Navigasi ke Daftar Mata Kuliah ---
        cardJadwalMatkul.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                // Memanggil method di MainActivity untuk pindah Fragment
                ((MainActivity) getActivity()).navigateToDaftarMataKuliah();
            }
        });

        // --- 4. Placeholder untuk Fitur Lain ---
        cardLihatTugas.setOnClickListener(v ->
                Toast.makeText(getContext(), "Fitur Lihat Tugas akan segera hadir", Toast.LENGTH_SHORT).show()
        );

        cardProgresIpk.setOnClickListener(v ->
                Toast.makeText(getContext(), "Fitur Progres IPK akan segera hadir", Toast.LENGTH_SHORT).show()
        );

        cardPengaturan.setOnClickListener(v ->
                Toast.makeText(getContext(), "Fitur Pengaturan akan segera hadir", Toast.LENGTH_SHORT).show()
        );
    }
}