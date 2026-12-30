package com.example.dersalimauygulamasi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    private LinearLayout adminRoot;
    private TextView tvAdminTitle, tvAdminDesc;
    private EditText etAdminCourseName, etAdminDocContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        android.widget.Button btnShowUsers = findViewById(R.id.btnShowUsers);
        android.widget.ListView lvAdminUsers = findViewById(R.id.lvAdminUsers);
        UserDatabaseHelper userDbHelper = new UserDatabaseHelper(this);

        btnShowUsers.setOnClickListener(v -> {
            if (lvAdminUsers.getVisibility() == android.view.View.GONE) {
                java.util.List<String> users = userDbHelper.getAllUsersInfo();

                android.widget.ArrayAdapter<String> userAdapter = new android.widget.ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_list_item_1,
                        users
                ) {
                    @Override
                    public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                        android.view.View view = super.getView(position, convertView, parent);
                        android.widget.TextView textView = view.findViewById(android.R.id.text1);
                        textView.setTextColor(android.graphics.Color.parseColor("#0F172A")); // Koyu okunaklı yazı
                        textView.setTextSize(15f);
                        textView.setPadding(24, 24, 24, 24);
                        textView.setLineSpacing(6f, 1.1f);
                        return view;
                    }
                };

                lvAdminUsers.setAdapter(userAdapter);
                lvAdminUsers.setVisibility(android.view.View.VISIBLE);
            } else {
                lvAdminUsers.setVisibility(android.view.View.GONE);
            }
        });

        adminRoot = findViewById(R.id.adminRoot);
        tvAdminTitle = findViewById(R.id.tvAdminTitle);
        tvAdminDesc = findViewById(R.id.tvAdminDesc);
        etAdminCourseName = findViewById(R.id.etAdminCourseName);
        etAdminDocContent = findViewById(R.id.etAdminDocContent);

        View track = findViewById(R.id.themeTrack);
        ImageView thumb = findViewById(R.id.themeThumb);
        ThemeManager.setupThemeSwitch(this, track, thumb, this::applyTheme);

        Button btnSave = findViewById(R.id.btnSaveAdminDoc);
        Button btnTest = findViewById(R.id.btnGoStudentView);

        btnSave.setOnClickListener(v -> {
            String course = etAdminCourseName.getText().toString().trim();
            String content = etAdminDocContent.getText().toString().trim();
            if (course.isEmpty() || content.length() < 30) {
                Toast.makeText(this, "Lütfen ders adı ve en az 30 karakterlik not girin.", Toast.LENGTH_SHORT).show();
                return;
            }
            getSharedPreferences("admin_docs", MODE_PRIVATE)
                    .edit()
                    .putString("default_course", course)
                    .putString("default_content", content)
                    .apply();
            Toast.makeText(this, "Doküman kaydedildi! Öğrenciler bu içerikten soru çözebilir.", Toast.LENGTH_LONG).show();
        });

        btnTest.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("USERNAME", "Admin (Önizleme)");
            startActivity(intent);
        });

        applyTheme();

    }

    private void applyTheme() {
        adminRoot.setBackgroundColor(ThemeManager.getBackgroundColor(this));
        tvAdminTitle.setTextColor(ThemeManager.getPrimaryTextColor(this));
        tvAdminDesc.setTextColor(ThemeManager.getSecondaryTextColor(this));
        etAdminCourseName.setBackgroundColor(ThemeManager.getCardColor(this));
        etAdminCourseName.setTextColor(ThemeManager.getPrimaryTextColor(this));
        etAdminDocContent.setBackgroundColor(ThemeManager.getCardColor(this));
        etAdminDocContent.setTextColor(ThemeManager.getPrimaryTextColor(this));
        android.widget.ListView lvAdminUsers = findViewById(R.id.lvAdminUsers);
        if (lvAdminUsers != null) {
            int bgColor = ThemeManager.getBackgroundColor(this);
            boolean isDark = android.graphics.Color.red(bgColor) < 128; // Koyu arka plan kontrolü
            if (isDark) {
                lvAdminUsers.setBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"));
            } else {
                lvAdminUsers.setBackgroundColor(android.graphics.Color.parseColor("#93C5FD")); // Belirgin mavi
            }
        }
    }
}