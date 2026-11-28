package com.example.ict602_assignment_wanameeradianah;


import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.text.method.LinkMovementMethod;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    Button buttonBack;
    TextView textGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        setTitle("WattWise - About");

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        // Assign UI components
        buttonBack = findViewById(R.id.buttonBack);
        textGithub = findViewById(R.id.textGithub);

        // Enable clickable GitHub URL
        textGithub.setMovementMethod(
                LinkMovementMethod.getInstance());

        // Return to calculator
        buttonBack.setOnClickListener(v -> finish());
    }
}
