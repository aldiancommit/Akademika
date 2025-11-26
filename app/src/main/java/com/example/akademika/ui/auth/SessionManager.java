package com.example.akademika.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.akademika.ui.MainActivity;

public class SessionManager {

    private static final String PREF_NAME = "AkademikaSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Context _context;

    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Menyimpan sesi login.
     * PERBAIKAN: userId sekarang disimpan sebagai String untuk mendukung ID dari API.
     */
    public void createLoginSession(String userId, String username) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);

        // ⚠️ DIUBAH: Menggunakan putString karena userId sekarang tipe String
        editor.putString(KEY_USER_ID, userId);

        editor.putString(KEY_USERNAME, username);
        editor.commit();
    }

    /**
     * Mengecek status login. Jika sudah login, akan langsung redirect ke MainActivity.
     */
    public void checkLogin() {
        if (this.isLoggedIn()) {
            Intent i = new Intent(_context, MainActivity.class);
            // Menutup semua activity sebelumnya agar user tidak bisa back ke login
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            _context.startActivity(i);
        }
    }

    /**
     * Mengambil ID user yang sedang login.
     * @return ID user sebagai String, atau null jika tidak ada.
     */
    public String getUserId() {
        return pref.getString(KEY_USER_ID, null);
    }

    /**
     * Mengambil username yang sedang login.
     */
    public String getUsername() {
        return pref.getString(KEY_USERNAME, null);
    }

    /**
     * Mengecek status login.
     * @return true jika user sudah login, false jika belum.
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Menghapus sesi login (logout) dan kembali ke LoginActivity.
     */
    public void logoutUser() {
        // Menghapus semua data sesi
        editor.clear();
        editor.commit();

        // Redirect ke LoginActivity
        Intent i = new Intent(_context, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        _context.startActivity(i);
    }
}