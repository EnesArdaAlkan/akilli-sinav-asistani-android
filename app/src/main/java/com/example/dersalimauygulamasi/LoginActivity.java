package com.example.dersalimauygulamasi;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private boolean isAdminSelected = false;
    private ScrollView loginScroll;
    private LinearLayout loginRoot, layoutStudentActions;
    private TextView tvLoginTitle, tvLoginSubtitle, tvAppBadge;
    private EditText etUsername, etEmail, etPassword;
    private Button btnRoleStudent, btnRoleAdmin;
    private UserDatabaseHelper userDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userDb = new UserDatabaseHelper(this);

        loginScroll = findViewById(R.id.loginScroll);
        loginRoot = findViewById(R.id.loginRoot);
        layoutStudentActions = findViewById(R.id.layoutStudentActions);
        tvLoginTitle = findViewById(R.id.tvLoginTitle);
        tvLoginSubtitle = findViewById(R.id.tvLoginSubtitle);
        tvAppBadge = findViewById(R.id.tvAppBadge);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnRoleStudent = findViewById(R.id.btnRoleStudent);
        btnRoleAdmin = findViewById(R.id.btnRoleAdmin);
        Button btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        TextView tvRegisterLink = findViewById(R.id.tvRegisterLink);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);

        View track = findViewById(R.id.themeTrack);
        ImageView thumb = findViewById(R.id.themeThumb);
        ThemeManager.setupThemeSwitch(this, track, thumb, this::applyTheme);

        btnRoleStudent.setOnClickListener(v -> {
            isAdminSelected = false;
            etUsername.setText("");
            etEmail.setText("");
            etPassword.setText("");
            etEmail.setVisibility(View.VISIBLE);
            layoutStudentActions.setVisibility(View.VISIBLE);
            updateRoleButtons();
        });

        btnRoleAdmin.setOnClickListener(v -> {
            isAdminSelected = true;
            etUsername.setText("");
            etEmail.setText("");
            etPassword.setText("");
            etEmail.setVisibility(View.GONE);
            layoutStudentActions.setVisibility(View.GONE);
            updateRoleButtons();
        });

        tvRegisterLink.setOnClickListener(v -> showRegisterDialog());
        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        btnLoginSubmit.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (isAdminSelected) {
                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Admin kullanıcı adı ve şifresi boş bırakılamaz!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (user.equals("admin") && pass.equals("admin123")) {
                    startActivity(new Intent(this, AdminActivity.class));
                } else {
                    Toast.makeText(this, "Hatalı Admin kullanıcı adı veya şifre!", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Kullanıcı adı, e-posta ve şifre zorunludur!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Lütfen geçerli bir e-posta adresi girin!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (userDb.checkUserLogin(user, email, pass)) {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("USERNAME", user);
                    intent.putExtra("EMAIL", email);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Kayıt bulunamadı veya bilgiler hatalı! Yeniyseniz 'Kayıt Ol' butonunu kullanın.", Toast.LENGTH_LONG).show();
                }
            }
        });

        updateRoleButtons();
        applyTheme();
    }

    private void showRegisterDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText etRegUser = new EditText(this);
        etRegUser.setHint("Kullanıcı Adı");

        EditText etRegEmail = new EditText(this);
        etRegEmail.setHint("E-Posta Adresi (Zorunlu)");
        etRegEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        EditText etRegPass = new EditText(this);
        etRegPass.setHint("Şifre Belirle");
        etRegPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        layout.addView(etRegUser);
        layout.addView(etRegEmail);
        layout.addView(etRegPass);

        new AlertDialog.Builder(this)
                .setTitle("Yeni Öğrenci Kaydı")
                .setView(layout)
                .setPositiveButton("Kayıt Ol", (dialog, which) -> {
                    String u = etRegUser.getText().toString().trim();
                    String e = etRegEmail.getText().toString().trim();
                    String p = etRegPass.getText().toString().trim();

                    if (u.isEmpty() || e.isEmpty() || p.isEmpty()) {
                        Toast.makeText(this, "Tüm alanların doldurulması zorunludur!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                        Toast.makeText(this, "Geçersiz e-posta adresi!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (userDb.registerUser(u, e, p)) {
                        Toast.makeText(this, "Kayıt başarılı! Şimdi bilgilerinizi girerek giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Bu kullanıcı adı zaten alınmış!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    private void showForgotPasswordDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText etCheckUser = new EditText(this);
        etCheckUser.setHint("Kayıtlı Kullanıcı Adınız");

        EditText etCheckEmail = new EditText(this);
        etCheckEmail.setHint("Kayıtlı E-Posta Adresiniz");
        etCheckEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        EditText etNewPass = new EditText(this);
        etNewPass.setHint("Yeni Şifreniz");
        etNewPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        layout.addView(etCheckUser);
        layout.addView(etCheckEmail);
        layout.addView(etNewPass);

        new AlertDialog.Builder(this)
                .setTitle("Şifre Sıfırlama")
                .setMessage("Hesabınızı doğrulamak için kullanıcı adınızı ve e-postanızı girin:")
                .setView(layout)
                .setPositiveButton("Şifreyi Güncelle", (dialog, which) -> {
                    String u = etCheckUser.getText().toString().trim();
                    String e = etCheckEmail.getText().toString().trim();
                    String np = etNewPass.getText().toString().trim();

                    if (u.isEmpty() || e.isEmpty() || np.isEmpty()) {
                        Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (userDb.resetPassword(u, e, np)) {
                        Toast.makeText(this, "Şifreniz başarıyla değiştirildi! Yeni şifrenizle giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Kullanıcı adı ve e-posta eşleşmedi!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    private void updateRoleButtons() {
        if (isAdminSelected) {
            btnRoleAdmin.setBackgroundColor(Color.parseColor("#3B82F6"));
            btnRoleAdmin.setTextColor(Color.WHITE);
            btnRoleStudent.setBackgroundColor(ThemeManager.getCardColor(this));
            btnRoleStudent.setTextColor(ThemeManager.getSecondaryTextColor(this));
        } else {
            btnRoleStudent.setBackgroundColor(Color.parseColor("#3B82F6"));
            btnRoleStudent.setTextColor(Color.WHITE);
            btnRoleAdmin.setBackgroundColor(ThemeManager.getCardColor(this));
            btnRoleAdmin.setTextColor(ThemeManager.getSecondaryTextColor(this));
        }
    }

    private void applyTheme() {
        int bg = ThemeManager.getBackgroundColor(this);
        int card = ThemeManager.getCardColor(this);
        int text = ThemeManager.getPrimaryTextColor(this);

        loginScroll.setBackgroundColor(bg);
        loginRoot.setBackgroundColor(bg);
        tvLoginTitle.setTextColor(text);
        tvLoginSubtitle.setTextColor(ThemeManager.getSecondaryTextColor(this));
        tvAppBadge.setTextColor(ThemeManager.getSecondaryTextColor(this));

        etUsername.setBackgroundColor(card);
        etUsername.setTextColor(text);
        etEmail.setBackgroundColor(card);
        etEmail.setTextColor(text);
        etPassword.setBackgroundColor(card);
        etPassword.setTextColor(text);
        updateRoleButtons();
    }
}