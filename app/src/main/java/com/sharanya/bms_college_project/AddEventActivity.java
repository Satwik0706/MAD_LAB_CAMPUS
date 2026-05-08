package com.sharanya.bms_college_project;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AddEventActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_FRONT = 1;
    private static final int PICK_IMAGE_BACK = 2;
    private DBHelper dbHelper;

    private String selectedClubKind = "";
    private String frontPosterPath = "";
    private String backPosterPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        dbHelper = new DBHelper(this);

        TextInputEditText etTitle = findViewById(R.id.etEventTitle);
        AutoCompleteTextView spinnerClub = findViewById(R.id.spinnerClub);
        TextInputEditText etClubName = findViewById(R.id.etClubName);
        TextInputEditText etStart = findViewById(R.id.etStartDate);
        TextInputEditText etEnd = findViewById(R.id.etEndDate);
        TextInputEditText etFees = findViewById(R.id.etFees);
        TextInputEditText etLink = findViewById(R.id.etGoogleForm);
        
        MaterialButton btnFront = findViewById(R.id.btnUploadFront);
        MaterialButton btnBack = findViewById(R.id.btnUploadBack);
        MaterialButton btnSubmit = findViewById(R.id.btnSubmitEvent);

        // Setup Spinner
        String[] clubKinds = {"Tech Club", "Art Club", "Music Club", "Sports Related"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, clubKinds);
        spinnerClub.setAdapter(adapter);
        spinnerClub.setOnItemClickListener((parent, view, position, id) -> {
            selectedClubKind = (String) parent.getItemAtPosition(position);
        });

        // Setup Date Pickers
        etStart.setOnClickListener(v -> showDatePicker(etStart));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd));

        btnFront.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_FRONT);
        });

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE_BACK);
        });

        btnSubmit.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String club = selectedClubKind + (etClubName.getText().toString().isEmpty() ? "" : " - " + etClubName.getText().toString());
            String start = etStart.getText().toString();
            String end = etEnd.getText().toString();
            String fees = etFees.getText().toString();
            String link = etLink.getText().toString();

            if (title.isEmpty() || selectedClubKind.isEmpty() || start.isEmpty() || end.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addEvent(title, club, start, end, fees, link, frontPosterPath, backPosterPath);
            if (success) {
                Toast.makeText(this, "Event sent to Admin for approval! 🚀", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save event", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker(TextInputEditText editText) {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    editText.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1);
                }, year, month, day);
        datePickerDialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            if (requestCode == PICK_IMAGE_FRONT) {
                frontPosterPath = imageUri.toString();
                Toast.makeText(this, "Front Poster Selected!", Toast.LENGTH_SHORT).show();
            } else if (requestCode == PICK_IMAGE_BACK) {
                backPosterPath = imageUri.toString();
                Toast.makeText(this, "Back Poster Selected!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
