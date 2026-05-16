package com.example.dailyquest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class CustomQuestActivity extends AppCompatActivity {

    SharedPreferences prefs;
    EditText etQuestName, etDescription;
    TextView tvExpReward;
    String selectedDifficulty = "NORMAL";
    int selectedXP = 20;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);

        prefs = getSharedPreferences("DailyQuest", MODE_PRIVATE);

        etQuestName = findViewById(R.id.etQuestName);
        etDescription = findViewById(R.id.etDescription);
        tvExpReward = findViewById(R.id.tvExpReward);

        // 난이도 버튼
        findViewById(R.id.btnEasy).setOnClickListener(v -> selectDifficulty("EASY", 15));
        findViewById(R.id.btnNormal).setOnClickListener(v -> selectDifficulty("NORMAL", 20));
        findViewById(R.id.btnHard).setOnClickListener(v -> selectDifficulty("HARD", 35));

        // 뒤로가기
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 등록 버튼
        findViewById(R.id.btnRegister).setOnClickListener(v -> registerQuest());

        // 하단 네비게이션
        findViewById(R.id.navQuest).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        findViewById(R.id.navStatus).setOnClickListener(v -> {
            startActivity(new Intent(this, StatusActivity.class));
            finish();
        });
    }

    // 난이도 선택
    void selectDifficulty(String difficulty, int xp) {
        selectedDifficulty = difficulty;
        selectedXP = xp;
        tvExpReward.setText(xp + " XP");

        // 버튼 스타일 업데이트
        TextView btnEasy = findViewById(R.id.btnEasy);
        TextView btnNormal = findViewById(R.id.btnNormal);
        TextView btnHard = findViewById(R.id.btnHard);

        btnEasy.setBackgroundResource(R.drawable.chip_normal);
        btnNormal.setBackgroundResource(R.drawable.chip_normal);
        btnHard.setBackgroundResource(R.drawable.chip_normal);

        btnEasy.setTextColor(getColor(R.color.text_dark));
        btnNormal.setTextColor(getColor(R.color.text_dark));
        btnHard.setTextColor(getColor(R.color.text_dark));

        switch (difficulty) {
            case "EASY":
                btnEasy.setBackgroundResource(R.drawable.chip_selected);
                btnEasy.setTextColor(getColor(R.color.accent_gold));
                break;
            case "NORMAL":
                btnNormal.setBackgroundResource(R.drawable.chip_selected);
                btnNormal.setTextColor(getColor(R.color.accent_gold));
                break;
            case "HARD":
                btnHard.setBackgroundResource(R.drawable.chip_selected);
                btnHard.setTextColor(getColor(R.color.accent_gold));
                break;
        }
    }

    // 퀘스트 등록
    // 퀘스트 등록
    void registerQuest() {
        String name = etQuestName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        // 이름 입력 확인
        if (name.isEmpty()) {
            Toast.makeText(this, "퀘스트 이름을 입력해주세요!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // 기존 커스텀 퀘스트 불러오기
            String json = prefs.getString("customQuests", "[]");
            JSONArray customQuests = new JSONArray(json);

            // 커스텀 퀘스트 풀에 추가
            JSONObject newQuest = new JSONObject();
            newQuest.put("name", name);
            newQuest.put("xp", String.valueOf(selectedXP));
            newQuest.put("type", "커스텀");
            newQuest.put("description", desc.isEmpty() ?
                    "나만의 퀘스트입니다. 완료하고 경험치를 획득하세요!" : desc);
            customQuests.put(newQuest);

            prefs.edit()
                    .putString("customQuests", customQuests.toString())
                    .apply();

            // 오늘의 퀘스트에 바로 추가
            String todayJson = prefs.getString("todayQuests", "[]");
            JSONArray todayQuests = new JSONArray(todayJson);

            JSONObject todayQuest = new JSONObject();
            todayQuest.put("name", name);
            todayQuest.put("xp", String.valueOf(selectedXP));
            todayQuest.put("type", "커스텀");
            todayQuest.put("done", false);
            todayQuests.put(todayQuest);

            prefs.edit()
                    .putString("todayQuests", todayQuests.toString())
                    .apply();

            Toast.makeText(this, "퀘스트 등록 완료!", Toast.LENGTH_SHORT).show();

            // 입력창 초기화
            etQuestName.setText("");
            etDescription.setText("");
            selectDifficulty("NORMAL", 20);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}