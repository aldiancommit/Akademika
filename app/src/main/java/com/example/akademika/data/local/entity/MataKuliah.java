package com.example.akademika.data.local.entity;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class MataKuliah implements Serializable {
    // ID di MockAPI adalah String
    @SerializedName("id")
    private String id;

    @SerializedName("nama_matakuliah")
    private String namaMataKuliah;

    @SerializedName("ruang")
    private String ruang;

    @SerializedName("nama_dosen")
    private String namaDosen;

    @SerializedName("waktu")
    private String waktu;

    @SerializedName("jumlah_sks")
    private int jumlahSKS;

    @SerializedName("bobot_tugas")
    private int bobotTugas;

    @SerializedName("bobot_uts")
    private int bobotUTS;

    @SerializedName("bobot_uas")
    private int bobotUAS;

    // Constructor Kosong (Penting untuk Gson)
    public MataKuliah() {}

    // Constructor Lengkap (Tanpa ID, karena ID generate server)
    public MataKuliah(String namaMataKuliah, String ruang, String namaDosen, String waktu, int jumlahSKS, int bobotTugas, int bobotUTS, int bobotUAS) {
        this.namaMataKuliah = namaMataKuliah;
        this.ruang = ruang;
        this.namaDosen = namaDosen;
        this.waktu = waktu;
        this.jumlahSKS = jumlahSKS;
        this.bobotTugas = bobotTugas;
        this.bobotUTS = bobotUTS;
        this.bobotUAS = bobotUAS;
    }

    // --- Getter dan Setter (Sesuaikan ID jadi String) ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNamaMataKuliah() { return namaMataKuliah; }
    public void setNamaMataKuliah(String namaMataKuliah) { this.namaMataKuliah = namaMataKuliah; }

    public String getRuang() { return ruang; }
    public void setRuang(String ruang) { this.ruang = ruang; }

    public String getNamaDosen() { return namaDosen; }
    public void setNamaDosen(String namaDosen) { this.namaDosen = namaDosen; }

    public String getWaktu() { return waktu; }
    public void setWaktu(String waktu) { this.waktu = waktu; }

    public int getJumlahSKS() { return jumlahSKS; }
    public void setJumlahSKS(int jumlahSKS) { this.jumlahSKS = jumlahSKS; }

    public int getBobotTugas() { return bobotTugas; }
    public void setBobotTugas(int bobotTugas) { this.bobotTugas = bobotTugas; }

    public int getBobotUTS() { return bobotUTS; }
    public void setBobotUTS(int bobotUTS) { this.bobotUTS = bobotUTS; }

    public int getBobotUAS() { return bobotUAS; }
    public void setBobotUAS(int bobotUAS) { this.bobotUAS = bobotUAS; }
}