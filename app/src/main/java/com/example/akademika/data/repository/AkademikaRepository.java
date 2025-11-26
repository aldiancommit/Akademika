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

    // LiveData untuk menampung list mata kuliah agar bisa diobservasi oleh ViewModel
    private final MutableLiveData<List<MataKuliah>> mAllMataKuliah = new MutableLiveData<>();

    public AkademikaRepository(Application application) {
        // Inisialisasi kedua service (Data & User)
        this.dataService = ApiClient.getDataService();
        this.userService = ApiClient.getUserService();
    }

    // ==========================================
    // BAGIAN DATA: MATA KULIAH
    // ==========================================

    /**
     * Mengambil semua data mata kuliah dari API.
     * Hasilnya akan dimasukkan ke mAllMataKuliah.
     */
    public LiveData<List<MataKuliah>> getAllMataKuliah() {
        Log.d("API_REQUEST", "Memulai request getAllMataKuliah...");

        dataService.getAllMataKuliah().enqueue(new Callback<List<MataKuliah>>() {
            @Override
            public void onResponse(Call<List<MataKuliah>> call, Response<List<MataKuliah>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("API_SUCCESS", "Data Mata Kuliah diterima: " + response.body().size() + " item");
                    // Post value ke LiveData agar UI terupdate
                    mAllMataKuliah.postValue(response.body());
                } else {
                    Log.e("API_ERROR", "Gagal ambil matkul. Code: " + response.code());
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
        Log.d("API_REQUEST", "Menambahkan Mata Kuliah: " + mataKuliah.getNamaMataKuliah());

        dataService.createMataKuliah(mataKuliah).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) {
                    Log.d("API_SUCCESS", "Berhasil menambah data");
                    // PENTING: Refresh list setelah menambah data agar tampil di Dashboard
                    getAllMataKuliah();
                } else {
                    Log.e("API_ERROR", "Gagal menambah data: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal insert: " + t.getMessage());
            }
        });
    }

    public void update(MataKuliah mataKuliah) {
        Log.d("API_REQUEST", "Update Mata Kuliah ID: " + mataKuliah.getId());

        dataService.updateMataKuliah(mataKuliah.getId(), mataKuliah).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) {
                    Log.d("API_SUCCESS", "Berhasil update data");
                    getAllMataKuliah(); // Refresh list
                }
            }

            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal update: " + t.getMessage());
            }
        });
    }

    public void delete(MataKuliah mataKuliah) {
        Log.d("API_REQUEST", "Hapus Mata Kuliah ID: " + mataKuliah.getId());

        dataService.deleteMataKuliah(mataKuliah.getId()).enqueue(new Callback<MataKuliah>() {
            @Override
            public void onResponse(Call<MataKuliah> call, Response<MataKuliah> response) {
                if (response.isSuccessful()) {
                    Log.d("API_SUCCESS", "Berhasil hapus data");
                    getAllMataKuliah(); // Refresh list
                }
            }

            @Override
            public void onFailure(Call<MataKuliah> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal delete: " + t.getMessage());
            }
        });
    }

    // ==========================================
    // BAGIAN DATA: TUGAS
    // ==========================================

    public LiveData<List<Tugas>> getTugasForMataKuliah(String idMataKuliah) {
        MutableLiveData<List<Tugas>> tugasData = new MutableLiveData<>();

        Log.d("API_REQUEST", "Ambil tugas untuk ID Matkul: " + idMataKuliah);

        dataService.getTugasByMatkul(idMataKuliah).enqueue(new Callback<List<Tugas>>() {
            @Override
            public void onResponse(Call<List<Tugas>> call, Response<List<Tugas>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("API_SUCCESS", "Tugas diterima: " + response.body().size() + " item");
                    tugasData.postValue(response.body());
                } else {
                    Log.e("API_ERROR", "Gagal ambil tugas: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Tugas>> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal koneksi tugas: " + t.getMessage());
            }
        });

        return tugasData;
    }

    public void insertTugas(Tugas tugas) {
        Log.d("API_REQUEST", "Insert Tugas: " + tugas.getNamaTugas());

        dataService.createTugas(tugas).enqueue(new Callback<Tugas>() {
            @Override
            public void onResponse(Call<Tugas> call, Response<Tugas> response) {
                if(response.isSuccessful()) Log.d("API_SUCCESS", "Tugas berhasil disimpan");
            }
            @Override
            public void onFailure(Call<Tugas> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal insert tugas: " + t.getMessage());
            }
        });
    }

    public void updateTugas(Tugas tugas) {
        Log.d("API_REQUEST", "Update Tugas ID: " + tugas.getId());

        dataService.updateTugas(tugas.getId(), tugas).enqueue(new Callback<Tugas>() {
            @Override
            public void onResponse(Call<Tugas> call, Response<Tugas> response) {
                if(response.isSuccessful()) Log.d("API_SUCCESS", "Tugas berhasil diupdate");
            }
            @Override
            public void onFailure(Call<Tugas> call, Throwable t) {
                Log.e("API_FAILURE", "Gagal update tugas: " + t.getMessage());
            }
        });
    }

    // ==========================================
    // BAGIAN USER: AUTHENTICATION
    // ==========================================

    public void registerUser(User user, final AuthCallback callback) {
        Log.d("API_REQUEST", "Register User: " + user.getUsername());

        // Cek dulu apakah username sudah ada (Manual check karena MockAPI tidak punya constraint unique)
        userService.getUserByUsername(user.getUsername()).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // Username sudah ada
                    callback.onError("Username sudah digunakan!");
                } else {
                    // Username tersedia, lanjutkan register
                    performRegister(user, callback);
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                callback.onError("Koneksi gagal: " + t.getMessage());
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
        Log.d("API_REQUEST", "Login User: " + username);

        userService.login(username, password).enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // MockAPI mengembalikan list hasil filter, ambil user pertama
                    Log.d("API_SUCCESS", "Login Berhasil");
                    callback.onSuccess(response.body().get(0));
                } else {
                    Log.e("API_ERROR", "Login Gagal: User tidak ditemukan");
                    callback.onError("Username atau Password salah");
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                Log.e("API_FAILURE", "Login Error: " + t.getMessage());
                callback.onError(t.getMessage());
            }
        });
    }

    // Interface untuk komunikasi balik ke ViewModel (Success/Error)
    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }
}