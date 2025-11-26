package com.example.akademika.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.repository.AkademikaRepository;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final AkademikaRepository mRepository;
    // LiveData ini akan menampung data dari Repository
    private final LiveData<List<MataKuliah>> mAllMataKuliah;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AkademikaRepository(application);

        // 1. Hubungkan variabel ini ke Repository
        mAllMataKuliah = mRepository.getAllMataKuliah();

        // 2. PENTING: Panggil method ini agar Retrofit mulai mengambil data saat aplikasi dibuka
        fetchMataKuliah();
    }

    public LiveData<List<MataKuliah>> getAllMataKuliah() {
        return mAllMataKuliah;
    }

    // Method khusus untuk memaksa refresh data
    public void fetchMataKuliah() {
        mRepository.getAllMataKuliah();
    }

    public void insert(MataKuliah mataKuliah) {
        mRepository.insert(mataKuliah);
    }

    public void update(MataKuliah mataKuliah) {
        mRepository.update(mataKuliah);
    }

    public void delete(MataKuliah mataKuliah) {
        mRepository.delete(mataKuliah);
    }
}