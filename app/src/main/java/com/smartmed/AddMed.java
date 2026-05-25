package com.smartmed;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddMed extends AppCompatActivity {

    private Button btnScanBarcode, btnSaveMedicine;
    // إضافة الحقل الجديد هنا
    private TextInputEditText etMedicineName, etProductionDate, etExpiryDate;

    FirebaseAuth auth;
    DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
            new ScanContract(),
            result -> {
                if (result.getContents() != null) {
                    String rawBarcode = result.getContents();
                    processScannedBarcode(rawBarcode);
                } else {
                    Toast.makeText(this, "تم إلغاء المسح", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_med);

        btnScanBarcode = findViewById(R.id.btnScanBarcode);
        btnSaveMedicine = findViewById(R.id.btnSaveMedicine);
        etMedicineName = findViewById(R.id.etMedicineName);
        etProductionDate = findViewById(R.id.etProductionDate); // ربط الحقل
        etExpiryDate = findViewById(R.id.etExpiryDate);

        auth = FirebaseAuth.getInstance();

        btnScanBarcode.setOnClickListener(v -> startBarcodeScan());

        // فتح تقويم الإنتاج
        etProductionDate.setOnClickListener(v -> showProductionDatePicker());

        // فتح تقويم الصلاحية
        etExpiryDate.setOnClickListener(v -> showExpiryDatePicker());

        btnSaveMedicine.setOnClickListener(v -> {
            String name = etMedicineName.getText().toString().trim();
            String prodDate = etProductionDate.getText().toString().trim();
            String expiry = etExpiryDate.getText().toString().trim();

            if (name.isEmpty() || prodDate.isEmpty() || expiry.isEmpty()) {
                Toast.makeText(this, "يرجى تعبئة جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "يجب تسجيل الدخول أولاً", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = auth.getCurrentUser().getUid();

            String familyMemberId = getIntent().getStringExtra("FAMILY_MEMBER_ID");

            DatabaseReference userMedicinesRef;

            if (familyMemberId != null && !familyMemberId.isEmpty()) {
                userMedicinesRef = mDatabase.child("Users").child(userId).child("FamilyMembers").child(familyMemberId).child("Medicines");
            } else {
                userMedicinesRef = mDatabase.child("Users").child(userId).child("Medicines");
            }

            String medicineId = userMedicinesRef.push().getKey();

            if (medicineId != null) {
                long currentTime = System.currentTimeMillis();
                Medicine newMedicine = new Medicine(medicineId, name, prodDate, expiry, currentTime);

                btnSaveMedicine.setEnabled(false);
                btnSaveMedicine.setText("جاري الحفظ...");

                userMedicinesRef.child(medicineId).setValue(newMedicine)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "تم إضافة الدواء بنجاح!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "حدث خطأ أثناء الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            btnSaveMedicine.setEnabled(true);
                            btnSaveMedicine.setText("حفظ وإضافة الدواء");
                        });
            }
        });
    }

    private void startBarcodeScan() {
        ScanOptions options = new ScanOptions();
        options.setPrompt("وجّه الكاميرا نحو باركود علبة الدواء");
        options.setBeepEnabled(true);
        options.setOrientationLocked(false);
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES);
        barcodeLauncher.launch(options);
    }

    private void processScannedBarcode(String barcode) {
        Pattern pattern = Pattern.compile("17(\\d{6})");
        Matcher matcher = pattern.matcher(barcode);

        if (matcher.find()) {
            String rawDate = matcher.group(1);

            if (rawDate != null && rawDate.length() == 6) {
                String year = "20" + rawDate.substring(0, 2);
                String month = rawDate.substring(2, 4);
                String day = rawDate.substring(4, 6);

                if (day.equals("00")) {
                    day = "01";
                }

                String formattedDate = day + "/" + month + "/" + year;

                etExpiryDate.setText(formattedDate);
                Toast.makeText(this, "تم استخراج تاريخ الصلاحية!", Toast.LENGTH_SHORT).show();

                etMedicineName.requestFocus();
            }
        } else {
            Toast.makeText(this, "لم يتم العثور على تاريخ الصلاحية في الكود", Toast.LENGTH_LONG).show();
        }
    }

    // تقويم تاريخ الإنتاج (يمنع اختيار تاريخ في المستقبل)
    private void showProductionDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(Locale.US, "%02d/%02d/%d", selectedDay, (selectedMonth + 1), selectedYear);
                    etProductionDate.setText(formattedDate);
                },
                year, month, day);

        // الحد الأقصى للتاريخ هو اليوم (لا يمكن الإنتاج في المستقبل)
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    // تقويم تاريخ الصلاحية (يمنع اختيار تاريخ في الماضي)
    private void showExpiryDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(Locale.US, "%02d/%02d/%d", selectedDay, (selectedMonth + 1), selectedYear);
                    etExpiryDate.setText(formattedDate);
                },
                year, month, day);

        // الحد الأدنى للتاريخ هو اليوم (لا يمكن إضافة دواء منتهي الصلاحية بالفعل)
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }
}