package com.sharanya.bms_college_project;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class CampusMapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_map);

        MaterialButton btnBack = findViewById(R.id.btnBackMap);
        btnBack.setOnClickListener(v -> finish());

        // Setup Interactive Buildings (Based on the exact Image layout)
        setupBuilding(R.id.building_srs_cafe, "SRS Cafe", true);
        setupBuilding(R.id.building_library_cafe, "Library Cafe", true);
        setupBuilding(R.id.building_coffee_kuteera, "Coffee Kuteera", true);
        setupBuilding(R.id.building_vk, "Vidhyarthi Khana", true); // Now has a menu
        
        setupBuilding(R.id.building_sports_ground, "Main Ground", false);
        setupBuilding(R.id.building_science_block, "Science Block", false);
        setupBuilding(R.id.building_pj_block, "PJ Block", false);
        setupBuilding(R.id.building_mech_block, "Mech Block", false);
        setupBuilding(R.id.building_pg_block, "PG Block", false);
        setupBuilding(R.id.building_sports_complex, "Sports Complex", false);
        setupBuilding(R.id.building_bms_academy, "BMS Academy", false);

        Toast.makeText(this, "Interactive Map Ready! Tap cafes for menu 📍", Toast.LENGTH_LONG).show();
    }

    private void setupBuilding(int id, String name, boolean isCafe) {
        View building = findViewById(id);
        if (building != null) {
            building.setOnClickListener(v -> {
                if (isCafe) {
                    CafeMenuSheet cafeMenu = CafeMenuSheet.newInstance(name);
                    cafeMenu.show(getSupportFragmentManager(), "CafeMenu");
                } else {
                    Toast.makeText(this, "Welcome to " + name + "! 🏢", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}