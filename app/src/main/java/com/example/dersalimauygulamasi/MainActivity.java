package com.example.dersalimauygulamasi;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Random;
import android.content.SharedPreferences;
import android.widget.ImageView;
import android.widget.ScrollView;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_MAIN_FILE = 2001;

    private final String[] courses = {
            "Savunma Algoritmaları",
            "Bilgi ve Ağ Güvenliği",
            "Web Uygulamaları Sunucu Saldırıları"
    };

    private final String[] courseNotes = {
            "Güvenlik Duvarı: Ağ trafiğini belirlenen güvenlik kurallarına göre denetleyen ve filtreleyen sistemdir.\n" +
                    "IDS: Ağ üzerindeki şüpheli etkinlikleri ve saldırı girişimlerini tespit ederek yöneticiye uyarı üreten sistemdir.\n" +
                    "IPS: Tespit edilen saldırı trafiğini gerçek zamanlı olarak engelleyen aktif güvenlik mekanizmasıdır.\n" +
                    "SIEM: Farklı kaynaklardan toplanan güvenlik loglarını merkezi olarak analiz eden ve korelasyon kuran platformdur.",

            "Simetrik Şifreleme: Veriyi şifrelemek ve çözmek için aynı gizli anahtarın kullanıldığı kriptografik yöntemdir.\n" +
                    "Asimetrik Şifreleme: Açık anahtar ve özel anahtar olmak üzere iki farklı anahtar çifti kullanan güvenlik yapısıdır.\n" +
                    "TLS Protokolü: İstemci ile sunucu arasındaki veri iletişimini şifreleyerek gizlilik ve bütünlük sağlayan protokoldür.\n" +
                    "VPN: Genel ağlar üzerinden şifreli ve güvenli sanal tünel oluşturarak uzaktan erişim sağlayan teknolojidir.",

            "SQL Injection: Kullanıcı girdilerinin filtrelenmemesi sonucu veritabanında yetkisiz sorgu çalıştırılması açığıdır.\n" +
                    "XSS Zafiyeti: Zararlı JavaScript kodlarının güvenilir web sayfalarına enjekte edilerek tarayıcıda çalıştırılmasıdır.\n" +
                    "CSRF Saldırısı: Oturumu açık olan kullanıcının bilgisi dışında web uygulamasına yetkisiz istek gönderilmesidir.\n" +
                    "WAF: Web uygulamalarına gelen HTTP trafiğini inceleyerek uygulama katmanı saldırılarını engelleyen güvenlik duvarıdır."
    };

    private int currentCourseIndex = 0;
    private String selectedExamType = "Test";
    private String selectedSourceMode = "Ders Notu + Geçmiş Sorular";
    private String currentLevel = "Basit";
    private int currentQuestionIndex = 1;
    private int correctCount = 0;

    private String customNoteTitle = "";
    private String customNoteContent = "";
    private String customPastTitle = "";
    private String customPastContent = "";
    private boolean pickingNoteInMain = true;

    private String currentCorrectOption = "";
    private String currentExplanation = "";
    private String currentQuestionBody = "";
    private boolean isCurrentQuestionAnswered = false;

    private DrawerLayout drawerLayout;
    private ScrollView mainScrollView;
    private LinearLayout cardHeader, cardStepSource, cardStepLevel, cardStepQuestion;
    private TextView tvActiveCourse, tvWelcomeUser, tvFilesStatus, tvQuestionBox, tvAnswerFeedback;
    private TextView tvStep1Title, tvStep2Title, tvStep3Title;
    private TextView tvDrawerCourseTitle, tvDrawerNotesList, tvDrawerExamInfo;

    private Button btnOptionA, btnOptionB, btnOptionC, btnOptionD;
    private AiQuestionGenerator aiQuestionGenerator;
    private StudyDatabaseHelper dbHelper;
    private android.widget.ListView lvDrawerHistory;
    private java.util.List<StudyDatabaseHelper.StudySession> drawerSessions = new java.util.ArrayList<>();

    private final ActivityResultLauncher<Intent> secondaryActivityLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        int returnedCourseIndex = data.getIntExtra("courseIndex", currentCourseIndex);
                        if (returnedCourseIndex >= 0 && returnedCourseIndex < courses.length) {
                            currentCourseIndex = returnedCourseIndex;
                        }
                        String newType = data.getStringExtra("examType");
                        String newSource = data.getStringExtra("sourceMode");
                        String returnedCustomNote = data.getStringExtra("customNoteContent");
                        String returnedCustomPast = data.getStringExtra("customPastContent");
                        String returnedNoteTitle = data.getStringExtra("customNoteTitle");
                        String returnedPastTitle = data.getStringExtra("customPastTitle");

                        if (newType != null) selectedExamType = newType;
                        if (newSource != null) selectedSourceMode = newSource;
                        if (returnedCustomNote != null) {
                            customNoteContent = returnedCustomNote;
                            if (returnedNoteTitle != null && !returnedNoteTitle.isEmpty()) {
                                customNoteTitle = returnedNoteTitle;
                            }
                            if (!customNoteContent.isEmpty() && customNoteTitle.isEmpty()) {
                                customNoteTitle = "Özel Ders Notu";
                            }
                        }
                        if (returnedCustomPast != null) {
                            customPastContent = returnedCustomPast;
                            if (returnedPastTitle != null && !returnedPastTitle.isEmpty()) {
                                customPastTitle = returnedPastTitle;
                            }
                            if (!customPastContent.isEmpty() && customPastTitle.isEmpty()) {
                                customPastTitle = "Özel Çıkmış Sorular";
                            }
                        }

                        refreshFilesStatusText();
                        updateDrawerInfo();
                        updateQuestionDisplay();
                        saveCurrentProgressToDb();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        PDFBoxResourceLoader.init(getApplicationContext());

        aiQuestionGenerator = new AiQuestionGenerator();
        dbHelper = new StudyDatabaseHelper(this);

        drawerLayout = findViewById(R.id.drawerLayout);
        mainScrollView = findViewById(R.id.mainScrollView);
        cardHeader = findViewById(R.id.cardHeader);
        cardStepSource = findViewById(R.id.cardStepSource);
        cardStepLevel = findViewById(R.id.cardStepLevel);
        cardStepQuestion = findViewById(R.id.cardStepQuestion);

        tvActiveCourse = findViewById(R.id.tvActiveCourse);
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvFilesStatus = findViewById(R.id.tvFilesStatus);
        tvQuestionBox = findViewById(R.id.tvQuestionBox);
        tvAnswerFeedback = findViewById(R.id.tvAnswerFeedback);
        tvStep1Title = findViewById(R.id.tvStep1Title);
        tvStep2Title = findViewById(R.id.tvStep2Title);
        tvStep3Title = findViewById(R.id.tvStep3Title);
        tvDrawerCourseTitle = findViewById(R.id.tvDrawerCourseTitle);
        tvDrawerNotesList = findViewById(R.id.tvDrawerNotesList);
        tvDrawerExamInfo = findViewById(R.id.tvDrawerExamInfo);
        lvDrawerHistory = findViewById(R.id.lvDrawerHistory);

        String username = getIntent().getStringExtra("USERNAME");
        if (username != null && !username.isEmpty()) {
            tvWelcomeUser.setText("Hoş geldin, " + username);
        }

        // Gece / Gündüz Tema Butonu Kurulumu
        View track = findViewById(R.id.themeTrack);
        ImageView thumb = findViewById(R.id.themeThumb);
        ThemeManager.setupThemeSwitch(this, track, thumb, this::applyTheme);

        // Admin panelinden kaydedilen dokuman varsa otomatik yukle
        loadAdminDocumentIfExists();

        Button btnOpenDrawer = findViewById(R.id.btnOpenDrawer);
        Button btnRandomDocQuiz = findViewById(R.id.btnRandomDocQuiz);
        Button btnPickNotes = findViewById(R.id.btnPickNotes);
        Button btnPickExam = findViewById(R.id.btnPickExam);
        Button btnGoToExamSettings = findViewById(R.id.btnGoToExamSettings);
        Button btnBasic = findViewById(R.id.btnBasic);
        Button btnMedium = findViewById(R.id.btnMedium);
        Button btnHard = findViewById(R.id.btnHard);
        Button btnNextQuestion = findViewById(R.id.btnNextQuestion);

        btnOptionA = findViewById(R.id.btnOptionA);
        btnOptionB = findViewById(R.id.btnOptionB);
        btnOptionC = findViewById(R.id.btnOptionC);
        btnOptionD = findViewById(R.id.btnOptionD);

        Button btnDrawerNewStudy = findViewById(R.id.btnDrawerNewStudy);
        Button btnDrawerSwitchCourse = findViewById(R.id.btnDrawerSwitchCourse);
        Button btnDrawerOpenSettings = findViewById(R.id.btnDrawerOpenSettings);
        Button btnClearFiles = findViewById(R.id.btnClearFiles);
        Button btnDrawerLogout = findViewById(R.id.btnDrawerLogout);
        Button btnDrawerClose = findViewById(R.id.btnDrawerClose);

        // Hocanin istedigi: Rastgele bir dokumandan soru hazirla
        btnRandomDocQuiz.setOnClickListener(v -> {
            int randomIdx = new Random().nextInt(courses.length);
            currentCourseIndex = randomIdx;
            customNoteTitle = courses[randomIdx] + " (Hazır Doküman)";
            customNoteContent = courseNotes[randomIdx];
            customPastTitle = "";
            customPastContent = "";
            currentQuestionIndex = 1;
            correctCount = 0;
            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
            Toast.makeText(this, "Rastgele doküman seçildi: " + courses[randomIdx], Toast.LENGTH_SHORT).show();
        });

        btnClearFiles.setOnClickListener(v -> {
            customNoteTitle = "";
            customNoteContent = "";
            customPastTitle = "";
            customPastContent = "";
            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
            Toast.makeText(this, "Tüm dosyalar temizlendi.", Toast.LENGTH_SHORT).show();
        });

        btnDrawerLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        btnDrawerNewStudy.setOnClickListener(v -> {
            customNoteTitle = "";
            customNoteContent = "";
            customPastTitle = "";
            customPastContent = "";
            currentQuestionIndex = 1;
            correctCount = 0;
            currentLevel = "Basit";
            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
            drawerLayout.closeDrawer(GravityCompat.START);
            Toast.makeText(MainActivity.this, "Yeni çalışma oturumu başlatıldı", Toast.LENGTH_SHORT).show();
        });

        lvDrawerHistory.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= drawerSessions.size()) return;
            StudyDatabaseHelper.StudySession selected = drawerSessions.get(position);
            customNoteTitle = selected.noteTitle != null ? selected.noteTitle : "";
            customNoteContent = selected.noteContent != null ? selected.noteContent : "";
            customPastTitle = selected.pastTitle != null ? selected.pastTitle : "";
            customPastContent = selected.pastContent != null ? selected.pastContent : "";
            selectedSourceMode = selected.sourceMode != null ? selected.sourceMode : "Ders Notu + Geçmiş Sorular";
            selectedExamType = selected.examType != null ? selected.examType : "Test";
            currentLevel = selected.level != null ? selected.level : "Basit";
            currentQuestionIndex = selected.questionIndex > 0 ? selected.questionIndex : 1;
            correctCount = selected.correctCount;

            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
            drawerLayout.closeDrawer(GravityCompat.START);
        });

        refreshDrawerHistoryList();
        updateDrawerInfo();
        setOptionButtonsEnabled(false);
        applyTheme();

        btnOpenDrawer.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        btnDrawerSwitchCourse.setOnClickListener(v -> {
            currentCourseIndex = (currentCourseIndex + 1) % courses.length;
            customNoteTitle = courses[currentCourseIndex] + " (Hazır Doküman)";
            customNoteContent = courseNotes[currentCourseIndex];
            currentQuestionIndex = 1;
            correctCount = 0;
            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
        });

        btnDrawerOpenSettings.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            openSecondaryPage();
        });

        btnDrawerClose.setOnClickListener(v -> drawerLayout.closeDrawer(GravityCompat.START));
        btnPickNotes.setOnClickListener(v -> showMainSourcePickerDialog(true));
        btnPickExam.setOnClickListener(v -> showMainSourcePickerDialog(false));
        btnGoToExamSettings.setOnClickListener(v -> openSecondaryPage());

        btnBasic.setOnClickListener(v -> startLevel("Basit"));
        btnMedium.setOnClickListener(v -> startLevel("Orta"));
        btnHard.setOnClickListener(v -> startLevel("Zor"));

        btnOptionA.setOnClickListener(v -> checkUserAnswer("A"));
        btnOptionB.setOnClickListener(v -> checkUserAnswer("B"));
        btnOptionC.setOnClickListener(v -> checkUserAnswer("C"));
        btnOptionD.setOnClickListener(v -> checkUserAnswer("D"));

        btnNextQuestion.setOnClickListener(v -> {
            currentQuestionIndex = (currentQuestionIndex < 20) ? currentQuestionIndex + 1 : 1;
            updateQuestionDisplay();
            saveCurrentProgressToDb();
        });
    }

    private void loadAdminDocumentIfExists() {
        SharedPreferences prefs = getSharedPreferences("admin_docs", MODE_PRIVATE);
        String adminCourse = prefs.getString("default_course", "");
        String adminContent = prefs.getString("default_content", "");
        if (!adminCourse.isEmpty() && !adminContent.isEmpty()) {
            customNoteTitle = adminCourse + " (Admin Dokümanı)";
            customNoteContent = adminContent;
            refreshFilesStatusText();
        }
    }

    private void applyTheme() {
        int bgColor = ThemeManager.getBackgroundColor(this);
        int cardColor = ThemeManager.getCardColor(this);
        int primaryText = ThemeManager.getPrimaryTextColor(this);
        int secondaryText = ThemeManager.getSecondaryTextColor(this);

        drawerLayout.setBackgroundColor(bgColor);
        mainScrollView.setBackgroundColor(bgColor);

        cardHeader.setBackgroundColor(cardColor);
        cardStepSource.setBackgroundColor(cardColor);
        cardStepLevel.setBackgroundColor(cardColor);
        cardStepQuestion.setBackgroundColor(cardColor);

        tvActiveCourse.setTextColor(primaryText);
        tvStep1Title.setTextColor(secondaryText);
        tvStep2Title.setTextColor(secondaryText);
        tvStep3Title.setTextColor(secondaryText);

        tvFilesStatus.setBackgroundColor(bgColor);
        tvFilesStatus.setTextColor(primaryText);
        tvQuestionBox.setBackgroundColor(bgColor);
        tvQuestionBox.setTextColor(primaryText);
        tvAnswerFeedback.setBackgroundColor(bgColor);
        tvAnswerFeedback.setTextColor(secondaryText);

        if (!isCurrentQuestionAnswered) {
            resetOptionButtons();
        }
    }

    private void showMainSourcePickerDialog(final boolean isNote) {
        this.pickingNoteInMain = isNote;
        String title = isNote ? "Ders Notu Seç" : "Çıkmış Sınav Seç";
        String[] options = isNote
                ? new String[]{"Hazır Ders Notunu Ekle", "Kendi Notumu Yaz / Yapıştır", "Telefondan PDF / TXT Seç"}
                : new String[]{"Hazır Çıkmış Soruları Ekle", "Kendi Sorularımı Yaz", "Telefondan PDF / TXT Seç"};

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            if (isNote) {
                                customNoteTitle = courses[currentCourseIndex] + "_Notlar";
                                customNoteContent = courseNotes[currentCourseIndex];
                            } else {
                                customPastTitle = "Gecmis_Sinav_Sorulari";
                                customPastContent = courseNotes[currentCourseIndex];
                            }
                            refreshFilesStatusText();
                            updateDrawerInfo();
                            updateQuestionDisplay();
                        } else if (which == 1) {
                            showMainCustomTextDialog(isNote);
                        } else if (which == 2) {
                            openMainDocumentPicker();
                        }
                    }
                })
                .show();
    }

    private void openMainDocumentPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String[] mimeTypes = {"text/plain", "application/pdf"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(intent, REQUEST_CODE_PICK_MAIN_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_MAIN_FILE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String fileName = getFileNameFromUri(uri);
            String extractedText = readTextFromUri(uri);
            if (extractedText.isEmpty()) {
                extractedText = "Kullanıcı Dosyası: " + fileName;
            }
            if (pickingNoteInMain) {
                customNoteTitle = fileName;
                customNoteContent = extractedText;
            } else {
                customPastTitle = fileName;
                customPastContent = extractedText;
            }
            refreshFilesStatusText();
            updateDrawerInfo();
            updateQuestionDisplay();
            Toast.makeText(this, "Eklendi: " + fileName, Toast.LENGTH_SHORT).show();
        }
    }

    private void showMainCustomTextDialog(final boolean isNote) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, 0);

        final EditText etTitle = new EditText(this);
        etTitle.setHint(isNote ? "Not Başlığı" : "Kaynak Başlığı");
        final EditText etContent = new EditText(this);
        etContent.setHint("Kavram: Açıklama formatında içeriği yapıştırın...");
        etContent.setMinLines(4);

        layout.addView(etTitle);
        layout.addView(etContent);

        new AlertDialog.Builder(this)
                .setTitle(isNote ? "Ders Notu Ekle" : "Çıkmış Soru Ekle")
                .setView(layout)
                .setPositiveButton("Kaydet", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    if (content.isEmpty()) return;
                    if (isNote) {
                        customNoteTitle = title.isEmpty() ? "Kendi_Notlarim" : title;
                        customNoteContent = content;
                    } else {
                        customPastTitle = title.isEmpty() ? "Kendi_Cikmislarim" : title;
                        customPastContent = content;
                    }
                    refreshFilesStatusText();
                    updateDrawerInfo();
                    updateQuestionDisplay();
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    private void refreshFilesStatusText() {
        String noteDisplay = customNoteTitle.isEmpty() ? "Seçilmedi" : customNoteTitle;
        String pastDisplay = customPastTitle.isEmpty() ? "Seçilmedi" : customPastTitle;
        tvFilesStatus.setText("Ders Notu: " + noteDisplay + "\nÇıkmış Sınav: " + pastDisplay);
    }

    private String getEffectiveCourseTitle() {
        if (!customNoteTitle.isEmpty()) return customNoteTitle;
        if (!customPastTitle.isEmpty()) return customPastTitle;
        return courses[currentCourseIndex];
    }

    private String getFileNameFromUri(Uri uri) {
        String result = "Secilen_Dosya";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) result = cursor.getString(nameIndex);
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private String readTextFromUri(Uri uri) {
        String fileName = getFileNameFromUri(uri).toLowerCase();
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is == null) return "";
            if (fileName.endsWith(".pdf")) {
                PDDocument document = PDDocument.load(is);
                PDFTextStripper stripper = new PDFTextStripper();
                String pdfText = stripper.getText(document);
                document.close();
                return pdfText != null ? pdfText.trim() : "";
            } else {
                StringBuilder sb = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                String line;
                while ((line = reader.readLine()) != null) sb.append(line).append("\n");
                reader.close();
                return sb.toString().trim();
            }
        } catch (Exception e) {
            return "";
        }
    }

    private void checkUserAnswer(String selectedOption) {
        if (isCurrentQuestionAnswered || currentCorrectOption.isEmpty()) return;
        isCurrentQuestionAnswered = true;
        setOptionButtonsEnabled(false);

        boolean isCorrect = selectedOption.equalsIgnoreCase(currentCorrectOption);
        if (isCorrect) {
            correctCount++;
            highlightOptionButton(selectedOption, "#16A34A");
            tvAnswerFeedback.setTextColor(Color.parseColor("#22C55E"));
            tvAnswerFeedback.setText("Doğru cevap! (" + currentCorrectOption + ")\n" + currentExplanation);
        } else {
            highlightOptionButton(selectedOption, "#DC2626");
            highlightOptionButton(currentCorrectOption, "#16A34A");
            tvAnswerFeedback.setTextColor(Color.parseColor("#EF4444"));
            tvAnswerFeedback.setText("Yanlış! Seçimin: " + selectedOption +
                    " | Doğru: " + currentCorrectOption + "\n" + currentExplanation);
        }
        tvQuestionBox.setText(buildHeader() + "\n\n" + currentQuestionBody);
        saveCurrentProgressToDb();
    }

    private void resetOptionButtons() {
        boolean isNight = ThemeManager.isNightMode(this);
        int btnBg = isNight ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0");
        int btnTxt = isNight ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");

        Button[] btns = {btnOptionA, btnOptionB, btnOptionC, btnOptionD};
        for (Button b : btns) {
            b.setBackgroundTintList(ColorStateList.valueOf(btnBg));
            b.setTextColor(btnTxt);
        }
    }

    private void highlightOptionButton(String option, String hexColor) {
        int color = Color.parseColor(hexColor);
        Button target = null;
        if ("A".equalsIgnoreCase(option)) target = btnOptionA;
        else if ("B".equalsIgnoreCase(option)) target = btnOptionB;
        else if ("C".equalsIgnoreCase(option)) target = btnOptionC;
        else if ("D".equalsIgnoreCase(option)) target = btnOptionD;
        if (target != null) {
            target.setBackgroundTintList(ColorStateList.valueOf(color));
            target.setTextColor(Color.WHITE);
        }
    }

    private void setOptionButtonsEnabled(boolean enabled) {
        btnOptionA.setEnabled(enabled);
        btnOptionB.setEnabled(enabled);
        btnOptionC.setEnabled(enabled);
        btnOptionD.setEnabled(enabled);
    }

    private String buildHeader() {
        return "Soru " + currentQuestionIndex + "/20  •  Doğru: " + correctCount + "  •  Seviye: " + currentLevel;
    }

    private void openSecondaryPage() {
        Intent intent = new Intent(MainActivity.this, Activity2.class);
        intent.putExtra("courseIndex", currentCourseIndex);
        intent.putExtra("examType", selectedExamType);
        intent.putExtra("sourceMode", selectedSourceMode);
        intent.putExtra("customNoteContent", customNoteContent);
        intent.putExtra("customPastContent", customPastContent);
        secondaryActivityLauncher.launch(intent);
    }

    private void startLevel(String level) {
        currentLevel = level;
        currentQuestionIndex = 1;
        correctCount = 0;
        if (customNoteContent.isEmpty() && customPastContent.isEmpty()) {
            customNoteTitle = courses[currentCourseIndex] + " (Hazır Not)";
            customNoteContent = courseNotes[currentCourseIndex];
            refreshFilesStatusText();
            updateDrawerInfo();
        }
        updateQuestionDisplay();
    }

    private void updateDrawerInfo() {
        String activeCourse = getEffectiveCourseTitle();
        tvActiveCourse.setText(activeCourse);
        tvDrawerCourseTitle.setText(activeCourse);
    }

    private void updateQuestionDisplay() {
        if (customNoteContent.isEmpty() && customPastContent.isEmpty()) {
            resetOptionButtons();
            setOptionButtonsEnabled(false);
            tvQuestionBox.setText("Başlamak için yukarıdan 'Rastgele Dokümandan Hemen Soru Hazırla' butonuna basın.");
            return;
        }

        isCurrentQuestionAnswered = false;
        currentCorrectOption = "";
        currentExplanation = "";
        resetOptionButtons();
        setOptionButtonsEnabled(false);

        final String header = buildHeader();
        tvQuestionBox.setText(header + "\n\nSoru hazırlanıyor...");

        String combined = customNoteContent + "\n\n" + customPastContent;
        aiQuestionGenerator.generateQuestion(
                getEffectiveCourseTitle(),
                combined,
                currentLevel,
                selectedExamType,
                selectedSourceMode,
                currentQuestionIndex,
                new AiQuestionGenerator.Callback() {
                    @Override
                    public void onSuccess(final String questionWithoutAnswer, final String correctOption, final String explanation) {
                        runOnUiThread(() -> {
                            currentQuestionBody = questionWithoutAnswer;
                            currentCorrectOption = correctOption;
                            currentExplanation = explanation;
                            tvQuestionBox.setText(header + "\n\n" + questionWithoutAnswer);
                            tvAnswerFeedback.setTextColor(ThemeManager.getSecondaryTextColor(MainActivity.this));
                            tvAnswerFeedback.setText("Cevaplamak için A, B, C veya D şıkkına dokun.");
                            setOptionButtonsEnabled(true);
                        });
                    }

                    @Override
                    public void onError(final String fallbackMessage) {
                        runOnUiThread(() -> {
                            tvQuestionBox.setText(header + "\n\nSoru oluşturulamadı: " + fallbackMessage);
                        });
                    }
                }
        );
    }

    private void saveCurrentProgressToDb() {
        if (dbHelper == null) return;
        dbHelper.saveOrUpdateSession(
                getEffectiveCourseTitle(),
                customNoteTitle,
                customNoteContent,
                customPastTitle,
                customPastContent,
                selectedSourceMode,
                selectedExamType,
                currentLevel,
                currentQuestionIndex,
                correctCount
        );
        refreshDrawerHistoryList();
    }

    private void refreshDrawerHistoryList() {
        if (dbHelper == null || lvDrawerHistory == null) return;
        drawerSessions = dbHelper.getAllSessions();

        java.util.List<String> titles = new java.util.ArrayList<>();
        for (StudyDatabaseHelper.StudySession s : drawerSessions) {
            titles.add("📘 " + s.courseTitle + "\n     Soru " + s.questionIndex + "/20 • Doğru: " + s.correctCount);
        }

        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                titles
        ) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#E2E8F0"));
                tv.setTextSize(13f);
                tv.setPadding(24, 18, 24, 18);
                return tv;
            }
        };
        lvDrawerHistory.setAdapter(adapter);
    }
}