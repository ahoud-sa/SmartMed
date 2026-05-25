package com.smartmed;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Home extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


    }

    public void add(View view) {
        startActivity(new Intent(this, AddMed.class));
    }

    public void viewMed(View view) {
        startActivity(new Intent(this, ViewMedicines.class));
    }

    public void viewFamily(View view) {
        startActivity(new Intent(this, ViewFamilyMembersActivity.class));
    }

    public void addFamily(View view) {
        startActivity(new Intent(this, AddFamilyMemberActivity.class));
    }

    public void viewExpired(View view) {
        startActivity(new Intent(this, ExpiredMedicines.class));

    }

    public void viewProfile(View view) {
        startActivity(new Intent(this, ProfileActivity.class));

    }
}