package com.sharanya.bms_college_project;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;

public class EventsActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ListView lvEvents;
    private ArrayList<EventModel> eventList;
    private String filterType = null;
    private View header;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.events_page);

        dbHelper = new DBHelper(this);
        lvEvents = findViewById(R.id.lvEvents);
        header = findViewById(R.id.eventsHeader);
        
        MaterialButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        filterType = getIntent().getStringExtra("FILTER_TYPE");

        loadApprovedEvents();
        startHeaderAnimation();
    }

    private void startHeaderAnimation() {
        if (header == null) return;

        int colorStart = Color.parseColor("#FF8C00");
        int colorEnd = Color.parseColor("#FFD700");

        ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), colorStart, colorEnd);
        colorAnim.setDuration(3000);
        colorAnim.setRepeatCount(ValueAnimator.INFINITE);
        colorAnim.setRepeatMode(ValueAnimator.REVERSE);
        
        colorAnim.addUpdateListener(animator -> {
            int color = (int) animator.getAnimatedValue();
            GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { color, Color.parseColor("#FFA500") }
            );
            header.setBackground(gd);
        });
        colorAnim.start();
    }

    private void loadApprovedEvents() {
        eventList = new ArrayList<>();
        Cursor cursor = dbHelper.getApprovedEvents();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                EventModel event = new EventModel();
                event.id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_ID));
                event.title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_TITLE));
                event.club = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_CLUB));
                event.startDate = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_START));
                event.endDate = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_END));
                event.fees = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_FEES));
                event.link = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_LINK));

                if (filterType == null || event.club.contains(filterType)) {
                    eventList.add(event);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (lvEvents != null) {
            lvEvents.setAdapter(new EventAdapter(this, eventList));
        }
        
        if (eventList.isEmpty()) {
            Toast.makeText(this, "No events found for this category", Toast.LENGTH_SHORT).show();
        }
    }

    static class EventModel {
        int id;
        String title, club, startDate, endDate, fees, link;
    }

    class EventAdapter extends BaseAdapter {
        Context context;
        ArrayList<EventModel> list;

        EventAdapter(Context context, ArrayList<EventModel> list) {
            this.context = context;
            this.list = list;
        }

        @Override
        public int getCount() { return list.size(); }
        @Override
        public Object getItem(int position) { return list.get(position); }
        @Override
        public long getItemId(int position) { return list.get(position).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
            }
            
            EventModel event = list.get(position);
            TextView title = convertView.findViewById(R.id.tvTitle);
            TextView club = convertView.findViewById(R.id.tvClub);
            TextView dates = convertView.findViewById(R.id.tvDates);
            TextView fees = convertView.findViewById(R.id.tvFees);
            MaterialButton btnRegister = convertView.findViewById(R.id.btnRegister);
            
            title.setText(event.title);
            club.setText(event.club);
            dates.setText(event.startDate + " - " + event.endDate);
            
            if (event.fees.equals("0") || event.fees.equalsIgnoreCase("free")) {
                fees.setText("FREE");
            } else {
                fees.setText("₹" + event.fees);
            }

            btnRegister.setOnClickListener(v -> {
                if (event.link != null && !event.link.isEmpty()) {
                    // INCREMENT VIEWS IN DB
                    dbHelper.incrementEventViews(event.id);

                    String url = event.link;
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No registration link provided", Toast.LENGTH_SHORT).show();
                }
            });
            
            return convertView;
        }
    }
}