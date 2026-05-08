package com.sharanya.bms_college_project;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class LostItemsActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private LinearLayout lostItemsContainer;
    private EditText etSearch;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lost_items_page);

        dbHelper = new DBHelper(this);
        lostItemsContainer = findViewById(R.id.lostItemsContainer);
        etSearch = findViewById(R.id.etSearchLost);

        // Check if user is admin (passed from AdminHome or Login)
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        // Professional Marquee Effect
        TextView tvMarquee = findViewById(R.id.tvMarqueeQuote);
        if (tvMarquee != null) {
            tvMarquee.setSelected(true);
        }

        // Search Functionality
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    loadLostItems(s.toString());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Cool Steam Animation
        View steam = findViewById(R.id.steam1);
        if (steam != null) {
            animateSteam(steam);
        }

        // Back Button
        MaterialButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Go back to home
                }
            });
        }

        loadLostItems();
    }

    private void animateSteam(View steam) {
        steam.animate()
                .alpha(0.2f)
                .translationY(-30f)
                .setDuration(2000)
                .withEndAction(() -> {
                    steam.setTranslationY(0f);
                    steam.setAlpha(0.6f);
                    animateSteam(steam);
                }).start();
    }

    private void loadLostItems() {
        loadLostItems("");
    }

    private void loadLostItems(String query) {
        lostItemsContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllLostItems();

        if (cursor != null && cursor.moveToFirst()) {
            int delay = 0;
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_LOST_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_LOST_NAME));
                String loc = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_LOST_LOC));
                String collect = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_LOST_COLLECT));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_LOST_DESC));

                if (query.isEmpty() || name.toLowerCase().contains(query.toLowerCase()) || loc.toLowerCase().contains(query.toLowerCase())) {
                    addLostItemCard(id, name, loc, collect, desc, delay);
                    delay += 100;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (lostItemsContainer.getChildCount() == 0) {
            showEmptyState();
        }
    }

    private void showEmptyState() {
        View emptyView = LayoutInflater.from(this).inflate(R.layout.item_lost_card, lostItemsContainer, false);
        TextView tvName = emptyView.findViewById(R.id.tvItemName);
        TextView tvLoc = emptyView.findViewById(R.id.tvFoundLoc);
        TextView tvDesc = emptyView.findViewById(R.id.tvDescription);
        MaterialButton btnClaim = emptyView.findViewById(R.id.btnClaim);

        tvName.setText("No Items Found");
        tvLoc.setText("Try searching for something else!");
        tvDesc.setText("Check back later or report a lost item at the office.");
        btnClaim.setVisibility(View.GONE);

        lostItemsContainer.addView(emptyView);
    }

    private void addLostItemCard(int id, String name, String loc, String collect, String desc, int delay) {
        MaterialCardView cardView = (MaterialCardView) LayoutInflater.from(this)
                .inflate(R.layout.item_lost_card, lostItemsContainer, false);

        TextView tvName = cardView.findViewById(R.id.tvItemName);
        TextView tvLoc = cardView.findViewById(R.id.tvFoundLoc);
        TextView tvDesc = cardView.findViewById(R.id.tvDescription);
        MaterialButton btnClaim = cardView.findViewById(R.id.btnClaim);
        MaterialButton btnDelete = cardView.findViewById(R.id.btnDelete);

        tvName.setText(name);
        tvLoc.setText("📍 Found at: " + loc);
        tvDesc.setText(desc);

        if (isAdmin) {
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> {
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle("Delete Item")
                        .setMessage("Are you sure you want to delete '" + name + "'?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dbHelper.deleteLostItem(id);
                            loadLostItems(etSearch.getText().toString());
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }

        btnClaim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(LostItemsActivity.this)
                        .setTitle("Claim Item: " + name)
                        .setMessage("To claim this item, please visit " + collect + " and provide identification.\n\nDescription: " + desc)
                        .setPositiveButton("I Understand", null)
                        .show();
            }
        });

        // Cool Animation Effect
        cardView.setAlpha(0f);
        cardView.setTranslationY(100f);
        lostItemsContainer.addView(cardView);

        cardView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(delay)
                .start();
    }
}