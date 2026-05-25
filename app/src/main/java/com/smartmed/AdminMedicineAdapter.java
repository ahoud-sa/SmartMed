package com.smartmed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminMedicineAdapter extends RecyclerView.Adapter<AdminMedicineAdapter.ViewHolder> {

    private List<AdminMedicine> medicineList;
    private OnMedicineClickListener listener;

    public interface OnMedicineClickListener {
        void onEditClick(AdminMedicine medicine);
        void onDeleteClick(AdminMedicine medicine);
    }

    public AdminMedicineAdapter(List<AdminMedicine> medicineList, OnMedicineClickListener listener) {
        this.medicineList = medicineList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_medicine, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminMedicine med = medicineList.get(position);
        holder.name.setText(med.getName());
        holder.prod.setText("الإنتاج: " + med.getProductionDate());
        holder.exp.setText("الانتهاء: " + med.getExpiryDate());
        holder.owner.setText("بواسطة: " + med.getOwnerName());

        // أزرار التعديل والحذف
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(med));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(med));
    }

    @Override
    public int getItemCount() { return medicineList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, prod, exp, owner;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvAdminMedName);
            prod = itemView.findViewById(R.id.tvAdminProdDate);
            exp = itemView.findViewById(R.id.tvAdminExpDate);
            owner = itemView.findViewById(R.id.tvAdminOwnerName);
            btnEdit = itemView.findViewById(R.id.btnEditMedicine);
            btnDelete = itemView.findViewById(R.id.btnDeleteMedicine);
        }
    }
}