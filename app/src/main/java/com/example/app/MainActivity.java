package com.example.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout chatContainer;
    private ScrollView scrollView;
    private EditText input;
    private String userName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setBackgroundColor(Color.WHITE);

        scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(chatContainer);
        root.addView(scrollView);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setPadding(0, dp(12), 0, 0);

        input = new EditText(this);
        input.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        input.setHint("اكتب رسالتك...");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setSingleLine(false);
        input.setMinLines(1);
        input.setMaxLines(4);

        Button send = new Button(this);
        send.setText("إرسال");
        send.setOnClickListener(v -> sendMessage());

        inputRow.addView(input);
        inputRow.addView(send);
        root.addView(inputRow);

        setContentView(root);
        addMessage("مرحبًا! أنا مساعدك الشخصي. اكتب لي وسأرد عليك فورًا.", false);
    }

    private void sendMessage() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        addMessage(text, true);
        input.setText("");
        addMessage(replyFor(text), false);
    }

    private void addMessage(String text, boolean fromUser) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        bubble.setPadding(dp(12), dp(10), dp(12), dp(10));
        bubble.setTextColor(fromUser ? Color.WHITE : Color.BLACK);
        bubble.setBackgroundColor(fromUser ? Color.parseColor("#3F51B5") : Color.parseColor("#EEEEEE"));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(6);
        params.bottomMargin = dp(6);
        params.gravity = fromUser ? Gravity.END : Gravity.START;
        bubble.setLayoutParams(params);
        chatContainer.addView(bubble);
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private String replyFor(String raw) {
        String text = raw.trim();
        String lower = text.toLowerCase(Locale.ROOT);

        if (lower.startsWith("اسمي")) {
            userName = text.replaceFirst("^اسمي\\s*", "").trim();
            if (!userName.isEmpty()) {
                return "تم حفظ اسمك: " + userName + ". كيف أستطيع مساعدتك؟";
            }
        }
        if (containsAny(lower, "ما اسمي", "من انا", "من أنا", "ما اسمى")) {
            return userName.isEmpty()
                    ? "لم تخبرني باسمك بعد. اكتب: اسمي ثم اسمك."
                    : "اسمك الذي حفظته هو: " + userName;
        }
        if (containsAny(lower, "مرحبا", "سلام", "اهلا", "أهلا", "هاي", "hello", "hi")) {
            return "أهلًا بك! كيف أستطيع مساعدتك اليوم؟";
        }
        if (containsAny(lower, "من انت", "من أنت", "مين انت")) {
            return "أنا مساعدك الشخصي داخل هذا التطبيق. أستطيع المحادثة البسيطة وحفظ اسمك وعرض الوقت والتاريخ.";
        }
        if (containsAny(lower, "الوقت", "الساعة", "time")) {
            return "الساعة الآن: " + new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        }
        if (containsAny(lower, "التاريخ", "اليوم", "date")) {
            return "تاريخ اليوم: " + new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }
        if (containsAny(lower, "مساعدة", "ماذا تستطيع", "help")) {
            return "أستطيع الرد على التحيات، وحفظ اسمك، وعرض الوقت والتاريخ، والرد على أسئلتك البسيطة هنا داخل التطبيق.";
        }
        if (containsAny(lower, "شكرا", "شكرًا", "thanks", "thank")) {
            return "على الرحب والسعة! أنا هنا متى احتجتني.";
        }

        return "سمعتك تقول: \"" + text + "\". هذه نسخة أولية، وسأصبح أذكى مع التحديثات.";
    }

    private boolean containsAny(String text, String... needles) {
        for (String needle : needles) {
            if (text.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }
}
