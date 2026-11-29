package com.example.smarthome;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Кнопка "Назад"
        Button btnBack = findViewById(R.id.btnAboutBack);
        btnBack.setOnClickListener(v -> {
            Toast.makeText(this, "Возврат на главный экран", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}