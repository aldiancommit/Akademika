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
    /**
     * Metode pembungkus (wrapper) untuk menyimpan tugas baru.
     * UI akan memanggil metode ini saat pengguna menambahkan tugas baru.
     * @param tugas Objek Tugas yang akan disimpan ke database.
     */
    public void insertTugas(Tugas tugas) {
        mRepository.insertTugas(tugas);
    }
    public void updateTugas(Tugas tugas) {
        mRepository.updateTugas(tugas);
    }
}