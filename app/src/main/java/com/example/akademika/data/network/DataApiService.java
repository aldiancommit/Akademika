package com.example.akademika.data.network;

import com.example.akademika.data.local.entity.MataKuliah;
import com.example.akademika.data.local.entity.Tugas;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface DataApiService {
    // --- Mata Kuliah ---
    @GET("matakuliah")
    Call<List<MataKuliah>> getAllMataKuliah();

    @POST("matakuliah")
    Call<MataKuliah> createMataKuliah(@Body MataKuliah mataKuliah);

    @PUT("matakuliah/{id}")
    Call<MataKuliah> updateMataKuliah(@Path("id") String id, @Body MataKuliah mataKuliah);

    @DELETE("matakuliah/{id}")
    Call<MataKuliah> deleteMataKuliah(@Path("id") String id);

    // --- Tugas ---
    // Mengambil tugas berdasarkan ID Matakuliah (Fitur Filter MockAPI)
    @GET("tugas")
    Call<List<Tugas>> getTugasByMatkul(@Query("id_matakuliah") String idMatkul);

    @POST("tugas")
    Call<Tugas> createTugas(@Body Tugas tugas);

    @PUT("tugas/{id}")
    Call<Tugas> updateTugas(@Path("id") String id, @Body Tugas tugas);
}