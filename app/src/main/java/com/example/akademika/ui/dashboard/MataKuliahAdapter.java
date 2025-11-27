package com.example.akademika.ui.matakuliah;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MataKuliahAdapter extends RecyclerView.Adapter<MataKuliahAdapter.MataKuliahViewHolder> {

    private List<MataKuliah> listMataKuliah = new ArrayList<>();
    private OnItemClickCallback onItemClickCallback;
    private OnItemLongClickCallback onItemLongClickCallback; // ⬅️ DITAMBAHKAN KEMBALI DARI FRAGMENT

    public void setListMataKuliah(List<MataKuliah> listMataKuliah) {
        this.listMataKuliah = listMataKuliah;
        notifyDataSetChanged();
    }

    public void setOnItemClickCallback(OnItemClickCallback onItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback;
    }

    // ⬅️ METHOD BARU
    public void setOnItemLongClickCallback(OnItemLongClickCallback onItemLongClickCallback) {
        this.onItemLongClickCallback = onItemLongClickCallback;
    }

    @NonNull
    @Override
    public MataKuliahViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_matakuliah, parent, false);
        return new MataKuliahViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MataKuliahViewHolder holder, int position) {
        MataKuliah mataKuliah = listMataKuliah.get(position);
        holder.bind(mataKuliah);

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickCallback != null) {
                onItemClickCallback.onItemClicked(mataKuliah);
            }
        });

        // ⬅️ LOGIKA LONG CLICK DITAMBAHKAN KEMBALI
        holder.itemView.setOnLongClickListener(v -> {
            if (onItemLongClickCallback != null) {
                onItemLongClickCallback.onItemLongClicked(listMataKuliah.get(holder.getAdapterPosition()));
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listMataKuliah.size();
    }

    public class MataKuliahViewHolder extends RecyclerView.ViewHolder {
        // TextViews
        TextView tvNamaMatkul, tvDosen, tvWaktu, tvRuang;
        Chip chipSKS;

        // ProgressBar Views
        View progressTugas, progressUTS, progressUAS;
        TextView tvBobotTugas, tvBobotUTS, tvBobotUAS;

        // Ikon Mata Kuliah
        ImageView ivMatkulIcon;

        public MataKuliahViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaMatkul = itemView.findViewById(R.id.item_tv_nama_matkul);
            tvDosen = itemView.findViewById(R.id.item_tv_dosen);
            tvWaktu = itemView.findViewById(R.id.item_tv_waktu);
            tvRuang = itemView.findViewById(R.id.item_tv_ruang);
            chipSKS = itemView.findViewById(R.id.item_chip_sks);

            // ProgressBar
            progressTugas = itemView.findViewById(R.id.item_progress_tugas);
            progressUTS = itemView.findViewById(R.id.item_progress_uts);
            progressUAS = itemView.findViewById(R.id.item_progress_uas);
            tvBobotTugas = itemView.findViewById(R.id.item_tv_bobot_tugas);
            tvBobotUTS = itemView.findViewById(R.id.item_tv_bobot_uts);
            tvBobotUAS = itemView.findViewById(R.id.item_tv_bobot_uas);

            // Ikon
            ivMatkulIcon = itemView.findViewById(R.id.item_iv_matkul_icon);
        }

        public void bind(MataKuliah matkul) {
            tvNamaMatkul.setText(matkul.getNamaMataKuliah());

            // 🟢 PERBAIKAN GETTER
            tvDosen.setText(matkul.getNamaDosen());
            tvWaktu.setText(matkul.getWaktu()); // Waktu sudah berisi Hari dan Jam
            tvRuang.setText(matkul.getRuang());
            chipSKS.setText(matkul.getJumlahSKS() + " SKS"); // Jumlah SKS

            // Atur Bobot Penilaian
            int bobotTugas = matkul.getBobotTugas();
            int bobotUTS = matkul.getBobotUTS();
            int bobotUAS = matkul.getBobotUAS();

            tvBobotTugas.setText("Tugas: " + bobotTugas + "%");
            tvBobotUTS.setText("UTS: " + bobotUTS + "%");
            tvBobotUAS.setText("UAS: " + bobotUAS + "%");

            // Atur lebar ProgressBar secara dinamis berdasarkan bobot
            LinearLayout.LayoutParams paramsTugas = (LinearLayout.LayoutParams) progressTugas.getLayoutParams();
            paramsTugas.weight = bobotTugas;
            progressTugas.setLayoutParams(paramsTugas);

            LinearLayout.LayoutParams paramsUTS = (LinearLayout.LayoutParams) progressUTS.getLayoutParams();
            paramsUTS.weight = bobotUTS;
            progressUTS.setLayoutParams(paramsUTS);

            LinearLayout.LayoutParams paramsUAS = (LinearLayout.LayoutParams) progressUAS.getLayoutParams();
            paramsUAS.weight = bobotUAS;
            progressUAS.setLayoutParams(paramsUAS);

            // Set ikon mata kuliah secara dinamis
            int[] iconDrawables = {
                    R.drawable.ic_book,
            };
            Random random = new Random();
            int randomIcon = iconDrawables[random.nextInt(iconDrawables.length)];
            ivMatkulIcon.setImageResource(randomIcon);

            // Catatan: Anda perlu membuat resource ic_laptop, ic_code, ic_flask, ic_math, ic_globe
            // Jika tidak, error linking akan terjadi.
        }
    }

    public interface OnItemClickCallback {
        void onItemClicked(MataKuliah mataKuliah);
    }

    // ⬅️ INTERFACE UNTUK LONG CLICK
    public interface OnItemLongClickCallback {
        void onItemLongClicked(MataKuliah mataKuliah);
    }
}