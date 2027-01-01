package com.rubelbuilds.devkit;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

/**
 * DEVKIT - offline developer tools by RubelBuilds.
 * Single-activity native Java app. No internet, no tracking:
 * every tool runs locally on the phone.
 */
public class MainActivity extends Activity {

    private static final int BG = Color.parseColor("#070B14");
    private static final int CARD = Color.parseColor("#101827");
    private static final int CARD2 = Color.parseColor("#162033");
    private static final int TEXT = Color.parseColor("#E8EEF7");
    private static final int MUTED = Color.parseColor("#94A3B8");
    private static final int CYAN = Color.parseColor("#22D3EE");
    private static final int GREEN = Color.parseColor("#34D399");
    private static final int VIOLET = Color.parseColor("#A78BFA");
    private static final int RED = Color.parseColor("#F87171");

    private static final String[] TOOLS = {
            "JSON Formatter",
            "Base64",
            "URL Encode",
            "UUID Generator",
            "Password Strength",
            "Text Case",
            "Color Converter",
            "Timestamp"
    };

    private static final String[] HINTS = {
            "Paste JSON here, e.g. {\"name\":\"Rubel\",\"tools\":8}",
            "Text to encode, or Base64 to decode",
            "Text / URL to encode, or encoded text to decode",
            "No input needed - tap Generate",
            "Type a password to check (it never leaves your phone)",
            "Type text to convert",
            "#22D3EE  or  rgb(34, 211, 238)",
            "Epoch seconds / milliseconds, or 2027-01-01 12:00:00"
    };

    private int currentTool = 0;
    private EditText input;
    private TextView output;
    private TextView toolTitle;
    private TextView toolHint;
    private LinearLayout actionsRow;
    private LinearLayout toolGrid;
    private View colorPreview;
    private final List<Button> toolButtons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView logo = text("</>  DEVKIT", 30, CYAN, true);
        root.addView(logo);
        TextView sub = text("Developer tools  •  offline  •  by RubelBuilds", 13, MUTED, false);
        sub.setPadding(0, dp(2), 0, dp(18));
        root.addView(sub);

        toolGrid = new LinearLayout(this);
        toolGrid.setOrientation(LinearLayout.VERTICAL);
        root.addView(toolGrid);
        buildToolGrid();

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(CARD, dp(18), Color.parseColor("#1E2A3F")));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(16);
        root.addView(card, cardLp);

        toolTitle = text(TOOLS[0], 20, TEXT, true);
        card.addView(toolTitle);
        toolHint = text(HINTS[0], 12, MUTED, false);
        toolHint.setPadding(0, dp(2), 0, dp(12));
        card.addView(toolHint);

        input = new EditText(this);
        input.setHint(HINTS[0]);
        input.setHintTextColor(Color.parseColor("#64748B"));
        input.setTextColor(TEXT);
        input.setTextSize(15);
        input.setTypeface(Typeface.MONOSPACE);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setMinLines(4);
        input.setPadding(dp(12), dp(12), dp(12), dp(12));
        input.setBackground(rounded(BG, dp(12), Color.parseColor("#24324A")));
        input.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        card.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(12);
        card.addView(actionsRow, actLp);

        colorPreview = new View(this);
        LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        prevLp.topMargin = dp(14);
        colorPreview.setBackground(rounded(Color.TRANSPARENT, dp(12), Color.parseColor("#24324A")));
        colorPreview.setVisibility(View.GONE);
        card.addView(colorPreview, prevLp);

        TextView outLabel = text("OUTPUT", 11, MUTED, true);
        outLabel.setLetterSpacing(0.18f);
        outLabel.setPadding(0, dp(16), 0, dp(6));
        card.addView(outLabel);

        output = text("Result will appear here.", 14, TEXT, false);
        output.setTypeface(Typeface.MONOSPACE);
        output.setTextIsSelectable(true);
        output.setPadding(dp(12), dp(12), dp(12), dp(12));
        output.setBackground(rounded(BG, dp(12), Color.parseColor("#24324A")));
        card.addView(output, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams botLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        botLp.topMargin = dp(12);
        card.addView(bottomRow, botLp);

        Button copy = actionButton("Copy output", GREEN);
        copy.setOnClickListener(v -> copyOutput());
        bottomRow.addView(copy, weighted());
        Button clear = actionButton("Clear", MUTED);
        clear.setOnClickListener(v -> {
            input.setText("");
            setOutput("Result will appear here.", TEXT);
            colorPreview.setVisibility(View.GONE);
        });
        LinearLayout.LayoutParams clearLp = weighted();
        clearLp.leftMargin = dp(10);
        bottomRow.addView(clear, clearLp);

        TextView footer = text("Everything runs on your phone. No internet needed.", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);

        selectTool(0);
        setContentView(scroll);
    }

    // ---------- UI helpers ----------

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable rounded(int fill, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }

    private LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private Button actionButton(String label, int accent) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTextColor(BG);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(rounded(accent, dp(12), accent));
        b.setPadding(dp(8), dp(10), dp(8), dp(10));
        return b;
    }

    private void buildToolGrid() {
        toolButtons.clear();
        toolGrid.removeAllViews();
        for (int row = 0; row < 4; row++) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (row > 0) rLp.topMargin = dp(10);
            toolGrid.addView(r, rLp);
            for (int col = 0; col < 2; col++) {
                final int index = row * 2 + col;
                Button b = new Button(this);
                b.setText(TOOLS[index]);
                b.setTextSize(13);
                b.setAllCaps(false);
                b.setPadding(dp(6), dp(12), dp(6), dp(12));
                b.setOnClickListener(v -> selectTool(index));
                LinearLayout.LayoutParams lp = weighted();
                if (col == 1) lp.leftMargin = dp(10);
                r.addView(b, lp);
                toolButtons.add(b);
            }
        }
    }

    private void selectTool(int index) {
        currentTool = index;
        for (int i = 0; i < toolButtons.size(); i++) {
            Button b = toolButtons.get(i);
            if (i == index) {
                b.setTextColor(BG);
                b.setTypeface(Typeface.DEFAULT_BOLD);
                b.setBackground(rounded(CYAN, dp(12), CYAN));
            } else {
                b.setTextColor(TEXT);
                b.setTypeface(Typeface.DEFAULT);
                b.setBackground(rounded(CARD2, dp(12), Color.parseColor("#24324A")));
            }
        }
        toolTitle.setText(TOOLS[index]);
        toolHint.setText(HINTS[index]);
        input.setHint(HINTS[index]);
        input.setInputType(index == 4
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        colorPreview.setVisibility(index == 6 ? View.VISIBLE : View.GONE);
        buildActions();
    }

    private void buildActions() {
        actionsRow.removeAllViews();
        String[][] defs;
        switch (currentTool) {
            case 0: defs = new String[][]{{"Format", "json_format"}, {"Validate", "json_validate"}, {"Minify", "json_minify"}}; break;
            case 1: defs = new String[][]{{"Encode", "b64_enc"}, {"Decode", "b64_dec"}}; break;
            case 2: defs = new String[][]{{"Encode", "url_enc"}, {"Decode", "url_dec"}}; break;
            case 3: defs = new String[][]{{"Generate 1", "uuid_1"}, {"Generate 5", "uuid_5"}}; break;
            case 4: defs = new String[][]{{"Check strength", "pwd"}}; break;
            case 5: defs = new String[][]{{"Convert all", "case_all"}}; break;
            case 6: defs = new String[][]{{"Convert", "color"}}; break;
            default: defs = new String[][]{{"Convert", "ts"}, {"Now", "ts_now"}}; break;
        }
        for (int i = 0; i < defs.length; i++) {
            final String action = defs[i][1];
            Button b = actionButton(defs[i][0], i == 0 ? CYAN : VIOLET);
            b.setOnClickListener(v -> run(action));
            LinearLayout.LayoutParams lp = weighted();
            if (i > 0) lp.leftMargin = dp(10);
            actionsRow.addView(b, lp);
        }
    }

    private void setOutput(String s, int color) {
        output.setText(s);
        output.setTextColor(color);
    }

    private void copyOutput() {
        String s = output.getText().toString();
        if (s.isEmpty() || s.equals("Result will appear here.")) {
            Toast.makeText(this, "Nothing to copy yet", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("DEVKIT", s));
            Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Tools ----------

    private void run(String action) {
        String in = input.getText().toString();
        try {
            switch (action) {
                case "json_format": setOutput(formatJson(in.trim()), TEXT); break;
                case "json_validate":
                    formatJson(in.trim());
                    setOutput("Valid JSON ✓", GREEN);
                    break;
                case "json_minify": setOutput(minifyJson(in.trim()), TEXT); break;
                case "b64_enc":
                    setOutput(Base64.getEncoder().encodeToString(
                            in.getBytes(StandardCharsets.UTF_8)), TEXT);
                    break;
                case "b64_dec":
                    setOutput(new String(Base64.getMimeDecoder().decode(in.trim()),
                            StandardCharsets.UTF_8), TEXT);
                    break;
                case "url_enc":
                    setOutput(URLEncoder.encode(in, "UTF-8").replace("+", "%20"), TEXT);
                    break;
                case "url_dec":
                    setOutput(URLDecoder.decode(in.trim(), "UTF-8"), TEXT);
                    break;
                case "uuid_1": setOutput(UUID.randomUUID().toString(), TEXT); break;
                case "uuid_5": {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 5; i++) {
                        if (i > 0) sb.append('\n');
                        sb.append(UUID.randomUUID().toString());
                    }
                    setOutput(sb.toString(), TEXT);
                    break;
                }
                case "pwd": checkPassword(in); break;
                case "case_all": setOutput(convertCases(in), TEXT); break;
                case "color": convertColor(in.trim()); break;
                case "ts": setOutput(convertTimestamp(in.trim()), TEXT); break;
                case "ts_now": {
                    long now = System.currentTimeMillis();
                    input.setText(String.valueOf(now / 1000));
                    setOutput(convertTimestamp(String.valueOf(now / 1000)), TEXT);
                    break;
                }
                default: setOutput("Unknown action", RED);
            }
        } catch (Exception e) {
            String msg = e.getMessage();
            setOutput("Error: " + (msg == null ? e.getClass().getSimpleName() : msg), RED);
        }
    }

    private String formatJson(String s) throws Exception {
        if (s.isEmpty()) throw new Exception("Paste some JSON first");
        if (s.startsWith("{")) return new JSONObject(s).toString(2);
        if (s.startsWith("[")) return new JSONArray(s).toString(2);
        throw new Exception("JSON must start with { or [");
    }

    private String minifyJson(String s) throws Exception {
        if (s.isEmpty()) throw new Exception("Paste some JSON first");
        if (s.startsWith("{")) return new JSONObject(s).toString();
        if (s.startsWith("[")) return new JSONArray(s).toString();
        throw new Exception("JSON must start with { or [");
    }

    private void checkPassword(String pwd) {
        if (pwd.isEmpty()) {
            setOutput("Type a password first.", RED);
            return;
        }
        int score = 0;
        List<String> tips = new ArrayList<>();
        if (pwd.length() >= 8) score++; else tips.add("Use at least 8 characters");
        if (pwd.length() >= 12) score++; else tips.add("12+ characters is much stronger");
        if (pwd.matches(".*[a-z].*") && pwd.matches(".*[A-Z].*")) score++;
        else tips.add("Mix UPPER and lower case letters");
        if (pwd.matches(".*[0-9].*")) score++; else tips.add("Add a number");
        if (pwd.matches(".*[^A-Za-z0-9].*")) score++; else tips.add("Add a symbol like ! @ # $");
        String[] labels = {"Very weak", "Weak", "Weak", "Okay", "Strong", "Very strong"};
        int[] colors = {RED, RED, RED, Color.parseColor("#FBBF24"), GREEN, GREEN};
        StringBuilder sb = new StringBuilder();
        sb.append("Strength: ").append(labels[score])
          .append("  (").append(score).append("/5)\n")
          .append("Length: ").append(pwd.length()).append(" characters");
        for (String tip : tips) sb.append("\n• ").append(tip);
        if (tips.isEmpty()) sb.append("\n• Looks good. Still use a different password for every account.");
        setOutput(sb.toString(), colors[score]);
    }

    private String convertCases(String s) {
        String trimmed = s.trim();
        if (trimmed.isEmpty()) return "Type some text first.";
        String[] words = trimmed.split("[^A-Za-z0-9]+");
        StringBuilder title = new StringBuilder();
        StringBuilder camel = new StringBuilder();
        StringBuilder snake = new StringBuilder();
        StringBuilder kebab = new StringBuilder();
        boolean first = true;
        for (String w : words) {
            if (w.isEmpty()) continue;
            String lower = w.toLowerCase(Locale.US);
            String cap = lower.substring(0, 1).toUpperCase(Locale.US) + lower.substring(1);
            if (!first) {
                title.append(' ');
                snake.append('_');
                kebab.append('-');
            }
            title.append(cap);
            camel.append(first ? lower : cap);
            snake.append(lower);
            kebab.append(lower);
            first = false;
        }
        String sentence = trimmed.length() > 1
                ? trimmed.substring(0, 1).toUpperCase(Locale.US)
                        + trimmed.substring(1).toLowerCase(Locale.US)
                : trimmed.toUpperCase(Locale.US);
        return "UPPER:    " + trimmed.toUpperCase(Locale.US)
                + "\nlower:    " + trimmed.toLowerCase(Locale.US)
                + "\nTitle:    " + title
                + "\nSentence: " + sentence
                + "\ncamelCase: " + camel
                + "\nsnake_case: " + snake
                + "\nkebab-case: " + kebab;
    }

    private void convertColor(String s) throws Exception {
        int r, g, b;
        String v = s.trim().toLowerCase(Locale.US);
        if (v.startsWith("#")) {
            String hex = v.substring(1);
            if (hex.length() == 3) {
                hex = "" + hex.charAt(0) + hex.charAt(0)
                        + hex.charAt(1) + hex.charAt(1)
                        + hex.charAt(2) + hex.charAt(2);
            }
            if (hex.length() != 6) throw new Exception("Use #RRGGBB, e.g. #22D3EE");
            int n = Integer.parseInt(hex, 16);
            r = (n >> 16) & 0xFF; g = (n >> 8) & 0xFF; b = n & 0xFF;
        } else if (v.startsWith("rgb")) {
            String inside = v.substring(v.indexOf('(') + 1, v.lastIndexOf(')'));
            String[] parts = inside.split(",");
            if (parts.length != 3) throw new Exception("Use rgb(r, g, b)");
            r = clamp255(Integer.parseInt(parts[0].trim()));
            g = clamp255(Integer.parseInt(parts[1].trim()));
            b = clamp255(Integer.parseInt(parts[2].trim()));
        } else {
            throw new Exception("Use #22D3EE or rgb(34, 211, 238)");
        }
        float[] hsl = rgbToHsl(r, g, b);
        colorPreview.setVisibility(View.VISIBLE);
        colorPreview.setBackground(rounded(Color.rgb(r, g, b), dp(12),
                Color.parseColor("#24324A")));
        setOutput(String.format(Locale.US,
                "HEX: #%02X%02X%02X\nRGB: rgb(%d, %d, %d)\nHSL: hsl(%.0f, %.0f%%, %.0f%%)",
                r, g, b, r, g, b, hsl[0], hsl[1] * 100, hsl[2] * 100), TEXT);
    }

    private int clamp255(int n) {
        return Math.max(0, Math.min(255, n));
    }

    private float[] rgbToHsl(int r, int g, int b) {
        float rf = r / 255f, gf = g / 255f, bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float l = (max + min) / 2f;
        float h = 0f, s = 0f;
        if (max != min) {
            float d = max - min;
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if (max == rf) h = ((gf - bf) / d + (gf < bf ? 6f : 0f)) * 60f;
            else if (max == gf) h = ((bf - rf) / d + 2f) * 60f;
            else h = ((rf - gf) / d + 4f) * 60f;
        }
        return new float[]{h, s, l};
    }

    private String convertTimestamp(String s) throws Exception {
        if (s.isEmpty()) throw new Exception("Enter epoch seconds, milliseconds, or a date");
        SimpleDateFormat local = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        SimpleDateFormat utc = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        utc.setTimeZone(TimeZone.getTimeZone("UTC"));
        if (s.matches("-?\\d+")) {
            long n = Long.parseLong(s);
            long millis = Math.abs(n) >= 100_000_000_000L ? n : n * 1000L;
            Date d = new Date(millis);
            return "Local: " + local.format(d)
                    + "\nUTC:   " + utc.format(d)
                    + "\nEpoch seconds: " + (millis / 1000)
                    + "\nEpoch millis:  " + millis;
        }
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd"};
        for (String p : patterns) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(p, Locale.US);
                f.setLenient(false);
                Date d = f.parse(s);
                if (d != null) {
                    return "Epoch seconds: " + (d.getTime() / 1000)
                            + "\nEpoch millis:  " + d.getTime()
                            + "\nLocal: " + local.format(d)
                            + "\nUTC:   " + utc.format(d);
                }
            } catch (Exception ignored) {
                // try next pattern
            }
        }
        throw new Exception("Use epoch numbers or yyyy-MM-dd HH:mm:ss");
    }
}
