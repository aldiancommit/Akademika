package com.example.akademika.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.repository.AkademikaRepository;
import java.util.List;

public class MataKuliahListViewModel extends AndroidViewModel {

    private final AkademikaRepository mRepository;
    private final LiveData<List<MataKuliah>> mAllMataKuliah;

    public MataKuliahListViewModel(@NonNull Application application) {
        super(application);
        this.mRepository = new AkademikaRepository(application);
        // Memuat data Matkul saat ViewModel dibuat
        this.mAllMataKuliah = mRepository.getAllMataKuliah();
    }

    public LiveData<List<MataKuliah>> getAllMataKuliah() {
        return mAllMataKuliah;
    }

    public void fetchMatakuliah() {
        mRepository.getAllMataKuliah();
    }
}