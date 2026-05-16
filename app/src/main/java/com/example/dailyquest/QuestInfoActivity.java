package com.example.dailyquest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class QuestInfoActivity extends AppCompatActivity {

    SharedPreferences prefs;
    int questIndex;
    String questName, questXP, questType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        prefs = getSharedPreferences("DailyQuest", MODE_PRIVATE);

        // Intent로 받은 데이터
        questIndex = getIntent().getIntExtra("questIndex", 0);
        questName = getIntent().getStringExtra("questName");
        questXP = getIntent().getStringExtra("questXP");
        questType = getIntent().getStringExtra("questType");

        // 화면에 데이터 표시
        ((TextView) findViewById(R.id.tvQuestName)).setText(questName);
        ((TextView) findViewById(R.id.tvXPReward)).setText("+" + questXP);
        ((TextView) findViewById(R.id.tvQuestType)).setText(questType);

        // 난이도 표시
        int xp = Integer.parseInt(questXP);
        String difficulty;
        if (xp <= 20) difficulty = "DIFFICULTY: EASY";
        else if (xp <= 30) difficulty = "DIFFICULTY: NORMAL";
        else difficulty = "DIFFICULTY: HARD";
        ((TextView) findViewById(R.id.tvDifficulty)).setText(difficulty);

        // 설명 텍스트
        String desc = getDescription(questName);
        ((TextView) findViewById(R.id.tvDescription)).setText(desc);

        // 뒤로가기
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // QUEST CLEAR 버튼
        findViewById(R.id.btnQuestClear).setOnClickListener(v -> showClearDialog());

        // 하단 네비게이션
        findViewById(R.id.navQuest).setOnClickListener(v -> finish());
        findViewById(R.id.navStatus).setOnClickListener(v -> {
            startActivity(new Intent(this, StatusActivity.class));
            finish();
        });
        findViewById(R.id.navCustom).setOnClickListener(v -> {
            startActivity(new Intent(this, CustomQuestActivity.class));
            finish();
        });
    }

    // 퀘스트 완료 확인 다이얼로그
    void showClearDialog() {
        new AlertDialog.Builder(this)
                .setTitle("QUEST CLEAR!")
                .setMessage(questName + "\n\n+" + questXP + " XP를 획득합니다!\n되돌릴 수 없습니다.")
                .setPositiveButton("완료!", (dialog, which) -> completeQuest())
                .setNegativeButton("취소", null)
                .show();
    }

    // 퀘스트 완료 처리
    void completeQuest() {
        try {
            // 퀘스트 done 처리
            String json = prefs.getString("todayQuests", "[]");
            JSONArray quests = new JSONArray(json);
            JSONObject quest = quests.getJSONObject(questIndex);
            quest.put("done", true);
            quests.put(questIndex, quest);

            // XP 추가
            int currentXP = prefs.getInt("xp", 0);
            int gainedXP = Integer.parseInt(questXP);
            int newXP = currentXP + gainedXP;

            // 레벨업 체크
            int level = prefs.getInt("level", 1);
            int maxXP = level * 100 + 300;
            boolean levelUp = false;

            while (newXP >= maxXP) {
                newXP -= maxXP;
                level++;
                maxXP = level * 100 + 300;
                levelUp = true;
            }

            prefs.edit()
                    .putString("todayQuests", quests.toString())
                    .putInt("xp", newXP)
                    .putInt("level", level)
                    .putInt("questClear", prefs.getInt("questClear", 0) + 1)
                    .apply();

            if (levelUp) showLevelUpDialog(level);
            else {
                Toast.makeText(this, "+" + questXP + " XP 획득!", Toast.LENGTH_SHORT).show();
                finish();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 레벨업 다이얼로그
    void showLevelUpDialog(int level) {
        String[] titles = {"새싹 모험가", "견습 용사", "불꽃 탐험가", "전설의 퀘스터"};
        String newTitle = titles[Math.min(level - 1, titles.length - 1)];

        new AlertDialog.Builder(this)
                .setTitle("⬆ LEVEL UP!")
                .setMessage("LV." + level + " 달성!\n\n칭호 획득: " + newTitle)
                .setPositiveButton("확인", (dialog, which) -> finish())
                .show();
    }

    // 퀘스트별 설명 텍스트
    String getDescription(String name) {
        switch (name) {
            case "물 한 컵 마시기": return "충분한 수분 섭취는 건강의 기본입니다. 지금 바로 물 한 컵을 마셔보세요!";
            case "10분 산책하기": return "잠깐 밖에 나가 신선한 공기를 마셔보세요. 짧은 산책도 기분 전환에 큰 도움이 됩니다.";
            case "스트레칭 하기": return "굳어있는 몸을 풀어주세요. 5분만 스트레칭해도 몸이 가벼워집니다.";
            case "책 5페이지 읽기": return "독서는 최고의 자기계발입니다. 오늘 5페이지만 읽어보세요.";
            case "오늘 배운 것 정리하기": return "배운 내용을 정리하면 기억에 오래 남습니다. 오늘 배운 것을 적어보세요.";
            case "외국어 단어 10개 외우기": return "매일 10개씩 외우면 1년에 3650개! 오늘의 단어를 외워보세요.";
            case "방 청소하기": return "깨끗한 공간은 맑은 정신을 만듭니다. 방을 깔끔하게 정리해보세요.";
            case "30분 폰 내려놓기": return "화면을 내려놓고 주변을 느껴보세요. 집중력 회복에 도움이 됩니다.";
            case "11시 전에 잠들기": return "충분한 수면은 최고의 보약입니다. 오늘은 일찍 잠자리에 들어보세요.";
            case "책상 위 청소하기": return "깔끔한 책상은 집중력을 높여줍니다. 지금 바로 정리해보세요.";
            default: return "퀘스트를 완료하고 경험치를 획득하세요!";
        }
    }
}