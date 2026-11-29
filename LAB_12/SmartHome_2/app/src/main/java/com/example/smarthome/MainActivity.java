package com.example.smarthome;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView tvHint;
    private ActivityResultLauncher<Intent> brightnessLauncher;

    //===
    private void showResetDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Сбросить настройки?")
                .setMessage("Яркость и температура будут возвращены к значениям по умолчанию (70% и 22°C).")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Да, сбросить", (dialog, which) -> {
                    // Сброс в SQLite
                    DatabaseHelper dbHelper = new DatabaseHelper(MainActivity.this);
                    dbHelper.resetSettings();

                    // Обновляем подсказку на экране
                    int defBrightness  = dbHelper.getBrightness();
                    int defTemperature = dbHelper.getTemperature();
                    tvHint.setText("Яркость: " + defBrightness + "%   ·   Температура: "
                            + defTemperature + "°C");

                    Toast.makeText(MainActivity.this,
                            "Настройки сброшены", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", (dialog, which) -> {
                    Toast.makeText(MainActivity.this,
                            "Сброс отменён", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .show();
    }
    //===
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Имя пользователя из Intent ---
        String userName = getIntent().getStringExtra("USER_NAME");

        TextView tvScreenTitle = findViewById(R.id.tvScreenTitle);
        TextView tvDeviceStatus = findViewById(R.id.tvDeviceStatus);
        tvHint = findViewById(R.id.tvHint);

        if (userName != null && !userName.isEmpty()) {
            tvScreenTitle.setText("Привет, " + userName + "!");
            tvDeviceStatus.setText("Подключено · Гостиная · " + userName);
        }

        // --- Последние значения из БД ---
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        int savedBrightness = dbHelper.getBrightness();
        int savedTemperature = dbHelper.getTemperature();
        tvHint.setText("Яркость: " + savedBrightness + "%   ·   Температура: " + savedTemperature + "°C");

        // --- Toolbar + Drawer ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SmartHome");
        }

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        // Кнопка "гамбургер" в Toolbar
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                android.R.string.ok, android.R.string.cancel);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // --- Пункты меню ---
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                Toast.makeText(this, "Главная", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_brightness) {
                Toast.makeText(this, "Настройка яркости", Toast.LENGTH_SHORT).show();
                brightnessLauncher.launch(new Intent(MainActivity.this, BrightnessActivity.class));
            } else if (id == R.id.nav_about) {
                Toast.makeText(this, "О приложении", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // --- Лаунчер для BrightnessActivity ---
        brightnessLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        int brightness = data.getIntExtra("BRIGHTNESS", 70);
                        int temperature = data.getIntExtra("TEMPERATURE", 22);
                        tvHint.setText("Яркость: " + brightness + "%   ·   Температура: "
                                + temperature + "°C");
                    }
                });

        // --- Кнопки на главном экране ---
        Button btnBrightness = findViewById(R.id.btnBrightness);
        btnBrightness.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем настройки яркости", Toast.LENGTH_SHORT).show();
            brightnessLauncher.launch(new Intent(MainActivity.this, BrightnessActivity.class));
        });

        Button btnSchedule = findViewById(R.id.btnSchedule);
        btnSchedule.setOnClickListener(v -> {
            Toast.makeText(this, "Открываем расписание", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, ScheduleActivity.class));
        });

        Button btnReset = findViewById(R.id.btnReset);
        btnReset.setOnClickListener(v -> showResetDialog());

        // Закрытие меню кнопкой "Назад"
        //@Override
       /* public void onBackPressed () {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                super.onBackPressed();
            }
        }*/

    }
};