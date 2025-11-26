package com.example.akademika.data.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor; // Import ini harusnya sudah tidak merah

public class ApiClient {

    // GANTI DENGAN URL MOCKAPI ANDA YANG BENAR
    private static final String BASE_URL_DATA = "https://692594bc82b59600d7243a08.mockapi.io/";
    private static final String BASE_URL_USER = "https://6925cff782b59600d7254d81.mockapi.io/";

    private static Retrofit retrofitData = null;
    private static Retrofit retrofitUser = null;

    // --- METODE BARU: Membuat Client dengan Logger ---
    private static OkHttpClient getClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        // Level BODY akan menampilkan isi JSON lengkap di Logcat
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        return new OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .build();
    }

    public static DataApiService getDataService() {
        if (retrofitData == null) {
            retrofitData = new Retrofit.Builder()
                    .baseUrl(BASE_URL_DATA)
                    .client(getClient()) // Pasang Logger di sini
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitData.create(DataApiService.class);
    }

    public static UserApiService getUserService() {
        if (retrofitUser == null) {
            retrofitUser = new Retrofit.Builder()
                    .baseUrl(BASE_URL_USER)
                    .client(getClient()) // Pasang Logger di sini
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitUser.create(UserApiService.class);
    }
}