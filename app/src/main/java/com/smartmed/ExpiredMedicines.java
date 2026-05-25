package com.smartmed;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpiredMedicines extends AppCompatActivity {

    private RecyclerView rvExpiredMedicines;
    private MedicineAdapter adapter;
    private List<Medicine> expiredList;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_expired_medicines);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        rvExpiredMedicines = findViewById(R.id.rvExpiredMedicines);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvExpiredMedicines.setLayoutManager(new LinearLayoutManager(this));
        expiredList = new ArrayList<>();
        adapter = new MedicineAdapter(expiredList, medicine -> {
            Toast.makeText(this, "لا يمكنك تحديد وقت تنبيه لدواء منتهي الصلاحية", Toast.LENGTH_SHORT).show();
        });
        rvExpiredMedicines.setAdapter(adapter);

        loadAllExpiredMedicines();
    }

    private void loadAllExpiredMedicines() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference userRootRef = mDatabase.child("Users").child(userId);

        progressBar.setVisibility(View.VISIBLE);

        userRootRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                expiredList.clear();

                if (snapshot.hasChild("Medicines")) {
                    for (DataSnapshot medData : snapshot.child("Medicines").getChildren()) {
                        Medicine med = medData.getValue(Medicine.class);
                        if (med != null && isExpired(med.getExpiryDate())) {
                            med.setName(med.getName() + " (خاص بك)");
                            expiredList.add(med);
                        }
                    }
                }

                if (snapshot.hasChild("FamilyMembers")) {
                    for (DataSnapshot familyMember : snapshot.child("FamilyMembers").getChildren()) {
                        String memberName = familyMember.child("name").getValue(String.class);

                        if (familyMember.hasChild("Medicines")) {
                            for (DataSnapshot medData : familyMember.child("Medicines").getChildren()) {
                                Medicine med = medData.getValue(Medicine.class);
                                if (med != null && isExpired(med.getExpiryDate())) {
                                    med.setName(med.getName() + " (" + memberName + ")");
                                    expiredList.add(med);
                                }
                            }
                        }
                    }
                }

                progressBar.setVisibility(View.GONE);
                adapter.notifyDataSetChanged();

                if (expiredList.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ExpiredMedicines.this, "حدث خطأ في جلب البيانات", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isExpired(String dateString) {
        if (dateString == null || dateString.isEmpty()) return false;

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        try {
            Date expiryDate = sdf.parse(dateString);
            Date today = new Date();

            return expiryDate != null && expiryDate.before(today);

        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }
}