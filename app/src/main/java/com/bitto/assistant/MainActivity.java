
package com.bitto.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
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
    Handler handler = new Handler(Looper.getMainLooper());
    boolean ready = false;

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
                tts.setSpeechRate(0.75f);
                tts.setOnUtteranceProgressListener(
                    new UtteranceProgressListener() {
                        @Override
                        public void onStart(String id) {}

                        @Override
                        public void onDone(String id) {
                            if (ready) {
                                handler.postDelayed(() -> listen(), 500);
                            }
                        }

                        @Override
                        public void onError(String id) {
                            status.setText("आवाज़ में समस्या हुई");
                        }
                    }
                );

                ready = true;
                tts.speak(
                    "अस्सलामु अलैकुम मैम। मैं बिट्टो हूँ।",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "hello"
                );
            }
        });

        speech = SpeechRecognizer.createSpeechRecognizer(this);

        speech.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onResults(Bundle results) {
                ArrayList<String> words =
                    results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    );

                if (words != null && !words.isEmpty()) {
                    String command = words.get(0);
                    status.setText("आप: " + command);
                    answer(command);
                } else {
                    listen();
                }
            }

            @Override
            public void onError(int error) {
                status.setText("बिट्टो फिर सुन रही है...");
                handler.postDelayed(() -> listen(), 1500);
            }

            @Override
            public void onReadyForSpeech(Bundle b) {
                status.setText("बिट्टो सुन रही है ❤️");
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float r) {}

            @Override
            public void onBufferReceived(byte[] b) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onPartialResults(Bundle b) {}

            @Override
            public void onEvent(int a, Bundle b) {}
        });

        start.setOnClickListener(v -> listen());
    }

    void listen() {
    if (!ready || isFinishing()) return;

    try {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE, "hi-IN"
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS,
            60000L
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
            2500L
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
            5000L
        );

        speech.startListening(intent);

    } catch (Exception e) {
        status.setText("बिट्टो सुन नहीं पा रही");
    }
}

    void answer(String command) {
        String reply = "जी मैम, बताइए क्या करना है।";

        if (command.contains("यूट्यूब")) {
            Intent i = getPackageManager()
                .getLaunchIntentForPackage(
                    "com.google.android.youtube"
                );

            if (i != null) {
                startActivity(i);
                reply = "जी मैम, यूट्यूब खोल रही हूँ।";
            } else {
                reply = "मैम, यूट्यूब नहीं मिला।";
            }
        }

        status.setText("बिट्टो: " + reply);
        tts.speak(
            reply,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "reply"
        );
    }

    @Override
    protected void onDestroy() {
        ready = false;
        handler.removeCallbacksAndMessages(null);

        if (speech != null) {
            speech.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
}

