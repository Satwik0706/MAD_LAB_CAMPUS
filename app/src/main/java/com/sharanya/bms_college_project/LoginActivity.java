package com.sharanya.bms_college_project;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Random;

public class LoginActivity extends AppCompatActivity {

    private final String[] roles = {"Admin", "Event Host / Organiser", "Lost Item Manager"};
    private RelativeLayout animationLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        animationLayout = findViewById(R.id.animationLayout);
        if (animationLayout != null) {
            startCoffeeAnimations();
        }

        AutoCompleteTextView actvRole = findViewById(R.id.actvRole);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        View tvUserPortal = findViewById(R.id.tvUserPortal);

        // Setup Dropdown Adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles);
        if (actvRole != null) {
            actvRole.setAdapter(adapter);
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String selectedRole = actvRole != null ? actvRole.getText().toString() : "";
                String password = etPassword != null ? etPassword.getText().toString().trim() : "";

                if (selectedRole.isEmpty()) {
                    Toast.makeText(this, "Please select a portal", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (selectedRole.equals("Admin")) {
                    if (password.equals("123456")) {
                        startActivity(new Intent(LoginActivity.this, AdminHomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Invalid Admin Password", Toast.LENGTH_SHORT).show();
                    }
                } else if (selectedRole.equals("Event Host / Organiser")) {
                    if (password.equals("654321")) {
                        startActivity(new Intent(LoginActivity.this, OrganiserHomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Invalid Organiser Password", Toast.LENGTH_SHORT).show();
                    }
                } else if (selectedRole.equals("Lost Item Manager")) {
                    if (password.equals("123321")) {
                        startActivity(new Intent(LoginActivity.this, LostManagerHomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Invalid Lost Manager Password", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (tvUserPortal != null) {
            tvUserPortal.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, HomeActivity.class)));
        }

        // Animate Logo
        View logo = findViewById(R.id.logoIcon);
        if (logo != null) {
            ObjectAnimator logoAnim = ObjectAnimator.ofFloat(logo, "translationY", -20f, 20f);
            logoAnim.setDuration(2000);
            logoAnim.setRepeatMode(ValueAnimator.REVERSE);
            logoAnim.setRepeatCount(ValueAnimator.INFINITE);
            logoAnim.start();
        }
    }

    private void startCoffeeAnimations() {
        String[] floatingElements = {"☕", "📚", "🎓", "🏀", "🎨", "🎵", "🔍"};
        Random random = new Random();
        int width = getResources().getDisplayMetrics().widthPixels;
        int height = getResources().getDisplayMetrics().heightPixels;

        for (int i = 0; i < 15; i++) {
            TextView tv = new TextView(this);
            tv.setText(floatingElements[random.nextInt(floatingElements.length)]);
            tv.setTextSize(random.nextInt(20) + 20);
            
            int startX = random.nextInt(width > 0 ? width : 1000);
            int startY = height + 100;
            
            animationLayout.addView(tv);
            tv.setX(startX);
            tv.setY(startY);

            long duration = 5000 + random.nextInt(10000);
            ObjectAnimator anim = ObjectAnimator.ofFloat(tv, "translationY", startY, -200f);
            anim.setDuration(duration);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setStartDelay(random.nextInt(5000));
            anim.start();

            // Horizontal drift
            ObjectAnimator drift = ObjectAnimator.ofFloat(tv, "translationX", startX, startX + (random.nextBoolean() ? 100 : -100));
            drift.setDuration(duration / 2);
            drift.setRepeatMode(ValueAnimator.REVERSE);
            drift.setRepeatCount(ValueAnimator.INFINITE);
            drift.start();
        }
    }
}