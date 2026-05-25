package com.smartmed;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddFamilyMemberActivity extends AppCompatActivity {

    private TextInputEditText etMemberName, etRelation;
    private Button btnSaveMember;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_family_member);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        etMemberName = findViewById(R.id.etMemberName);
        etRelation = findViewById(R.id.etRelation);
        btnSaveMember = findViewById(R.id.btnSaveMember);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        btnSaveMember.setOnClickListener(v -> saveFamilyMember());
    }

    private void saveFamilyMember() {
        String name = etMemberName.getText().toString().trim();
        String relation = etRelation.getText().toString().trim();

        if (name.isEmpty() || relation.isEmpty()) {
            Toast.makeText(this, "يرجى إدخال الاسم وصلة القرابة", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        DatabaseReference familyRef = mDatabase.child("Users").child(userId).child("FamilyMembers");
        String memberId = familyRef.push().getKey();

        if (memberId != null) {
            FamilyMember newMember = new FamilyMember(memberId, name, relation);

            btnSaveMember.setEnabled(false);
            btnSaveMember.setText("جاري الحفظ...");

            familyRef.child(memberId).setValue(newMember)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "تم إضافة فرد العائلة بنجاح!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "حدث خطأ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        btnSaveMember.setEnabled(true);
                        btnSaveMember.setText("حفظ البيانات");
                    });
        }
    }

}