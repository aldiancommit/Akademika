package com.example.akademika.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.akademika.data.local.entity.User;
import com.example.akademika.data.repository.AkademikaRepository;

public class AuthViewModel extends AndroidViewModel {

    private final AkademikaRepository mRepository;

    // LiveData Boolean untuk Navigasi (Sukses/Gagal)
    private final MutableLiveData<Boolean> registerResult = new MutableLiveData<>();
    // LiveData String untuk Pesan Error (BARU)
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final MutableLiveData<User> loginResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.mRepository = new AkademikaRepository(application);
    }

    public LiveData<Boolean> getRegisterResult() { return registerResult; }

    // Getter untuk Pesan Error
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public LiveData<User> getLoginResult() { return loginResult; }

    public void register(String username, String password) {
        User newUser = new User(username, password);

        mRepository.registerUser(newUser, new AkademikaRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                registerResult.postValue(true);
            }

            @Override
            public void onError(String message) {
                // Simpan pesan error asli dari Repository/API
                errorMessage.postValue(message);
                registerResult.postValue(false);
            }
        });
    }

    public void login(String username, String password) {
        mRepository.login(username, password, new AkademikaRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                loginResult.postValue(user);
            }
            @Override
            public void onError(String message) {
                // Simpan pesan error juga untuk login
                errorMessage.postValue(message);
                loginResult.postValue(null);
            }
        });
    }
}