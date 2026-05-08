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

public class HomeActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private LinearLayout upcomingContainer;
    private TextView tvNoEvents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        upcomingContainer = findViewById(R.id.upcomingEventsContainer);
        tvNoEvents = findViewById(R.id.tvNoEvents);

        // Navigation Buttons
        findViewById(R.id.btnEvents).setOnClickListener(v -> startActivity(new Intent(this, EventsActivity.class)));
        findViewById(R.id.btnLost).setOnClickListener(v -> startActivity(new Intent(this, LostItemsActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v -> Toast.makeText(this, "☕ Campus Hub v1.0", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnViewAllEvents).setOnClickListener(v -> startActivity(new Intent(this, EventsActivity.class)));
        findViewById(R.id.btnLocator).setOnClickListener(v -> {
            startActivity(new Intent(this, CampusMapActivity.class));
        });

        setupClubCards();
        syncUpcomingEvents();
        animateEntrance();
    }

    private void animateEntrance() {
        View hero = findViewById(R.id.heroSection);
        View nav = findViewById(R.id.navButtonsContainer);
        View about = findViewById(R.id.aboutSection);
        View clubs = findViewById(R.id.clubsTitle);
        View locator = findViewById(R.id.cardLocator);

        View[] views = {nav, about, clubs, locator};
        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                views[i].setAlpha(0f);
                views[i].setTranslationY(50f);
                views[i].animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(600)
                        .setStartDelay(100 * (i + 1))
                        .start();
            }
        }
    }

    private void setupClubCards() {
        findViewById(R.id.cardTech).setOnClickListener(v -> openFilteredEvents("Tech Club"));
        findViewById(R.id.cardArt).setOnClickListener(v -> openFilteredEvents("Art Club"));
        findViewById(R.id.cardMusic).setOnClickListener(v -> openFilteredEvents("Music Club"));
        findViewById(R.id.cardSports).setOnClickListener(v -> openFilteredEvents("Sports Related"));
    }

    private void openFilteredEvents(String filter) {
        Intent intent = new Intent(this, EventsActivity.class);
        intent.putExtra("FILTER_TYPE", filter);
        startActivity(intent);
    }

    private void syncUpcomingEvents() {
        if (upcomingContainer == null) return;

        // Clear existing dynamic views except the "No Events" message
        upcomingContainer.removeAllViews();
        
        Cursor cursor = dbHelper.getApprovedEvents(); // This also runs the auto-delete logic internally
        boolean hasEvents = false;

        if (cursor != null && cursor.moveToFirst()) {
            hasEvents = true;
            int count = 0;
            do {
                if (count >= 3) break; // Only show top 3 upcoming events on home

                String title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_TITLE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_START));
                
                addEventToBoard(title, date);
                count++;
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (hasEvents) {
            if (tvNoEvents != null) tvNoEvents.setVisibility(View.GONE);
        } else {
            if (tvNoEvents != null) {
                upcomingContainer.addView(tvNoEvents);
                tvNoEvents.setVisibility(View.VISIBLE);
            }
        }
    }

    private void addEventToBoard(String title, String date) {
        TextView tv = new TextView(this);
        tv.setText("• " + title + " (" + date + ")");
        tv.setTextColor(Color.parseColor("#2C1B14"));
        tv.setTextSize(14);
        tv.setPadding(0, 8, 0, 8);
        upcomingContainer.addView(tv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncUpcomingEvents(); // Refresh when returning to home
    }
}