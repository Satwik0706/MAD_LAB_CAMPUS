package com.sharanya.bms_college_project;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class AdminHomeActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvPendingCount, tvLostCount;
    private LinearLayout activityContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_home_page);

        dbHelper = new DBHelper(this);
        tvPendingCount = findViewById(R.id.tvPendingEventsCount);
        tvLostCount = findViewById(R.id.tvTotalLostCount);
        activityContainer = findViewById(android.R.id.content).findViewWithTag("adminActivityContainer");
        // Re-finding by ID if tag fails
        if (activityContainer == null) activityContainer = findViewById(R.id.adminActivityContainer);

        MaterialButton btnApprove = findViewById(R.id.btnApproveEvents);
        MaterialButton btnReport = findViewById(R.id.btnGenerateReport);

        btnApprove.setOnClickListener(v -> startActivity(new Intent(this, ApproveEventsActivity.class)));
        
        btnReport.setOnClickListener(v -> generateWeeklyReport());


        findViewById(R.id.cardPendingEvents).setOnClickListener(v -> {
            startActivity(new Intent(this, ApproveEventsActivity.class));
        });

        findViewById(R.id.cardTotalLost).setOnClickListener(v -> {
            Intent intent = new Intent(this, LostItemsActivity.class);
            intent.putExtra("isAdmin", true);
            startActivity(intent);
        });

        syncAdminDashboard();
    }

    private void syncAdminDashboard() {
        // Sync Stats
        Cursor pending = dbHelper.getPendingEvents();
        tvPendingCount.setText(String.valueOf(pending.getCount()));
        pending.close();

        Cursor lost = dbHelper.getAllLostItems();
        tvLostCount.setText(String.valueOf(lost.getCount()));
        lost.close();

        // Sync Recent Activity
        if (activityContainer != null) {
            activityContainer.removeAllViews();
            
            // Add custom logs based on real DB data
            addActivityLog("• " + tvPendingCount.getText() + " events awaiting approval");
            addActivityLog("• " + tvLostCount.getText() + " active lost item records");
            addActivityLog("• System health: Operational ☕");
        }
    }

    private void addActivityLog(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#6F4E37"));
        tv.setPadding(0, 8, 0, 8);
        if (activityContainer != null) activityContainer.addView(tv);
    }

    private void generateWeeklyReport() {
        String report = "--- WEEKLY CAMPUS HUB REPORT ---\n" +
                "Total Events Managed: " + tvPendingCount.getText() + "\n" +
                "Lost Items Found: " + tvLostCount.getText() + "\n" +
                "Status: Successfully Synchronized\n" +
                "--------------------------------";
        
        Toast.makeText(this, "Report Generated! 📊 Check Logs.", Toast.LENGTH_LONG).show();
        System.out.println(report);
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncAdminDashboard();
    }
}