package com.smartmed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Login extends AppCompatActivity {

    EditText mail, password;
    FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mail = findViewById(R.id.Mail);
        password = findViewById(R.id.editText2);
        auth  = FirebaseAuth.getInstance();
    }


    public void SignIn(View view) {
        String emailStr = mail.getText().toString();
        String passStr = password.getText().toString();

        if (emailStr.equals("admin") && passStr.equals("123456")) {
            startActivity(new Intent(Login.this, HomeAdmin.class));
        } else {
            auth.signInWithEmailAndPassword(emailStr, passStr).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    String uid = auth.getCurrentUser().getUid();
                    // التشيك على حالة المستخدم في قاعدة البيانات
                    FirebaseDatabase.getInstance().getReference("Users").child(uid)
                            .addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    String status = snapshot.child("status").getValue(String.class);

                                    if (status != null && status.equals("deleted")) {
                                        auth.signOut(); // تسجيل خروج فوراً
                                        Toast.makeText(Login.this, "هذا الحساب محظور من قبل الإدمن", Toast.LENGTH_LONG).show();
                                    } else {
                                        startActivity(new Intent(Login.this, Home.class));
                                        finish();
                                    }
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {}
                            });
                }
            }).addOnFailureListener(e -> Toast.makeText(Login.this, e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    public void Reg(View view) {
        startActivity(new Intent(this, SignUp.class));
    }
}