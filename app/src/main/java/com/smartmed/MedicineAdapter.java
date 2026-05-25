package com.smartmed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private List<Medicine> medicineList;

    private OnAlarmClickListener alarmListener;

    public interface OnAlarmClickListener {
        void onAlarmClick(Medicine medicine);
    }

    public MedicineAdapter(List<Medicine> medicineList, OnAlarmClickListener alarmListener) {
        this.medicineList = medicineList;
        this.alarmListener = alarmListener;
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        holder.txtMedName.setText(medicine.getName());
        holder.txtExpiryDate.setText("تنتهي في: " + medicine.getExpiryDate());

        holder.imgSetAlarm.setOnClickListener(v -> alarmListener.onAlarmClick(medicine));
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    public static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView txtMedName, txtExpiryDate;
        ImageView imgSetAlarm;
        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMedName = itemView.findViewById(R.id.txtMedName);
            txtExpiryDate = itemView.findViewById(R.id.txtExpiryDate);
            imgSetAlarm = itemView.findViewById(R.id.imgSetAlarm);
        }
    }
}