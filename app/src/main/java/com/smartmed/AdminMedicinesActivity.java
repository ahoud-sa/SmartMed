package com.smartmed;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class AdminMedicinesActivity extends AppCompatActivity {

    private RecyclerView rv;
    private AdminMedicineAdapter adapter;
    private List<AdminMedicine> list;
    private ProgressBar pb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_medicines);

        rv = findViewById(R.id.rvAllMedicines);
        pb = findViewById(R.id.progressBar);

        rv.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();

        adapter = new AdminMedicineAdapter(list, new AdminMedicineAdapter.OnMedicineClickListener() {
            @Override
            public void onEditClick(AdminMedicine medicine) {
                showEditDialog(medicine);
            }

            @Override
            public void onDeleteClick(AdminMedicine medicine) {
                showDeleteConfirmation(medicine);
            }
        });
        rv.setAdapter(adapter);

        loadAllData();
    }

    private void loadAllData() {
        pb.setVisibility(View.VISIBLE);
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users");

        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot userSnap : snapshot.getChildren()) {
                    String userId = userSnap.getKey(); // جلب الـ UserId
                    String ownerName = userSnap.child("FullName").getValue(String.class);
                    if (ownerName == null) ownerName = "مستخدم غير معروف";

                    // 1. أدوية المستخدم الأساسي
                    if (userSnap.hasChild("Medicines")) {
                        for (DataSnapshot medSnap : userSnap.child("Medicines").getChildren()) {
                            addMedicineToList(medSnap, ownerName, userId, null);
                        }
                    }

                    // 2. أدوية أفراد العائلة
                    if (userSnap.hasChild("FamilyMembers")) {
                        for (DataSnapshot memberSnap : userSnap.child("FamilyMembers").getChildren()) {
                            String familyMemberId = memberSnap.getKey(); // جلب الـ FamilyMemberId
                            if (memberSnap.hasChild("Medicines")) {
                                for (DataSnapshot famMedSnap : memberSnap.child("Medicines").getChildren()) {
                                    addMedicineToList(famMedSnap, ownerName, userId, familyMemberId);
                                }
                            }
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                pb.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                pb.setVisibility(View.GONE);
            }
        });
    }

    private void addMedicineToList(DataSnapshot medSnap, String owner, String userId, String familyMemberId) {
        String id = medSnap.child("id").getValue(String.class);
        String name = medSnap.child("name").getValue(String.class);
        String prod = medSnap.child("productionDate").getValue(String.class);
        String exp = medSnap.child("expiryDate").getValue(String.class);

        if (name != null) {
            list.add(new AdminMedicine(id, name, prod, exp, owner, userId, familyMemberId));
        }
    }

    private DatabaseReference getMedicineReference(AdminMedicine med) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users").child(med.getUserId());
        if (med.getFamilyMemberId() != null && !med.getFamilyMemberId().isEmpty()) {
            ref = ref.child("FamilyMembers").child(med.getFamilyMemberId());
        }
        return ref.child("Medicines").child(med.getId());
    }

    private void showDeleteConfirmation(AdminMedicine medicine) {
        new AlertDialog.Builder(this)
                .setTitle("حذف الدواء")
                .setMessage("هل أنت متأكد أنك تريد حذف دواء: " + medicine.getName() + "؟")
                .setPositiveButton("حذف", (dialog, which) -> {
                    getMedicineReference(medicine).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(AdminMedicinesActivity.this, "تم الحذف بنجاح", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(AdminMedicinesActivity.this, "خطأ في الحذف: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void showEditDialog(AdminMedicine medicine) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_medicine, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etEditMedName);
        EditText etProd = dialogView.findViewById(R.id.etEditProdDate);
        EditText etExp = dialogView.findViewById(R.id.etEditExpDate);

        etName.setText(medicine.getName());
        etProd.setText(medicine.getProductionDate());
        etExp.setText(medicine.getExpiryDate());

        etProd.setOnClickListener(v -> showDatePicker(etProd, true));
        etExp.setOnClickListener(v -> showDatePicker(etExp, false));

        builder.setPositiveButton("تحديث", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newProd = etProd.getText().toString().trim();
            String newExp = etExp.getText().toString().trim();

            if (newName.isEmpty() || newProd.isEmpty() || newExp.isEmpty()) {
                Toast.makeText(this, "يجب ملء جميع البيانات", Toast.LENGTH_SHORT).show();
                return;
            }

            HashMap<String, Object> updates = new HashMap<>();
            updates.put("name", newName);
            updates.put("productionDate", newProd);
            updates.put("expiryDate", newExp);

            getMedicineReference(medicine).updateChildren(updates)
                    .addOnSuccessListener(aVoid -> Toast.makeText(AdminMedicinesActivity.this, "تم التحديث بنجاح", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(AdminMedicinesActivity.this, "فشل التحديث", Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("إلغاء", null);
        builder.show();
    }

    private void showDatePicker(EditText editText, boolean isProduction) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(Locale.US, "%02d/%02d/%d", selectedDay, (selectedMonth + 1), selectedYear);
                    editText.setText(formattedDate);
                },
                year, month, day);

        if (isProduction) {
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        } else {
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        }

        datePickerDialog.show();
    }
}