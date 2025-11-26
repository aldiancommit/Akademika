package com.example.akademika.ui.detail;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.akademika.R;
import com.example.akademika.data.local.entity.Tugas;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TugasAdapter extends RecyclerView.Adapter<TugasAdapter.TugasViewHolder> {

    private final List<Tugas> listTugas = new ArrayList<>();
    private OnItemClickCallback onItemClickCallback;

    public void setOnItemClickCallback(OnItemClickCallback onItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback;
    }

    public void setListTugas(List<Tugas> listTugas) {
        this.listTugas.clear();
        this.listTugas.addAll(listTugas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TugasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tugas, parent, false);
        return new TugasViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TugasViewHolder holder, int position) {
        Tugas tugas = listTugas.get(position);
        holder.bind(tugas);
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickCallback != null) {
                onItemClickCallback.onItemClicked(listTugas.get(holder.getAdapterPosition()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return listTugas.size();
    }

    static class TugasViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaTugas;
        private final TextView tvDeadline;
        private final TextView tvNilai;
        private final ImageView ivStatusNilai;
        private final TextView tvSisaWaktu;

        TugasViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaTugas = itemView.findViewById(R.id.tv_nama_tugas);
            tvDeadline = itemView.findViewById(R.id.tv_deadline);
            tvNilai = itemView.findViewById(R.id.tv_nilai);
            ivStatusNilai = itemView.findViewById(R.id.iv_status_nilai);
            tvSisaWaktu = itemView.findViewById(R.id.tv_sisa_waktu);
        }

        void bind(Tugas tugas) {
            tvNamaTugas.setText(tugas.getNamaTugas());
            tvDeadline.setText(tugas.getDeadline());

            updateDeadlineVisuals(tugas.getDeadline());

            switch (tugas.getStatus()) {
                case "GRADED":
                    tvNilai.setText(String.valueOf(tugas.getNilai()));
                    ivStatusNilai.setVisibility(View.VISIBLE);
                    break;
                case "SUBMITTED":
                    tvNilai.setText("✓");
                    ivStatusNilai.setVisibility(View.GONE);
                    break;
                case "ON_PROGRESS":
                    tvNilai.setText("...");
                    ivStatusNilai.setVisibility(View.GONE);
                    break;
                default: // "TO_DO"
                    tvNilai.setText("-");
                    ivStatusNilai.setVisibility(View.GONE);
                    break;
            }
        }

        private void updateDeadlineVisuals(String deadlineStr) {
            if (deadlineStr == null || deadlineStr.isEmpty()) {
                tvSisaWaktu.setVisibility(View.GONE);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            try {
                Date deadlineDate = sdf.parse(deadlineStr);
                Date today = new Date();
                long todayMillis = sdf.parse(sdf.format(today)).getTime();
                long diffMillis = deadlineDate.getTime() - todayMillis;
                long diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis);

                tvSisaWaktu.setVisibility(View.VISIBLE);

                if (diffDays < 0) {
                    tvSisaWaktu.setText("Lewat " + Math.abs(diffDays) + " hari");
                    tvSisaWaktu.setTextColor(Color.RED);
                } else if (diffDays == 0) {
                    tvSisaWaktu.setText("Deadline hari ini!");
                    tvSisaWaktu.setTextColor(Color.parseColor("#FF8C00")); // Oranye Tua
                } else if (diffDays <= 3) {
                    tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                    tvSisaWaktu.setTextColor(Color.parseColor("#FF8C00")); // Oranye Tua
                } else {
                    tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                    tvSisaWaktu.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));
                }
            } catch (ParseException e) {
                e.printStackTrace();
                tvSisaWaktu.setVisibility(View.GONE);
            }
        }
    }

    public interface OnItemClickCallback {
        void onItemClicked(Tugas data);
    }
}