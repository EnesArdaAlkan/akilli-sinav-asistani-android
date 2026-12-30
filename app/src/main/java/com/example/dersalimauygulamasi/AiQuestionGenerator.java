package com.example.dersalimauygulamasi;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AiQuestionGenerator {

    private static final String API_KEY = "BURAYA_GEMINI_API_ANAHTARINI_YAZ";
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;

    private final OkHttpClient client = new OkHttpClient();

    public interface Callback {
        void onSuccess(String questionWithoutAnswer, String correctOption, String explanation);
        void onError(String fallbackMessage);
    }

    public void generateQuestion(
            String courseName,
            String notesAndExams,
            String level,
            String examType,
            String sourceMode,
            int questionNumber,
            Callback callback
    ) {
        if (API_KEY.startsWith("BURAYA_") || API_KEY.trim().isEmpty()) {
            deliverLocal(courseName, notesAndExams, questionNumber, callback);
            return;
        }
        try {
            String src = notesAndExams == null ? "" : notesAndExams;
            if (src.length() > 10000) src = src.substring(0, 10000);

            String prompt = "Ders: " + courseName + " | Seviye: " + level + " | Soru: " + questionNumber + "\n"
                    + "Sadece asagidaki metinden 4 sikli (A,B,C,D) tek bir sinav sorusu uret.\n"
                    + "JSON formatinda ver: {\"question\":\"Soru?\\nA) ..\\nB) ..\\nC) ..\\nD) ..\",\"correct\":\"B\",\"explanation\":\"..\"}\n"
                    + "Metin:\n" + src;

            JSONObject part = new JSONObject();
            part.put("text", prompt);
            JSONArray parts = new JSONArray();
            parts.put(part);
            JSONObject content = new JSONObject();
            content.put("parts", parts);
            JSONArray contents = new JSONArray();
            contents.put(content);
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("contents", contents);

            RequestBody body = RequestBody.create(bodyJson.toString(), MediaType.get("application/json; charset=utf-8"));
            Request request = new Request.Builder().url(GEMINI_URL).post(body).build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    deliverLocal(courseName, notesAndExams, questionNumber, callback);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful() || response.body() == null) {
                        deliverLocal(courseName, notesAndExams, questionNumber, callback);
                        return;
                    }
                    parseApi(response.body().string(), courseName, notesAndExams, questionNumber, callback);
                }
            });
        } catch (Exception e) {
            deliverLocal(courseName, notesAndExams, questionNumber, callback);
        }
    }

    private void parseApi(String res, String course, String notes, int qNum, Callback cb) {
        try {
            JSONObject root = new JSONObject(res);
            String txt = root.getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                    .getJSONObject(0).getString("text").trim();
            txt = txt.replace("```json", "").replace("```", "").trim();
            JSONObject obj = new JSONObject(txt);
            String q = "Soru " + qNum + ":\n" + obj.getString("question").trim();
            String c = obj.getString("correct").trim().toUpperCase();
            String exp = obj.optString("explanation", "Dogru cevap: " + c);
            shuffleAndSend(q, c, exp, cb);
        } catch (Exception e) {
            deliverLocal(course, notes, qNum, cb);
        }
    }

    private void deliverLocal(String courseName, String notesAndExams, int questionNumber, Callback callback) {
        if (notesAndExams == null || notesAndExams.trim().length() < 30) {
            String emptyQ = "Soru " + questionNumber + ":\n"
                    + "Secilen dosyadan metin okunamadi. Lutfen metin iceren bir PDF veya TXT secin.\n\n"
                    + "A) Metin tabanli PDF veya TXT secmek\n"
                    + "B) Uygulamayi kapatmak\n"
                    + "C) Bos dosya yuklemek\n"
                    + "D) Suresiz beklemek";
            callback.onSuccess(emptyQ, "A", "Kaynak metin bos.");
            return;
        }

        String norm = notesAndExams.replaceAll("\\r?\\n+", " ").replaceAll("\\s+", " ");
        String[] raw = norm.split("(?<=[.!?])\\s+");

        List<String> sentences = new ArrayList<>();
        LinkedHashMap<String, String> defs = new LinkedHashMap<>();

        for (String s : raw) {
            String line = s.trim();
            if (line.length() < 35 || line.length() > 260) continue;
            if (line.equals(line.toUpperCase())) continue;
            sentences.add(line);

            int idx = line.indexOf(':');
            if (idx > 2 && idx < 55) {
                String term = line.substring(0, idx).replaceAll("^[0-9.\\-•*\\s]+", "")
                        .replaceAll("\\s*\\([^)]*\\)", "").trim();
                String desc = line.substring(idx + 1).trim();
                if (term.split("\\s+").length <= 5 && term.length() >= 3 && desc.length() >= 25) {
                    defs.put(term, desc);
                }
            }
        }

        Random rng = new Random(questionNumber * 31L + courseName.hashCode());

        if (defs.size() >= 4) {
            List<String> keys = new ArrayList<>(defs.keySet());
            String correctTerm = keys.get((questionNumber - 1) % keys.size());
            String def = defs.get(correctTerm);
            if (def == null) def = "";
            if (def.endsWith(".")) def = def.substring(0, def.length() - 1);
            String lowerDef = def.isEmpty() ? "" : Character.toLowerCase(def.charAt(0)) + def.substring(1);

            List<String> others = new ArrayList<>();
            for (String k : keys) {
                if (!k.equalsIgnoreCase(correctTerm)) others.add(k);
            }
            Collections.shuffle(others, rng);

            List<String> opts = new ArrayList<>();
            opts.add(correctTerm);
            opts.add(others.get(0));
            opts.add(others.get(1));
            opts.add(others.get(2));
            Collections.shuffle(opts, rng);

            String[] letters = {"A", "B", "C", "D"};
            String ans = "A";
            for (int i = 0; i < 4; i++) {
                if (opts.get(i).equals(correctTerm)) ans = letters[i];
            }

            String stem = "Asagidakilerden hangisi " + lowerDef + " olarak tanimlanan yapidir?";
            String q = "Soru " + questionNumber + ":\n" + stem + "\n\n"
                    + "A) " + opts.get(0) + "\n"
                    + "B) " + opts.get(1) + "\n"
                    + "C) " + opts.get(2) + "\n"
                    + "D) " + opts.get(3);
            callback.onSuccess(q, ans, "Dogru cevap: " + correctTerm);
            return;
        }

        if (!sentences.isEmpty()) {
            List<String> terms = new ArrayList<>();
            Pattern p = Pattern.compile("\\b([A-ZÇĞİÖŞÜ][a-zA-ZçğıöşüÇĞİÖŞÜ0-9_-]{3,})\\b");
            for (String s : sentences) {
                Matcher m = p.matcher(s);
                while (m.find()) {
                    String w = m.group(1);
                    if (w.length() > 3 && !terms.contains(w)) terms.add(w);
                }
            }
            if (terms.size() >= 4) {
                for (int i = 0; i < sentences.size(); i++) {
                    String s = sentences.get((questionNumber - 1 + i) % sentences.size());
                    Matcher m = p.matcher(s);
                    String chosen = null;
                    while (m.find()) {
                        if (s.indexOf(m.group(1)) > 5) {
                            chosen = m.group(1);
                            break;
                        }
                    }
                    if (chosen != null) {
                        String blank = s.replaceFirst("\\b" + Pattern.quote(chosen) + "\\b", "________");
                        List<String> others = new ArrayList<>();
                        for (String t : terms) {
                            if (!t.equalsIgnoreCase(chosen)) others.add(t);
                        }
                        Collections.shuffle(others, rng);
                        List<String> opts = new ArrayList<>();
                        opts.add(chosen);
                        opts.add(others.get(0));
                        opts.add(others.get(1));
                        opts.add(others.get(2));
                        Collections.shuffle(opts, rng);

                        String[] letters = {"A", "B", "C", "D"};
                        String ans = "A";
                        for (int k = 0; k < 4; k++) {
                            if (opts.get(k).equals(chosen)) ans = letters[k];
                        }
                        String q = "Soru " + questionNumber + ":\nBos birakilan yere hangisi gelmelidir?\n\n\""
                                + blank + "\"\n\nA) " + opts.get(0) + "\nB) " + opts.get(1)
                                + "\nC) " + opts.get(2) + "\nD) " + opts.get(3);
                        callback.onSuccess(q, ans, "Dogru kavram: " + chosen);
                        return;
                    }
                }
            }
        }

        String fb = "Soru " + questionNumber + ":\n"
                + "Ders notlarinin 'Kavram: Aciklama' seklinde olmasi soru uretimini guclendirir.\n\n"
                + "A) Kavram ve tanim cumleleri kullanmak\n"
                + "B) Bos sayfa yuklemek\n"
                + "C) Sadece baslik eklemek\n"
                + "D) Sifreli dosya secmek";
        callback.onSuccess(fb, "A", "Tanim cumleleri onerilir.");
    }

    private void shuffleAndSend(String q, String c, String exp, Callback cb) {
        int a = q.indexOf("\nA)");
        int b = q.indexOf("\nB)");
        int d = q.indexOf("\nC)");
        int e = q.indexOf("\nD)");
        if (a != -1 && b > a && d > b && e > d) {
            String stem = q.substring(0, a);
            String opt1 = q.substring(a + 3, b).trim();
            String opt2 = q.substring(b + 3, d).trim();
            String opt3 = q.substring(d + 3, e).trim();
            String opt4 = q.substring(e + 3).trim();
            String[] opts = new String[]{opt1, opt2, opt3, opt4};
            int idx = 0;
            if ("B".equals(c)) idx = 1;
            else if ("C".equals(c)) idx = 2;
            else if ("D".equals(c)) idx = 3;
            String correctTxt = opts[idx];
            List<String> list = new ArrayList<>(Arrays.asList(opts));
            Collections.shuffle(list);
            String[] letters = new String[]{"A", "B", "C", "D"};
            for (int i = 0; i < 4; i++) {
                if (list.get(i).equals(correctTxt)) {
                    c = letters[i];
                    break;
                }
            }
            q = stem + "\nA) " + list.get(0) + "\nB) " + list.get(1) + "\nC) " + list.get(2) + "\nD) " + list.get(3);
        }
        cb.onSuccess(q, c, exp);
    }
}