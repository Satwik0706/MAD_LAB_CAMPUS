package com.sharanya.bms_college_project;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EnquiryActivity extends AppCompatActivity {

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.enquiry_page);

        dbHelper = new DBHelper(this);

        TextInputEditText etName = findViewById(R.id.etItemName);
        TextInputEditText etCat = findViewById(R.id.etCategory);
        TextInputEditText etDesc = findViewById(R.id.etDescription);
        TextInputEditText etContact = findViewById(R.id.etContact);
        MaterialButton btnSubmit = findViewById(R.id.btnSubmitEnquiry);

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String cat = etCat.getText().toString();
            String desc = etDesc.getText().toString();
            String contact = etContact.getText().toString();

            if (name.isEmpty() || contact.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addEnquiry(name, cat, desc, contact);
            if (success) {
                Toast.makeText(this, "Enquiry Submitted Successfully! ☕", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to submit enquiry", Toast.LENGTH_SHORT).show();
            }
        });
    }
}