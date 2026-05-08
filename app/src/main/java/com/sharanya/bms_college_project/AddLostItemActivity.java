package com.sharanya.bms_college_project;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddLostItemActivity extends AppCompatActivity {

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_lost_item);

        dbHelper = new DBHelper(this);

        TextInputEditText etName = findViewById(R.id.etLostItemName);
        TextInputEditText etDesc = findViewById(R.id.etLostDescription);
        TextInputEditText etLoc = findViewById(R.id.etFoundLocation);
        TextInputEditText etCollect = findViewById(R.id.etCollectionPoint);
        
        MaterialButton btnSubmit = findViewById(R.id.btnSubmitLostItem);

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String desc = etDesc.getText().toString();
            String loc = etLoc.getText().toString();
            String collect = etCollect.getText().toString();

            if (name.isEmpty() || loc.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addLostItem(name, desc, loc, collect);
            if (success) {
                Toast.makeText(this, "Lost item posted successfully! 🔍", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to post item", Toast.LENGTH_SHORT).show();
            }
        });
    }
}