package com.example.akademika.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.akademika.R;
import com.example.akademika.data.local.entity.MataKuliah;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahAdapter extends RecyclerView.Adapter<MataKuliahAdapter.MataKuliahViewHolder> {

    private final List<MataKuliah> listMataKuliah = new ArrayList<>();
    private OnItemClickCallback onItemClickCallback;
    private OnItemLongClickCallback onItemLongClickCallback;

    public void setOnItemClickCallback(OnItemClickCallback onItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback;
    }

    public void setOnItemLongClickCallback(OnItemLongClickCallback onItemLongClickCallback) {
        this.onItemLongClickCallback = onItemLongClickCallback;
    }

    public void setListMataKuliah(List<MataKuliah> listMataKuliah) {
        this.listMataKuliah.clear();
        this.listMataKuliah.addAll(listMataKuliah);
        notifyDataSetChanged();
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
                onItemClickCallback.onItemClicked(listMataKuliah.get(holder.getAdapterPosition()));
            }
        });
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

    static class MataKuliahViewHolder extends RecyclerView.ViewHolder {
        // Deklarasi semua View
        private final TextView tvItemMatakuliah, tvItemRuang, tvItemDosen, tvItemWaktu,
                tvBobotTugas, tvBobotUts, tvBobotUas;
        private final Chip chipSks;
        private final View progressTugas, progressUts, progressUas;

        MataKuliahViewHolder(@NonNull View itemView) {
            super(itemView);
            // Inisialisasi semua View menggunakan ID BARU dari item_matakuliah.xml
            tvItemMatakuliah = itemView.findViewById(R.id.item_tv_nama_matkul);
            chipSks = itemView.findViewById(R.id.item_chip_sks);
            tvItemRuang = itemView.findViewById(R.id.item_tv_ruang);
            tvItemDosen = itemView.findViewById(R.id.item_tv_dosen);
            tvItemWaktu = itemView.findViewById(R.id.item_tv_waktu);

            progressTugas = itemView.findViewById(R.id.item_progress_tugas);
            progressUts = itemView.findViewById(R.id.item_progress_uts);
            progressUas = itemView.findViewById(R.id.item_progress_uas);

            tvBobotTugas = itemView.findViewById(R.id.item_tv_bobot_tugas);
            tvBobotUts = itemView.findViewById(R.id.item_tv_bobot_uts);
            tvBobotUas = itemView.findViewById(R.id.item_tv_bobot_uas);
        }

        void bind(MataKuliah mataKuliah) {
            // Mengisi data jadwal
            tvItemMatakuliah.setText(mataKuliah.getNamaMataKuliah());
            chipSks.setText(String.format("%d SKS", mataKuliah.getJumlahSKS()));
            tvItemRuang.setText(mataKuliah.getRuang());
            tvItemDosen.setText(mataKuliah.getNamaDosen().replace(", ", "\n").replace(",", "\n"));
            tvItemWaktu.setText(mataKuliah.getWaktu());

            // Mengatur bobot untuk Progress Bar
            LinearLayout.LayoutParams paramsTugas = (LinearLayout.LayoutParams) progressTugas.getLayoutParams();
            paramsTugas.weight = mataKuliah.getBobotTugas();
            progressTugas.setLayoutParams(paramsTugas);

            LinearLayout.LayoutParams paramsUts = (LinearLayout.LayoutParams) progressUts.getLayoutParams();
            paramsUts.weight = mataKuliah.getBobotUTS();
            progressUts.setLayoutParams(paramsUts);

            LinearLayout.LayoutParams paramsUas = (LinearLayout.LayoutParams) progressUas.getLayoutParams();
            paramsUas.weight = mataKuliah.getBobotUAS();
            progressUas.setLayoutParams(paramsUas);

            // Mengisi teks keterangan bobot
            tvBobotTugas.setText(String.format("Tugas: %d%%", mataKuliah.getBobotTugas()));
            tvBobotUts.setText(String.format("UTS: %d%%", mataKuliah.getBobotUTS()));
            tvBobotUas.setText(String.format("UAS: %d%%", mataKuliah.getBobotUAS()));
        }
    }

    public interface OnItemClickCallback { void onItemClicked(MataKuliah data); }
    public interface OnItemLongClickCallback { void onItemLongClicked(MataKuliah data); }
}