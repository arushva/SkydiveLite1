package com.arush.agent;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.*;
import android.view.*;
import android.view.accessibility.AccessibilityManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    EditText command;
    TextView status, log;
    Button run, voice, permission, stop;
    boolean stopped = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(1); page.setPadding(28,32,28,24);
        page.setBackgroundColor(0xFFF7F5FB);
        TextView title = new TextView(this); title.setText("SKYDIVE LITE"); title.setTextSize(25); title.setTextColor(0xFF24202B);
        TextView sub = new TextView(this); sub.setText("Your Android task assistant · local command mode"); sub.setTextSize(14);
        command = new EditText(this); command.setHint("Try: open YouTube, search for market news, tap Settings"); command.setMinLines(2); command.setTextSize(16);
        run = new Button(this); run.setText("Run command");
        voice = new Button(this); voice.setText("Speak a command");
        permission = new Button(this); permission.setText("Enable screen-control permission");
        stop = new Button(this); stop.setText("STOP");
        status = new TextView(this); status.setText("Status: ready"); status.setTextSize(15);
        log = new TextView(this); log.setText("Activity log\\n"); log.setTextSize(13);
        page.addView(title); page.addView(sub); page.addView(command);
        page.addView(run); page.addView(voice); page.addView(permission); page.addView(stop);
        page.addView(status); page.addView(log);
        setContentView(page);

        permission.setOnClickListener(v -> startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        run.setOnClickListener(v -> execute(command.getText().toString()));
        stop.setOnClickListener(v -> { stopped = true; status.setText("Stopped. No further commands will run."); });
        voice.setOnClickListener(v -> listen());
    }

    void listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { status.setText("Speech recognition is unavailable on this device."); return; }
        SpeechRecognizer sr = SpeechRecognizer.createSpeechRecognizer(this);
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        sr.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { status.setText("Listening…"); }
            public void onResults(Bundle r) {
                ArrayList<String> a = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (a != null && !a.isEmpty()) { command.setText(a.get(0)); execute(a.get(0)); }
                sr.destroy();
            }
            public void onError(int e) { status.setText("Voice input error: " + e); sr.destroy(); }
            public void onBeginningOfSpeech(){} public void onRmsChanged(float x){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){} public void onPartialResults(Bundle b){} public void onEvent(int a, Bundle b){}
        });
        sr.startListening(i);
    }

    void execute(String raw) {
        stopped = false;
        String s = raw.trim();
        if (s.isEmpty()) return;
        add("You: " + s);
        AgentAccessibilityService svc = AgentAccessibilityService.instance;
        String l = s.toLowerCase(Locale.ROOT);

        try {
            if (l.equals("stop") || l.equals("cancel")) { stopped = true; status.setText("Stopped."); return; }
            if (l.startsWith("open ")) {
                String target = s.substring(5).trim();
                if (target.contains(".") && !target.contains(" ")) {
                    if (!target.startsWith("http")) target = "https://" + target;
                    startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target)));
                    done("Opening " + target); return;
                }
                String pkg = packageFor(target.toLowerCase(Locale.ROOT));
                if (pkg != null) {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
                    if (launch != null) { startActivity(launch); done("Opening " + target); return; }
                }
                Intent web = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(target)));
                startActivity(web); done("Searching for " + target); return;
            }
            if (l.startsWith("search for ") || l.startsWith("google ")) {
                String q = l.startsWith("google ") ? s.substring(7) : s.substring(11);
                startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + android.net.Uri.encode(q))));
                done("Searching the web for: " + q); return;
            }
            if (l.equals("go back") || l.equals("back")) {
                if (svc != null) svc.performGlobalAction(AgentAccessibilityService.GLOBAL_ACTION_BACK);
                done("Going back."); return;
            }
            if (l.equals("go home") || l.equals("home")) {
                if (svc != null) svc.performGlobalAction(AgentAccessibilityService.GLOBAL_ACTION_HOME);
                done("Going home."); return;
            }
            if (l.startsWith("tap ")) {
                if (svc == null) { status.setText("Enable Accessibility permission first."); return; }
                String label = s.substring(4).trim();
                boolean ok = svc.tapText(label);
                done(ok ? "Tapped: " + label : "Could not find visible text: " + label); return;
            }
            if (l.startsWith("type ")) {
                if (svc == null) { status.setText("Enable Accessibility permission first."); return; }
                String value = s.substring(5);
                boolean ok = svc.typeText(value);
                done(ok ? "Typed the requested text." : "No editable field is focused."); return;
            }
            if (l.contains("scroll down") || l.equals("scroll")) {
                if (svc == null) { status.setText("Enable Accessibility permission first."); return; }
                done(svc.scroll(false) ? "Scrolled down." : "Could not scroll."); return;
            }
            if (l.contains("scroll up")) {
                if (svc == null) { status.setText("Enable Accessibility permission first."); return; }
                done(svc.scroll(true) ? "Scrolled up." : "Could not scroll."); return;
            }
            status.setText("I don't have a local action for that yet. Try: open [app/site], search for [topic], tap [visible label], type [text], scroll down, back, or home.");
        } catch (Exception e) { status.setText("Action failed: " + e.getMessage()); }
    }

    String packageFor(String a) {
        if (a.contains("youtube")) return "com.google.android.youtube";
        if (a.contains("chrome")) return "com.android.chrome";
        if (a.contains("settings")) return "com.android.settings";
        if (a.contains("whatsapp")) return "com.whatsapp";
        if (a.contains("tradingview")) return "com.tradingview.tradingviewapp";
        if (a.contains("maps")) return "com.google.android.apps.maps";
        if (a.contains("gmail")) return "com.google.android.gm";
        return null;
    }
    void done(String m) { status.setText(m); add("Agent: " + m); }
    void add(String s) { log.append(s + "\\n"); }
}
