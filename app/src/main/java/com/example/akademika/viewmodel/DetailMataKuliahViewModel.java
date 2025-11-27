package com.example.akademika.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.data.repository.AkademikaRepository;
import java.util.List;

public class DetailMataKuliahViewModel extends AndroidViewModel {
    private final AkademikaRepository mRepository;

    public DetailMataKuliahViewModel(@NonNull Application application) {
        super(application);
        this.mRepository = new AkademikaRepository(application);
    }

    public LiveData<List<Tugas>> getTugasForMataKuliah(String idMataKuliah) {
        return mRepository.getTugasForMataKuliah(idMataKuliah);
    }

    // Menggunakan SimpleCallback untuk signaling
    public void insertTugas(Tugas tugas, AkademikaRepository.SimpleCallback callback) {
        mRepository.insertTugas(tugas, callback);
    }

    public void updateTugas(Tugas tugas) {
        mRepository.updateTugas(tugas);
    }
}