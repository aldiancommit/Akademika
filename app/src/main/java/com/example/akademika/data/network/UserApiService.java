package com.example.akademika.data.network;

import com.example.akademika.data.local.entity.User;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface UserApiService {
    @POST("users")
    Call<User> registerUser(@Body User user);
    @GET("users")
    Call<List<User>> login(@Query("username") String username, @Query("password") String password);
    @GET("users")
    Call<List<User>> getUserByUsername(@Query("username") String username);
}