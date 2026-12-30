package com.example.dersalimauygulamasi;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class Activity2 extends AppCompatActivity {

    private static final int REQUEST_CODE_PICK_FILE = 1001;

    private final String[] courses = {
            "Savunma Algoritmaları",
            "Bilgi ve Ağ Güvenliği",
            "Web Uygulamaları Sunucu Saldırıları"
    };

    private final String[] courseNotes = {
            "Ders Notları:\n• Güvenlik Duvarı & Filtreleme\n• IDS / IPS & Suricata Kuralları\n• Log Analizi & SIEM Korelasyonu",
            "Ders Notları:\n• Kriptografi & Anahtar Yönetimi\n• Ağ Katmanı Saldırıları & Savunma\n• VPN, TLS & Kimlik Doğrulama",
            "Ders Notları:\n• SQL Injection & XSS Savunmaları\n• Kimlik & Oturum Güvenliği\n• Sunucu Yapılandırma Sertleştirme"
    };

    private int currentCourseIndex = 0;
    private String selectedExamType = "Test";
    private String selectedSourceMode = "Ders Notu + Geçmiş Sorular";

    private String customNoteContent = "";
    private String customNoteTitle = "";
    private String customPastContent = "";
    private String customPastTitle = "";
    private boolean selectingForNote = true;

    private DrawerLayout drawerLayout2;
    private TextView tvPage2Course;
    private TextView tvSelectedSummary;
    private TextView tvDrawer2CourseTitle;
    private TextView tvDrawer2NotesList;
    private TextView tvDrawer2ExamInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_2);

        if (getIntent() != null) {
            int incomingCourseIndex = getIntent().getIntExtra("courseIndex", 0);
            if (incomingCourseIndex >= 0 && incomingCourseIndex < courses.length) {
                currentCourseIndex = incomingCourseIndex;
            }
            String incomingType = getIntent().getStringExtra("examType");
            String incomingSource = getIntent().getStringExtra("sourceMode");
            String incomingCustomNote = getIntent().getStringExtra("customNoteContent");
            String incomingCustomPast = getIntent().getStringExtra("customPastContent");

            if (incomingType != null) selectedExamType = incomingType;
            if (incomingSource != null) selectedSourceMode = incomingSource;
            if (incomingCustomNote != null) customNoteContent = incomingCustomNote;
            if (incomingCustomPast != null) customPastContent = incomingCustomPast;
        }

        drawerLayout2 = findViewById(R.id.drawerLayout2);
        tvPage2Course = findViewById(R.id.tvPage2Course);
        tvSelectedSummary = findViewById(R.id.tvSelectedSummary);
        tvDrawer2CourseTitle = findViewById(R.id.tvDrawer2CourseTitle);
        tvDrawer2NotesList = findViewById(R.id.tvDrawer2NotesList);
        tvDrawer2ExamInfo = findViewById(R.id.tvDrawer2ExamInfo);

        Button btnOpenDrawer2 = findViewById(R.id.btnOpenDrawer2);
        Button btnDrawer2SwitchCourse = findViewById(R.id.btnDrawer2SwitchCourse);
        Button btnDrawer2BackMain = findViewById(R.id.btnDrawer2BackMain);
        Button btnDrawer2Close = findViewById(R.id.btnDrawer2Close);

        Button btnTypeTest = findViewById(R.id.btnTypeTest);
        Button btnTypeClassic = findViewById(R.id.btnTypeClassic);
        Button btnTypeTrueFalse = findViewById(R.id.btnTypeTrueFalse);
        Button btnSourceBoth = findViewById(R.id.btnSourceBoth);
        Button btnSourceOnlyPast = findViewById(R.id.btnSourceOnlyPast);
        Button btnSaveAndReturn = findViewById(R.id.btnSaveAndReturn);

        updateSummary();
        updateDrawerInfo();

        btnOpenDrawer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout2.openDrawer(GravityCompat.START);
            }
        });

        btnDrawer2SwitchCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentCourseIndex = (currentCourseIndex + 1) % courses.length;
                updateSummary();
                updateDrawerInfo();
                Toast.makeText(Activity2.this, "Ders: " + courses[currentCourseIndex], Toast.LENGTH_SHORT).show();
            }
        });

        btnDrawer2BackMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout2.closeDrawer(GravityCompat.START);
                returnToMainWithResult();
            }
        });

        btnDrawer2Close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout2.closeDrawer(GravityCompat.START);
            }
        });

        btnTypeTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedExamType = "Test";
                updateSummary();
                updateDrawerInfo();
            }
        });

        btnTypeClassic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedExamType = "Klasik / Kısa Yanıt";
                updateSummary();
                updateDrawerInfo();
            }
        });

        btnTypeTrueFalse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedExamType = "Doğru / Yanlış";
                updateSummary();
                updateDrawerInfo();
            }
        });

        btnSourceBoth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSourceOptionDialog(true);
            }
        });

        btnSourceOnlyPast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSourceOptionDialog(false);
            }
        });

        btnSaveAndReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Activity2.this, "Ana menüye dönülüyor...", Toast.LENGTH_SHORT).show();
                returnToMainWithResult();
            }
        });
    }

    private void showSourceOptionDialog(final boolean isNoteSelection) {
        this.selectingForNote = isNoteSelection;
        String dialogTitle = isNoteSelection ? "Ders Notu Kaynağı Seç" : "Çıkmış Sorular Kaynağı Seç";

        String[] options = isNoteSelection
                ? new String[]{
                "Uygulamadaki Hazır Notları Kullan",
                "Kendi Notumu Yaz / Yapıştır",
                "Telefondan Not Dosyası Seç (TXT / PDF)"
        }
                : new String[]{
                "Uygulamadaki Hazır Çıkmışları Kullan",
                "Kendi Çıkmış Sorularımı Yaz / Yapıştır",
                "Telefondan Çıkmış Dosyası Seç (TXT / PDF)"
        };

        new AlertDialog.Builder(this)
                .setTitle(dialogTitle)
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            if (isNoteSelection) {
                                customNoteContent = "";
                                customNoteTitle = "";
                                selectedSourceMode = "Ders Notu + Geçmiş Sorular";
                            } else {
                                customPastContent = "";
                                customPastTitle = "";
                                selectedSourceMode = "Sadece Geçmiş Çıkmış Sorular";
                            }
                            updateSummary();
                            updateDrawerInfo();
                            Toast.makeText(Activity2.this, "Hazır kaynak seçildi", Toast.LENGTH_SHORT).show();
                        } else if (which == 1) {
                            showCustomTextInputDialog(isNoteSelection);
                        } else if (which == 2) {
                            openDocumentPicker();
                        }
                    }
                })
                .show();
    }

    private void openDocumentPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String[] mimeTypes = {"text/plain", "application/pdf"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(intent, REQUEST_CODE_PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_FILE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String fileName = getFileNameFromUri(uri);
            String extractedText = readTextFromUri(uri);
            if (extractedText.isEmpty()) {
                extractedText = "Kullanıcı Dosyası: " + fileName;
            }

            if (selectingForNote) {
                customNoteTitle = fileName;
                customNoteContent = extractedText;
                selectedSourceMode = "Kendi Notum";
            } else {
                customPastTitle = fileName;
                customPastContent = extractedText;
                selectedSourceMode = "Kendi Çıkmışlarım";
            }

            updateSummary();
            updateDrawerInfo();
            Toast.makeText(this, "Eklendi: " + fileName, Toast.LENGTH_SHORT).show();
        }
    }

    private void showCustomTextInputDialog(final boolean isNoteSelection) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, 0);

        final EditText etTitle = new EditText(this);
        etTitle.setHint(isNoteSelection ? "Not Başlığı (Örn: Vize Notlarım)" : "Kaynak Başlığı (Örn: 2025 Vize Çıkmışları)");
        if (isNoteSelection && !customNoteTitle.isEmpty()) etTitle.setText(customNoteTitle);
        if (!isNoteSelection && !customPastTitle.isEmpty()) etTitle.setText(customPastTitle);

        final EditText etContent = new EditText(this);
        etContent.setHint(isNoteSelection
                ? "Kendi ders notlarını buraya yaz veya yapıştır..."
                : "Kendi çıkmış sorularını buraya yaz veya yapıştır...");
        etContent.setMinLines(5);
        if (isNoteSelection && !customNoteContent.isEmpty()) etContent.setText(customNoteContent);
        if (!isNoteSelection && !customPastContent.isEmpty()) etContent.setText(customPastContent);

        layout.addView(etTitle);
        layout.addView(etContent);

        new AlertDialog.Builder(this)
                .setTitle(isNoteSelection ? "Kendi Ders Notunu Ekle" : "Kendi Çıkmış Sorularını Ekle")
                .setView(layout)
                .setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String title = etTitle.getText().toString().trim();
                        String content = etContent.getText().toString().trim();

                        if (content.isEmpty()) {
                            Toast.makeText(Activity2.this, "İçerik boş bırakılamaz!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (isNoteSelection) {
                            customNoteTitle = title.isEmpty() ? "Özel Ders Notum" : title;
                            customNoteContent = content;
                            selectedSourceMode = "Kendi Notum (" + customNoteTitle + ")";
                        } else {
                            customPastTitle = title.isEmpty() ? "Özel Çıkmış Sorularım" : title;
                            customPastContent = content;
                            selectedSourceMode = "Kendi Çıkmışlarım (" + customPastTitle + ")";
                        }

                        updateSummary();
                        updateDrawerInfo();
                        Toast.makeText(Activity2.this, "Kendi kaynağın kaydedildi!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    private String getFileNameFromUri(Uri uri) {
        String result = "Seçilen Dosya";
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) {
                    result = cursor.getString(nameIndex);
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return result;
    }

    private String readTextFromUri(Uri uri) {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is == null) return "";
            java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
            byte[] data = new byte[8192];
            int nRead;
            while ((nRead = is.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            byte[] fileBytes = buffer.toByteArray();
            String raw = new String(fileBytes, java.nio.charset.StandardCharsets.ISO_8859_1);

            // Eğer dosya PDF ise sıkıştırılmış metin bloklarını çöz
            if (raw.startsWith("%PDF")) {
                int pos = 0;
                while ((pos = raw.indexOf("stream", pos)) != -1) {
                    int start = pos + 6;
                    if (start < raw.length() && raw.charAt(start) == '\r') start++;
                    if (start < raw.length() && raw.charAt(start) == '\n') start++;
                    int end = raw.indexOf("endstream", start);
                    if (end == -1) break;

                    int len = end - start;
                    if (len > 0) {
                        byte[] compressed = java.util.Arrays.copyOfRange(fileBytes, start, end);
                        String decoded = inflatePdfStream(compressed);
                        if (decoded.isEmpty()) {
                            decoded = new String(compressed, java.nio.charset.StandardCharsets.ISO_8859_1);
                        }
                        extractPdfTextOperators(decoded, sb);
                    }
                    pos = end + 9;
                }
            } else {
                // Normal .txt / düz metin dosyası
                return new String(fileBytes, java.nio.charset.StandardCharsets.UTF_8).trim();
            }
        } catch (Exception ignored) {
        }
        return sb.toString().replaceAll("\\s+", " ").replaceAll("([.!?])\\s+", "$1\n").trim();
    }

    private String inflatePdfStream(byte[] compressed) {
        try {
            java.util.zip.Inflater inflater = new java.util.zip.Inflater();
            inflater.setInput(compressed);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            while (!inflater.finished()) {
                int count = inflater.inflate(buf);
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) break;
                } else {
                    out.write(buf, 0, count);
                }
            }
            inflater.end();
            return out.toString("ISO-8859-1");
        } catch (Exception e) {
            return "";
        }
    }

    private void extractPdfTextOperators(String content, StringBuilder sb) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\(([^()\\\\]*(?:\\\\.[^()\\\\]*)*)\\)").matcher(content);
        while (m.find()) {
            String token = m.group(1)
                    .replace("\\(", "(")
                    .replace("\\)", ")")
                    .replace("\\\\", "\\")
                    .replace("\\n", " ")
                    .replace("\\r", " ")
                    .replace("\\t", " ");
            // Türkçe ve okunabilir karakterleri koru
            if (token.matches(".*[a-zA-ZçğıöşüÇĞİÖŞÜ0-9]{2,}.*")) {
                sb.append(token).append(" ");
            }
        }
        sb.append("\n");
    }


    private void returnToMainWithResult() {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("courseIndex", currentCourseIndex);
        resultIntent.putExtra("examType", selectedExamType);
        resultIntent.putExtra("sourceMode", selectedSourceMode);
        resultIntent.putExtra("customNoteContent", customNoteContent);
        resultIntent.putExtra("customPastContent", customPastContent);
        resultIntent.putExtra("customNoteTitle", customNoteTitle);
        resultIntent.putExtra("customPastTitle", customPastTitle);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void updateSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Ders: ").append(courses[currentCourseIndex])
                .append("\nSınav Türü: ").append(selectedExamType)
                .append("\nSoru Kaynağı: ").append(selectedSourceMode);

        if (!customNoteContent.isEmpty()) {
            summary.append("\n• Eklenen Not: ").append(customNoteTitle);
        }
        if (!customPastContent.isEmpty()) {
            summary.append("\n• Eklenen Çıkmış: ").append(customPastTitle);
        }

        tvSelectedSummary.setText(summary.toString());
    }

    private void updateDrawerInfo() {
        String activeCourse = courses[currentCourseIndex];
        tvPage2Course.setText(activeCourse);
        tvDrawer2CourseTitle.setText(activeCourse);

        StringBuilder drawerNotes = new StringBuilder(courseNotes[currentCourseIndex]);
        if (!customNoteContent.isEmpty()) {
            drawerNotes.append("\n\nKendi Eklediğin Not (").append(customNoteTitle).append("):\n")
                    .append(customNoteContent);
        }
        if (!customPastContent.isEmpty()) {
            drawerNotes.append("\n\nKendi Eklediğin Çıkmış (").append(customPastTitle).append("):\n")
                    .append(customPastContent);
        }
        tvDrawer2NotesList.setText(drawerNotes.toString());

        tvDrawer2ExamInfo.setText(
                "Aktif Format:\nTür: " + selectedExamType +
                        "\nKaynak: " + selectedSourceMode
        );
    }
}