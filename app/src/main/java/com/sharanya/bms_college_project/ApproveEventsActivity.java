package com.sharanya.bms_college_project;

import android.content.Context;
import android.database.Cursor;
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

public class ApproveEventsActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ListView lvPending;
    private ArrayList<EventModel> pendingList;
    private PendingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.admin_approve_events);

        dbHelper = new DBHelper(this);
        lvPending = findViewById(R.id.lvPendingEvents);
        
        loadPendingEvents();
    }

    private void loadPendingEvents() {
        pendingList = new ArrayList<>();
        Cursor cursor = dbHelper.getPendingEvents();
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                EventModel event = new EventModel();
                event.id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_ID));
                event.title = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_TITLE));
                event.club = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_CLUB));
                event.startDate = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_START));
                event.endDate = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_END));
                event.fees = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EVENT_FEES));
                pendingList.add(event);
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new PendingAdapter(this, pendingList);
        lvPending.setAdapter(adapter);
        
        if (pendingList.isEmpty()) {
            Toast.makeText(this, "No pending events", Toast.LENGTH_SHORT).show();
        }
    }

    static class EventModel {
        int id;
        String title, club, startDate, endDate, fees;
    }

    class PendingAdapter extends BaseAdapter {
        Context context;
        ArrayList<EventModel> list;

        PendingAdapter(Context context, ArrayList<EventModel> list) {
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
                convertView = LayoutInflater.from(context).inflate(R.layout.item_approve_event, parent, false);
            }
            
            EventModel event = list.get(position);
            TextView title = convertView.findViewById(R.id.tvApproveTitle);
            TextView club = convertView.findViewById(R.id.tvApproveClub);
            TextView details = convertView.findViewById(R.id.tvApproveDetails);
            MaterialButton btnApprove = convertView.findViewById(R.id.btnApprove);
            MaterialButton btnReject = convertView.findViewById(R.id.btnReject);
            
            title.setText(event.title);
            club.setText(event.club);
            details.setText("Date: " + event.startDate + " | Fees: ₹" + event.fees);
            
            btnApprove.setOnClickListener(v -> {
                dbHelper.updateEventStatus(event.id, 1); // 1 = Approved
                Toast.makeText(context, "Event Approved!", Toast.LENGTH_SHORT).show();
                loadPendingEvents();
            });

            btnReject.setOnClickListener(v -> {
                dbHelper.updateEventStatus(event.id, 2); // 2 = Rejected
                Toast.makeText(context, "Event Rejected", Toast.LENGTH_SHORT).show();
                loadPendingEvents();
            });
            
            return convertView;
        }
    }
}