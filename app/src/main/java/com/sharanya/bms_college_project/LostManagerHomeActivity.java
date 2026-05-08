package com.sharanya.bms_college_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class LostManagerHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_home_page);

        // UI Setup for Lost Manager
        MaterialButton btnPostItem = findViewById(R.id.btnApproveEvents);
        btnPostItem.setText("🔍 Post Lost Item");
        
        MaterialButton btnEnquiries = findViewById(R.id.btnGenerateReport);
        btnEnquiries.setText("📧 View Enquiries");

        btnPostItem.setOnClickListener(v -> startActivity(new Intent(this, AddLostItemActivity.class)));
        
        btnEnquiries.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Student Enquiries...", Toast.LENGTH_SHORT).show();
            // Redirect to a list of enquiries if needed
        });

        findViewById(R.id.cardTotalLost).setOnClickListener(v -> {
            Intent intent = new Intent(this, LostItemsActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });
    }
}