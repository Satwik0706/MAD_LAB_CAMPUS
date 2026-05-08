package com.sharanya.bms_college_project;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;
import android.widget.RelativeLayout;
import androidx.core.content.ContextCompat;

public class CafeMenuSheet extends BottomSheetDialogFragment {

    private String cafeName;

    public static CafeMenuSheet newInstance(String cafeName) {
        CafeMenuSheet fragment = new CafeMenuSheet();
        Bundle args = new Bundle();
        args.putString("cafe_name", cafeName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cafeName = getArguments().getString("cafe_name");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_cafe_menu, container, false);

        TextView tvTitle = view.findViewById(R.id.tvCafeTitle);
        TextView tvSubtitle = view.findViewById(R.id.tvCafeSubtitle);
        LinearLayout itemsContainer = view.findViewById(R.id.menuItemsContainer);
        View btnClose = view.findViewById(R.id.btnCloseMenu);

        tvTitle.setText(cafeName);
        btnClose.setOnClickListener(v -> dismiss());

        setupMenu(itemsContainer, tvSubtitle);

        return view;
    }

    private void setupMenu(LinearLayout container, TextView subtitle) {
        if (cafeName.contains("SRS")) {
            subtitle.setText("Fresh Puffs & Cool Drinks");
            addMenuItem(container, "Veg Puff", "₹25");
            addMenuItem(container, "Egg Puff", "₹25");
            addMenuItem(container, "Paneer Puff", "₹30");
            addMenuItem(container, "Cold Coffee", "₹50");
            addMenuItem(container, "Fruit Juice", "₹40");
            addMenuItem(container, "Iced Tea", "₹35");
            addMenuItem(container, "Samosa", "₹15");
            addMenuItem(container, "Lemonade", "₹20");
            addMenuItem(container,"Coffee","₹30");
        } else if (cafeName.contains("Vidhyarthi")) {
            subtitle.setText("Traditional South, North & Chinese");
            addMenuItem(container, "Masala Dosa", "₹60");
            addMenuItem(container, "Idli Vada", "₹45");
            addMenuItem(container, "Veg Biryani", "₹90");
            addMenuItem(container, "Paneer Butter Masala", "₹120");
            addMenuItem(container, "Veg Noodles", "₹80");
            addMenuItem(container, "Gobi Manchurian", "₹70");
            addMenuItem(container, "Roti with Curry", "₹50");
            addMenuItem(container, "Jeera Rice", "₹80");
            addMenuItem(container, "Curd Rice", "₹40");
            addMenuItem(container, "Fried Rice", "₹85");
        } else if (cafeName.contains("Library")) {
            subtitle.setText("Quick Juices & Healthy Snacks");
            addMenuItem(container, "Orange Juice", "₹50");
            addMenuItem(container, "Watermelon Juice", "₹40");
            addMenuItem(container, "Biscuits Packet", "₹20");
            addMenuItem(container, "Energy Drink", "₹60");
            addMenuItem(container, "Banana Cake", "₹30");
            addMenuItem(container, "Veg Sandwich", "₹45");
            addMenuItem(container, "Corn Salad", "₹40");
            addMenuItem(container, "Apple Juice", "₹50");
        } else {
            subtitle.setText("Hot Coffee & Crispy Snacks");
            addMenuItem(container, "Filter Coffee", "₹20");
            addMenuItem(container, "Tea", "₹15");
            addMenuItem(container, "Aloo Puff", "₹20");
            addMenuItem(container, "Mushroom Puff", "₹30");
            addMenuItem(container, "Badam Milk", "₹40");
            addMenuItem(container, "Bread Omelette", "₹45");
            addMenuItem(container, "Potato Chips", "₹20");
            addMenuItem(container, "Mango Lassi", "₹50");
        }
    }

    private void addMenuItem(LinearLayout container, String name, String price) {
        if (getContext() == null) return;

        MaterialCardView card = new MaterialCardView(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);
        card.setRadius(24);
        card.setCardElevation(0);
        card.setStrokeWidth(2);
        card.setStrokeColor(ContextCompat.getColor(getContext(), android.R.color.darker_gray));

        RelativeLayout rl = new RelativeLayout(getContext());
        rl.setPadding(32, 32, 32, 32);

        TextView tvName = new TextView(getContext());
        tvName.setText(name);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setTextColor(ContextCompat.getColor(getContext(), android.R.color.black));

        TextView tvPrice = new TextView(getContext());
        tvPrice.setText(price);
        RelativeLayout.LayoutParams priceParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        priceParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        tvPrice.setLayoutParams(priceParams);
        tvPrice.setTextColor(ContextCompat.getColor(getContext(), android.R.color.holo_orange_dark));

        rl.addView(tvName);
        rl.addView(tvPrice);
        card.addView(rl);
        container.addView(card);
    }
}