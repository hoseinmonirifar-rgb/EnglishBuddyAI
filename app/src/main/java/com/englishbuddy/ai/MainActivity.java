package com.englishbuddy.ai;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private TextView prompt, feedback, progress;
    private EditText answer;
    private int index=0, score=0;
    private SharedPreferences prefs;
    private final String[][] lessons = {
        {"Hello! What is your name?","my name is","My name is Alex."},
        {"How are you today?","i am","I am fine, thank you."},
        {"Where are you from?","from","I am from Iran."},
        {"How old are you?","years","I am twenty years old."},
        {"What do you do?","student","I am a student."},
        {"What is your favorite color?","blue","My favorite color is blue."},
        {"Do you like music?","yes","Yes, I like music."},
        {"What food do you like?","pizza","I like pizza."},
        {"What time is it?","o'clock","It is three o'clock."},
        {"What day is it today?","monday","Today is Monday."},
        {"Where do you live?","live","I live in a city."},
        {"Do you have a family?","family","Yes, I have a family."},
        {"Tell me about your friend.","friend","My friend is very kind."},
        {"What do you do every morning?","morning","I study English every morning."},
        {"What is your hobby?","reading","My hobby is reading."},
        {"Can you help me, please?","help","Of course, I can help you."},
        {"How much is this?","dollars","It is five dollars."},
        {"Where is the bus stop?","bus","The bus stop is near here."},
        {"I would like some water. What would you like?","water","I would like some water."},
        {"What is your phone number?","number","My phone number is 123456."},
        {"What did you do yesterday?","yesterday","I studied yesterday."},
        {"What are you doing now?","ing","I am learning English now."},
        {"What will you do tomorrow?","tomorrow","I will study tomorrow."},
        {"What kind of movies do you like?","movies","I like comedy movies."},
        {"Describe your house.","house","My house is small and comfortable."},
        {"What is the weather like?","weather","The weather is sunny today."},
        {"What do you want to learn?","english","I want to learn English."},
        {"Why are you learning English?","because","I am learning English because it is useful."},
        {"Can you introduce yourself?","i am","Hello, I am a student. I am learning English."},
        {"What are your plans for the future?","future","I want to speak English fluently."}
    };
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("buddy",MODE_PRIVATE);
        index=prefs.getInt("lesson",0); score=prefs.getInt("score",0);
        buildUi();
        tts=new TextToSpeech(this,status->{ if(status==TextToSpeech.SUCCESS) tts.setLanguage(Locale.US); });
        if(SpeechRecognizer.isRecognitionAvailable(this)) recognizer=SpeechRecognizer.createSpeechRecognizer(this);
        showLesson();
    }
    private void buildUi() {
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,30,24,24);
        root.setBackgroundColor(0xFFF4F7FC);
        TextView title=new TextView(this); title.setText("English Buddy AI"); title.setTextSize(26); title.setTextColor(0xFF173B68); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub=new TextView(this); sub.setText("تمرین مکالمه انگلیسی — سطح مبتدی"); sub.setTextSize(17); sub.setGravity(Gravity.CENTER); root.addView(sub);
        progress=new TextView(this); progress.setTextSize(15); progress.setPadding(0,24,0,12); root.addView(progress);
        prompt=new TextView(this); prompt.setTextSize(22); prompt.setTextColor(0xFF142A43); prompt.setPadding(12,28,12,28); prompt.setBackgroundColor(0xFFFFFFFF); root.addView(prompt);
        Button speak=new Button(this); speak.setText("🔊 شنیدن سؤال"); root.addView(speak); speak.setOnClickListener(v->{if(tts!=null) tts.speak(lessons[index][0],TextToSpeech.QUEUE_FLUSH,null,"q");});
        answer=new EditText(this); answer.setSingleLine(false); answer.setMinLines(2); answer.setHint("پاسخ انگلیسی را بنویس یا صحبت کن"); root.addView(answer);
        Button mic=new Button(this); mic.setText("🎙 پاسخ با صدا"); root.addView(mic); mic.setOnClickListener(v->listen());
        Button check=new Button(this); check.setText("بررسی پاسخ"); root.addView(check); check.setOnClickListener(v->checkAnswer());
        feedback=new TextView(this); feedback.setTextSize(16); feedback.setPadding(8,18,8,18); root.addView(feedback);
        Button next=new Button(this); next.setText("درس بعدی"); root.addView(next); next.setOnClickListener(v->{index=(index+1)%lessons.length; prefs.edit().putInt("lesson",index).apply(); answer.setText(""); showLesson();});
        Button reset=new Button(this); reset.setText("شروع دوباره دوره"); root.addView(reset); reset.setOnClickListener(v->{index=0;score=0;prefs.edit().clear().apply();answer.setText("");showLesson();});
        ScrollView scroll=new ScrollView(this); scroll.addView(root); setContentView(scroll);
    }
    private void showLesson(){ progress.setText("درس "+(index+1)+" از "+lessons.length+"     امتیاز: "+score); prompt.setText(lessons[index][0]); feedback.setText("به انگلیسی پاسخ بده. می‌توانی ابتدا سؤال را گوش کنی."); }
    private void listen(){
        if(recognizer==null){feedback.setText("تشخیص گفتار روی این گوشی در دسترس نیست؛ پاسخ را تایپ کن.");return;}
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},10);return;}
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-US"); i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
        recognizer.setRecognitionListener(new android.speech.RecognitionListener(){
            public void onReadyForSpeech(Bundle p){feedback.setText("گوش می‌دهم...");}
            public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[] b){}
            public void onEndOfSpeech(){feedback.setText("در حال پردازش...");}
            public void onError(int e){feedback.setText("تشخیص صدا انجام نشد. بسته زبان انگلیسی آفلاین را بررسی کن یا تایپ کن.");}
            public void onResults(Bundle b){ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())answer.setText(a.get(0));}
            public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle p){}
        }); recognizer.startListening(i);
    }
    private void checkAnswer(){
        String s=answer.getText().toString().toLowerCase(Locale.US).trim();
        if(s.isEmpty()){feedback.setText("لطفاً یک پاسخ انگلیسی بنویس یا ضبط کن.");return;}
        String key=lessons[index][1];
        if(s.contains(key)||s.length()>18){score++;prefs.edit().putInt("score",score).apply();feedback.setText("آفرین! پاسخ ثبت شد. نمونه پاسخ: "+lessons[index][2]);}
        else feedback.setText("تلاش خوبی بود. نمونه پاسخ: "+lessons[index][2]+"\nیک بار دیگر با صدای بلند تکرار کن.");
        progress.setText("درس "+(index+1)+" از "+lessons.length+"     امتیاز: "+score);
    }
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}if(recognizer!=null)recognizer.destroy();super.onDestroy();}
}
