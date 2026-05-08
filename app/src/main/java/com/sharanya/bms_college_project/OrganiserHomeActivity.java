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

public class OrganiserHomeActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvLiveCount, tvVisitsCount;
    private LinearLayout eventsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.event_organiser_home_page);

        dbHelper = new DBHelper(this);
        tvLiveCount = findViewById(R.id.tvLiveEventsCount);
        tvVisitsCount = findViewById(R.id.tvTotalVisitsCount);
        eventsContainer = findViewById(R.id.organiserEventsContainer);

        MaterialButton btnAddEvent = findViewById(R.id.btnAddEvent);

        btnAddEvent.setOnClickListener(v -> startActivity(new Intent(this, AddEventActivity.class)));

        syncOrganiserDashboard();
    }

    private void syncOrganiserDashboard() {
        // Sync Live Events Count
        Cursor approved = dbHelper.getApprovedEvents();
        tvLiveCount.setText(String.valueOf(approved.getCount()));
        approved.close();

        // Sync Total Visits (Analytics)
        int totalVisits = dbHelper.getTotalViews();
        tvVisitsCount.setText(String.valueOf(totalVisits));

        // Sync Event Status List
        if (eventsContainer != null) {
            // Remove old dynamic views (keep title and divider)
            int childCount = eventsContainer.getChildCount();
            if (childCount > 2) {
                eventsContainer.removeViews(2, childCount - 2);
            }

            Cursor allEvents = dbHelper.getAllEvents();
            if (allEvents.moveToFirst()) {
                do {
                    String title = allEvents.getString(allEvents.getColumnIndexOrThrow(DBHelper.COL_EVENT_TITLE));
                    int status = allEvents.getInt(allEvents.getColumnIndexOrThrow(DBHelper.COL_EVENT_STATUS));
                    int views = allEvents.getInt(allEvents.getColumnIndexOrThrow(DBHelper.COL_EVENT_VIEWS));
                    
                    String statusText = (status == 0) ? "Pending" : (status == 1 ? "Approved" : "Rejected");
                    addEventStatusRow(title + " | " + statusText + " | " + views + " Visits");
                } while (allEvents.moveToNext());
            }
            allEvents.close();
        }
    }

    private void addEventStatusRow(String text) {
        TextView tv = new TextView(this);
        tv.setText("• " + text);
        tv.setTextColor(Color.parseColor("#6F4E37"));
        tv.setPadding(0, 8, 0, 8);
        if (eventsContainer != null) eventsContainer.addView(tv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncOrganiserDashboard();
    }
}