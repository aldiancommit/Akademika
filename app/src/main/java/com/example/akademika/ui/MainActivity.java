package com.example.akademika.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;
import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.ui.auth.LoginActivity;
import com.example.akademika.ui.auth.SessionManager;
import com.example.akademika.ui.detail.DetailMataKuliahFragment;
import com.example.akademika.ui.detail.DetailTugasFragment;
import com.example.akademika.ui.matakuliah.DaftarMataKuliahFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);
        View mainLayout = findViewById(R.id.main_layout);

        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        // Hapus kode 'if (savedInstanceState == null)' dari sini,
        // karena DashboardFragment sudah di-load dari activity_main.xml
    }

    // --- METODE NAVIGASI ---

    public void navigateToDetailFragment(MataKuliah mataKuliah) {
        DetailMataKuliahFragment detailFragment = new DetailMataKuliahFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(DetailMataKuliahFragment.EXTRA_MATAKULIAH, mataKuliah);
        detailFragment.setArguments(bundle);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, detailFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void navigateToDetailTugasFragment(Tugas tugas) {
        DetailTugasFragment detailTugasFragment = new DetailTugasFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(DetailTugasFragment.ARG_TUGAS, tugas);
        detailTugasFragment.setArguments(bundle);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, detailTugasFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void navigateToDaftarMataKuliah() {
        DaftarMataKuliahFragment fragment = new DaftarMataKuliahFragment();
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    // --- METODE LOGOUT (OPSIONAL, JIKA DIPANGGIL DARI FRAGMENT LAIN) ---
    public void performLogout() {
        SessionManager sessionManager = new SessionManager(getApplicationContext());
        sessionManager.logoutUser();
        finish();
    }
}