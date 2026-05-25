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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class SignUp extends AppCompatActivity {


    EditText FullName,mail,Password;
    FirebaseAuth auth;
    DatabaseReference mData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FullName = findViewById(R.id.FullName);
        mail = findViewById(R.id.Mail);
        Password = findViewById(R.id.editText2);

        auth = FirebaseAuth.getInstance();

    }

    public void Register(View view) {

        if (!mail.getText().toString().isEmpty()|| !Password.getText().toString().isEmpty()) {
            auth.createUserWithEmailAndPassword(mail.getText().toString(), Password.getText().toString())
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if (task.isSuccessful())
                    {
                        mData = FirebaseDatabase.getInstance().getReference()
                                .child("Users").child(task.getResult().getUser().getUid());

                        HashMap<String, String> map = new HashMap<>();
                        map.put("FullName", FullName.getText().toString());
                        map.put("mail", mail.getText().toString());
                        mData.setValue(map);
                        Toast.makeText(SignUp.this, "تم انشاء الحساب بنجاح", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(getApplicationContext(), Login.class));
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {

                }
            });
        }else {
            Toast.makeText(this, "من فضلك ادخل جميع الحقول الالزامية", Toast.LENGTH_SHORT).show();
        }

    }
}