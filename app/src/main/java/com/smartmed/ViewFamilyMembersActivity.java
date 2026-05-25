package com.smartmed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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

import java.util.ArrayList;
import java.util.List;

public class ViewFamilyMembersActivity extends AppCompatActivity {

    private RecyclerView rvFamilyMembers;
    private FamilyMemberAdapter adapter;
    private List<FamilyMember> familyList;
    private ProgressBar progressBar;
    private TextView tvEmptyState;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_family_members);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvFamilyMembers = findViewById(R.id.rvFamilyMembers);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        rvFamilyMembers.setLayoutManager(new LinearLayoutManager(this));
        familyList = new ArrayList<>();

        // إعداد الأداپتر وتمرير الـ Click Listener
        adapter = new FamilyMemberAdapter(familyList, member -> showOptionsDialog(member));
        rvFamilyMembers.setAdapter(adapter);

        loadFamilyMembers();
    }

    private void loadFamilyMembers() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        DatabaseReference familyRef = mDatabase.child("Users").child(userId).child("FamilyMembers");

        progressBar.setVisibility(View.VISIBLE);

        familyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                familyList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    FamilyMember member = data.getValue(FamilyMember.class);
                    if (member != null) {
                        familyList.add(member);
                    }
                }

                progressBar.setVisibility(View.GONE);
                adapter.notifyDataSetChanged();

                if (familyList.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ViewFamilyMembersActivity.this, "خطأ في جلب البيانات", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showOptionsDialog(FamilyMember member) {
        String[] options = {"إضافة دواء جديد", "استعراض الأدوية"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("إدارة أدوية: " + member.getName());
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                Intent intent = new Intent(ViewFamilyMembersActivity.this, AddMed.class);
                intent.putExtra("FAMILY_MEMBER_ID", member.getId());
                startActivity(intent);
            } else if (which == 1) {
                Intent intent = new Intent(ViewFamilyMembersActivity.this, ViewMedicines.class);
                intent.putExtra("FAMILY_MEMBER_ID", member.getId());
                startActivity(intent);
            }
        });
        builder.show();
    }
}