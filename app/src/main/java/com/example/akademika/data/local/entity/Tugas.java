package com.example.akademika.data.local.entity;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Tugas implements Serializable {
    @SerializedName("id")
    private String id;

    // Foreign Key juga String
    @SerializedName("id_matakuliah")
    private String idMataKuliah;

    @SerializedName("nama_tugas")
    private String namaTugas;

    @SerializedName("deadline")
    private String deadline;

    @SerializedName("nilai")
    private int nilai;

    @SerializedName("status")
    private String status;

    @SerializedName("catatan")
    private String catatan;

    public Tugas() {}

    public Tugas(String idMataKuliah, String namaTugas, String deadline, int nilai, String status, String catatan) {
        this.idMataKuliah = idMataKuliah;
        this.namaTugas = namaTugas;
        this.deadline = deadline;
        this.nilai = nilai;
        this.status = status;
        this.catatan = catatan;
    }

    // Getter Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdMataKuliah() { return idMataKuliah; }
    public void setIdMataKuliah(String idMataKuliah) { this.idMataKuliah = idMataKuliah; }

    public String getNamaTugas() { return namaTugas; }
    public void setNamaTugas(String namaTugas) { this.namaTugas = namaTugas; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public int getNilai() { return nilai; }
    public void setNilai(int nilai) { this.nilai = nilai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}