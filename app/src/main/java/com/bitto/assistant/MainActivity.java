package com.bitto.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {

    TextToSpeech tts;
    SpeechRecognizer speech;
    TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(30, 50, 30, 30);

        status = new TextView(this);
        status.setText("बिट्टो तैयार है ❤️");
        status.setTextSize(25);

        Button start = new Button(this);
        start.setText("बिट्टो से बात करें");

        layout.addView(status);
        layout.addView(start);
        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("hi", "IN"));
                tts.speak("अस्सलामु अलैकुम मैम। मैं बिट्टो हूँ।",
                    TextToSpeech.QUEUE_FLUSH, null, "hello");
            }
        });

        speech = SpeechRecognizer.createSpeechRecognizer(this);

        speech.setRecognitionListener(new RecognitionListener() {
            public void onResults(Bundle results) {
                ArrayList<String> words =
                    results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);

                if (words != null && !words.isEmpty()) {
                    String command = words.get(0);
                    status.setText("आप: " + command);
                    answer(command);
                }
            }

            public void onError(int error) {
                status.setText("फिर से कोशिश करें");
            }

            public void onReadyForSpeech(Bundle b) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onPartialResults(Bundle b) {}
            public void onEvent(int a, Bundle b) {}
        });

        start.setOnClickListener(v -> listen());
    }

    void listen() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speech.startListening(intent);
        status.setText("बिट्टो सुन रही है...");
    }

    void answer(String command) {
        String reply = "जी मैम, मैं सुन रही हूँ।";

        if (command.contains("यूट्यूब")) {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
            if (i != null) startActivity(i);
            reply = "जी मैम, यूट्यूब खोल रही हूँ।";
        }

        status.setText("बिट्टो: " + reply);
        tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "reply");
    }
}
