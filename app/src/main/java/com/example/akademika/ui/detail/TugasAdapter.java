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
        private final View viewStatusStrip;

        TugasViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaTugas = itemView.findViewById(R.id.tv_nama_tugas);
            tvDeadline = itemView.findViewById(R.id.tv_deadline);
            tvNilai = itemView.findViewById(R.id.tv_nilai);
            ivStatusNilai = itemView.findViewById(R.id.iv_status_nilai);
            tvSisaWaktu = itemView.findViewById(R.id.tv_sisa_waktu);
            viewStatusStrip = itemView.findViewById(R.id.view_status_strip);
        }

        void bind(Tugas tugas) {
            tvNamaTugas.setText(tugas.getNamaTugas());
            String status = tugas.getStatus() != null ? tugas.getStatus() : "TO_DO";

            if (tugas.getDeadline() != null) {
                tvDeadline.setText(tugas.getDeadline());
                updateDeadlineVisuals(tugas.getDeadline(), status);
            } else {
                tvDeadline.setText("-");
                tvSisaWaktu.setVisibility(View.GONE);
            }

            // Atur visual berdasarkan status
            switch (status) {
                case "GRADED":
                    tvNilai.setText(String.valueOf(tugas.getNilai()));
                    ivStatusNilai.setVisibility(View.VISIBLE);
                    viewStatusStrip.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.green_success));
                    tvNilai.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.green_success));
                    break;
                case "SUBMITTED":
                    tvNilai.setText("✓");
                    ivStatusNilai.setVisibility(View.GONE);
                    viewStatusStrip.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.blue_submitted));
                    tvNilai.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.blue_submitted));
                    break;
                case "ON_PROGRESS":
                    tvNilai.setText("...");
                    ivStatusNilai.setVisibility(View.GONE);
                    // Warna Oranye Primer untuk On Progress
                    viewStatusStrip.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.orange_primary));
                    tvNilai.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.orange_primary));
                    break;
                default: // "TO_DO"
                    tvNilai.setText("-");
                    ivStatusNilai.setVisibility(View.GONE);
                    // Warna Abu-abu/Border untuk To Do
                    viewStatusStrip.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.gray_todo));
                    tvNilai.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.gray_todo));
                    break;
            }
        }

        private void updateDeadlineVisuals(String deadlineStr, String status) {
            // Jika status sudah GRADED, jangan tampilkan peringatan waktu
            if (status.equals("GRADED")) {
                tvSisaWaktu.setVisibility(View.GONE);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            try {
                Date deadlineDate = sdf.parse(deadlineStr);
                if (deadlineDate == null) return;

                Date today = new Date();
                Date todayZeroTime = sdf.parse(sdf.format(today));

                long diffMillis = deadlineDate.getTime() - todayZeroTime.getTime();
                long diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis);

                tvSisaWaktu.setVisibility(View.VISIBLE);

                if (diffDays < 0) {
                    tvSisaWaktu.setText("Lewat " + Math.abs(diffDays) + " hari");
                    tvSisaWaktu.setTextColor(Color.RED);
                } else if (diffDays == 0) {
                    tvSisaWaktu.setText("Deadline hari ini!");
                    // Warna Oranye Gelap
                    tvSisaWaktu.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.orange_primary_dark));
                } else if (diffDays <= 3) {
                    tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                    // Warna Oranye Primer
                    tvSisaWaktu.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.orange_primary));
                } else {
                    tvSisaWaktu.setText("Sisa " + diffDays + " hari");
                    // Warna Teks Sekunder
                    tvSisaWaktu.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_secondary));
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