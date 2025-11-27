package com.example.akademika.data.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.local.entity.Tugas;
import com.example.akademika.data.local.entity.User;
import com.example.akademika.data.network.ApiClient;
import com.example.akademika.data.network.DataApiService;
import com.example.akademika.data.network.UserApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AkademikaRepository {

    private final DataApiService dataService;
    private final UserApiService userService;
    // MutableLiveData ini digunakan untuk menyimpan dan membagikan daftar Mata Kuliah
    // ke berbagai ViewModel, termasuk MataKuliahListViewModel untuk Spinner Tugas.
    private final MutableLiveData<List<MataKuliah>> mAllMataKuliah = new MutableLiveData<>();

    public AkademikaRepository(Application application) {
        this.dataService = ApiClient.getDataService();
        this.userService = ApiClient.getUserService();
    }

    // ==========================================
    // INTERFACES UNTUK KOMUNIKASI ASYNCHRONOUS
    // ==========================================

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    // Callback sederhana untuk operasi non-query (Insert Tugas, dll.)
    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
    }

    // ==========================================
    // DATA: MATA KULIAH (CRUD)
    // ==========================================

    public LiveData<List<MataKuliah>> getAllMataKuliah() {
        dataService.getAllMataKuliah().enqueue(new Callback<List<MataKuliah>>() {
            @Override
            public void onResponse(Call<List<MataKuliah>> call, Response<List<MataKuliah>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mAllMataKuliah.postValue(response.body());
                } else {
                    Log.e("API_ERROR", "Gagal ambil matkul: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<List<MataKuliah>> call, Throwable t) {
                Log.e("API_FAILURE", "Koneksi gagal: " + t.getMessage());
            }
        });
        return mAllMataKuliah;
    }

    public void insert(MataKuliah mataKuliah) {
        dataService.createMataKuliah(mataKuliah).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) getAllMataKuliah(); // Refresh list
            }
            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal insert: " + t.getMessage());
            }
        });
    }

    public void update(MataKuliah mataKuliah) {
        dataService.updateMataKuliah(mataKuliah.getId(), mataKuliah).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) getAllMataKuliah();
            }
            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {}
        });
    }

    public void delete(MataKuliah mataKuliah) {
        dataService.deleteMataKuliah(mataKuliah.getId()).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) getAllMataKuliah();
            }
            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {}
        });
    }

    // ==========================================
    // DATA: TUGAS (FETCH DAN CRUD)
    // ==========================================

    // Mengambil SEMUA tugas (Untuk Dashboard)
    public LiveData<List<Tugas>> getAllTugas() {
        MutableLiveData<List<Tugas>> allTugasData = new MutableLiveData<>();
        dataService.getAllTugas().enqueue(new Callback<List<Tugas>>() {
            @Override
            public void onResponse(Call<List<Tugas>> call, Response<List<Tugas>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allTugasData.postValue(response.body());
                } else {
                    Log.e("API_ERROR", "Gagal ambil semua tugas: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<List<Tugas>> call, Throwable t) {
                Log.e("API_FAILURE", "Koneksi gagal getAllTugas: " + t.getMessage());
            }
        });
        return allTugasData;
    }

    // Mengambil tugas spesifik (Untuk Detail Mata Kuliah)
    public LiveData<List<Tugas>> getTugasForMataKuliah(String idMataKuliah) {
        MutableLiveData<List<Tugas>> tugasData = new MutableLiveData<>();
        dataService.getTugasByMatkul(idMataKuliah).enqueue(new Callback<List<Tugas>>() {
            @Override
            public void onResponse(Call<List<Tugas>> call, Response<List<Tugas>> response) {
                if (response.isSuccessful()) { tugasData.postValue(response.body()); }
            }
            @Override
            public void onFailure(Call<List<Tugas>> call, Throwable t) {}
        });
        return tugasData;
    }

    // Insert Tugas dengan Callback Sederhana
    public void insertTugas(Tugas tugas, final SimpleCallback callback) {
        dataService.createTugas(tugas).enqueue(new Callback<Tugas>() {
            @Override
            public void onResponse(Call<Tugas> call, Response<Tugas> response) {
                if (response.isSuccessful()) callback.onSuccess();
                else callback.onError("Gagal simpan: " + response.code());
            }
            @Override
            public void onFailure(Call<Tugas> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void updateTugas(Tugas tugas) {
        dataService.updateTugas(tugas.getId(), tugas).enqueue(new Callback<Tugas>() {
            @Override
            public void onResponse(Call<Tugas> call, Response<Tugas> response) {}
            @Override
            public void onFailure(Call<Tugas> call, Throwable t) {}
        });
    }

    // ==========================================
    // USER: AUTHENTICATION
    // ==========================================

    public void registerUser(User user, final AuthCallback callback) {
        userService.getUserByUsername(user.getUsername()).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onError("Username sudah digunakan!");
                } else {
                    performRegister(user, callback);
                }
            }
            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                callback.onError("Koneksi gagal saat cek username: " + t.getMessage());
            }
        });
    }

    private void performRegister(User user, final AuthCallback callback) {
        userService.registerUser(user).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Gagal Register: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void login(String username, String password, final AuthCallback callback) {
        userService.login(username, password).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    callback.onSuccess(response.body().get(0));
                } else {
                    callback.onError("Username atau Password salah");
                }
            }
            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                callback.onError("Login Error: " + t.getMessage());
            }
        });
    }
}