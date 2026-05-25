package com.smartmed;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {

    private RecyclerView rvAdminUsers;
    private ProgressBar progressBar;
    private TextView tvTotalUsers;

    private DatabaseReference mDatabase;
    private List<AdminUser> usersList;
    private AdminUserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        rvAdminUsers = findViewById(R.id.rvAdminUsers);
        progressBar = findViewById(R.id.progressBar);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);

        mDatabase = FirebaseDatabase.getInstance().getReference().child("Users");

        rvAdminUsers.setLayoutManager(new LinearLayoutManager(this));
        usersList = new ArrayList<>();
        adapter = new AdminUserAdapter(usersList, new AdminUserAdapter.OnUserClickListener() {
            @Override
            public void onEditClick(AdminUser user) {
                showUpdateDialog(user);

            }

            @Override
            public void onDeleteClick(AdminUser user) {
                mDatabase.child(user.getId()).child("status").setValue("deleted")
                        .addOnSuccessListener(aVoid -> Toast.makeText(AdminUsersActivity.this, "تم حظر المستخدم", Toast.LENGTH_SHORT).show());
            }
        });
        rvAdminUsers.setAdapter(adapter);

        loadAllUsers();
    }

    private void loadAllUsers() {
        progressBar.setVisibility(View.VISIBLE);

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                usersList.clear();

                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String uid = userSnapshot.getKey();

                    // استخراج الاسم والإيميل
                    String name = userSnapshot.child("FullName").getValue(String.class);
                    String email = userSnapshot.child("mail").getValue(String.class);

                    if (name == null || name.isEmpty()) {
                        name = "مستخدم بدون اسم";
                    }
                    if (email == null || email.isEmpty()) {
                        email = "البريد الإلكتروني غير متوفر";
                    }

                    if (uid != null) {
                        usersList.add(new AdminUser(uid, name, email));
                    }
                }

                progressBar.setVisibility(View.GONE);
                if (tvTotalUsers != null) {
                    tvTotalUsers.setText("إجمالي المستخدمين: " + usersList.size());
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminUsersActivity.this, "خطأ في جلب البيانات", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUpdateDialog(AdminUser user) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("تعديل بيانات المستخدم");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        input.setText(user.getName());
        builder.setView(input);

        builder.setPositiveButton("حفظ", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                updateUserInFirebase(user.getId(), newName);
            } else {
                Toast.makeText(this, "لا يمكن ترك الاسم فارغاً", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("إلغاء", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void updateUserInFirebase(String uid, String newName) {
        mDatabase.child(uid).child("FullName").setValue(newName)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AdminUsersActivity.this, "تم تحديث البيانات بنجاح", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminUsersActivity.this, "فشل التحديث: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}