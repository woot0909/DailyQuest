package com.example.dailyquest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    SharedPreferences prefs;
    LinearLayout questList;
    TextView tvLevel, tvReroll, tvXP;
    ProgressBar progressXP;

    // 기본 퀘스트 풀
    String[][] defaultQuests = {
            {"물 한 컵 마시기", "20", "건강"},
            {"10분 산책하기", "30", "건강"},
            {"스트레칭 하기", "25", "건강"},
            {"책 5페이지 읽기", "25", "공부"},
            {"오늘 배운 것 정리하기", "30", "공부"},
            {"외국어 단어 10개 외우기", "20", "공부"},
            {"방 청소하기", "35", "생활"},
            {"30분 폰 내려놓기", "40", "생활"},
            {"11시 전에 잠들기", "40", "생활"},
            {"책상 위 청소하기", "20", "생활"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        prefs = getSharedPreferences("DailyQuest", MODE_PRIVATE);
        questList = findViewById(R.id.questList);
        tvLevel = findViewById(R.id.tvLevel);
        tvReroll = findViewById(R.id.tvReroll);
        tvXP = findViewById(R.id.tvXP);
        progressXP = findViewById(R.id.progressXP);

        // 날짜 바뀌면 퀘스트 초기화
        checkDailyReset();

        // 화면 업데이트
        updateHeader();
        loadQuests();

        // 하단 네비게이션
        findViewById(R.id.navStatus).setOnClickListener(v -> {
            startActivity(new Intent(this, StatusActivity.class));
        });
        findViewById(R.id.navCustom).setOnClickListener(v -> {
            startActivity(new Intent(this, CustomQuestActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeader();
        loadQuests();
    }

    // 날짜 바뀌면 퀘스트 새로 배정
    void checkDailyReset() {
        String today = java.time.LocalDate.now().toString();
        String lastDate = prefs.getString("lastDate", "");

        if (!today.equals(lastDate)) {
            assignNewQuests();
            prefs.edit()
                    .putString("lastDate", today)
                    .putInt("rerollCount", 1)
                    .apply();
        }
    }

    // 랜덤 퀘스트 4개 배정
    void assignNewQuests() {
        try {
            // 커스텀 퀘스트 가져오기
            String customJson = prefs.getString("customQuests", "[]");
            JSONArray customArray = new JSONArray(customJson);

            // 전체 퀘스트 풀 합치기
            ArrayList<String[]> allQuests = new ArrayList<>();
            for (String[] q : defaultQuests) allQuests.add(q);
            for (int i = 0; i < customArray.length(); i++) {
                JSONObject obj = customArray.getJSONObject(i);
                allQuests.add(new String[]{
                        obj.getString("name"),
                        obj.getString("xp"),
                        obj.getString("type")
                });
            }

            // 랜덤 4개 선택
            Random rand = new Random();
            JSONArray todayQuests = new JSONArray();
            ArrayList<Integer> used = new ArrayList<>();

            while (todayQuests.length() < 4 && used.size() < allQuests.size()) {
                int idx = rand.nextInt(allQuests.size());
                if (!used.contains(idx)) {
                    used.add(idx);
                    String[] q = allQuests.get(idx);
                    JSONObject obj = new JSONObject();
                    obj.put("name", q[0]);
                    obj.put("xp", q[1]);
                    obj.put("type", q[2]);
                    obj.put("done", false);
                    todayQuests.put(obj);
                }
            }
            prefs.edit().putString("todayQuests", todayQuests.toString()).apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 헤더 업데이트
    void updateHeader() {
        int xp = prefs.getInt("xp", 0);
        int level = prefs.getInt("level", 1);
        int reroll = prefs.getInt("rerollCount", 1);
        int maxXP = level * 100 + 300;

        String[] titles = {"새싹 모험가", "견습 용사", "불꽃 탐험가", "전설의 퀘스터"};
        String title = titles[Math.min(level - 1, titles.length - 1)];

        tvLevel.setText("LV." + level + " " + title);
        tvReroll.setText("REROLL: " + reroll + "/1");
        tvReroll.setTextColor(reroll > 0 ?
                getColor(R.color.accent_gold) : getColor(R.color.text_dark));
        tvXP.setText(xp + "/" + maxXP);
        progressXP.setMax(maxXP);
        progressXP.setProgress(xp);
    }

    // 퀘스트 목록 불러오기
    void loadQuests() {
        questList.removeAllViews();
        try {
            String json = prefs.getString("todayQuests", "[]");
            JSONArray quests = new JSONArray(json);
            int reroll = prefs.getInt("rerollCount", 1);

            for (int i = 0; i < quests.length(); i++) {
                JSONObject q = quests.getJSONObject(i);
                addQuestCard(q, i, reroll);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 퀘스트 카드 추가
    void addQuestCard(JSONObject quest, int index, int reroll) throws JSONException {
        boolean done = quest.getBoolean("done");
        String name = quest.getString("name");
        String xp = quest.getString("xp");

        // 카드 레이아웃
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(24, 20, 24, 20);
        card.setBackgroundResource(done ? R.drawable.card_done : R.drawable.card_normal);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);
        if (done) card.setAlpha(0.6f);

        // 마커
        TextView marker = new TextView(this);
        marker.setText(done ? "V" : "▶");
        marker.setTextColor(done ?
                getColor(R.color.text_done) : getColor(R.color.accent_gold));
        marker.setTextSize(14);
        marker.setTypeface(getResources().getFont(R.font.galmuri11));
        card.addView(marker);

        // 퀘스트 이름
        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(done ?
                getColor(R.color.text_done) : getColor(R.color.text_main));
        tvName.setTextSize(13);
        tvName.setTypeface(getResources().getFont(R.font.galmuri11));
        tvName.setPaintFlags(done ?
                tvName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG :
                tvName.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMargins(16, 0, 16, 0);
        tvName.setLayoutParams(nameParams);
        card.addView(tvName);

        // XP 또는 DONE
        TextView tvXpOrDone = new TextView(this);
        tvXpOrDone.setText(done ? "↺ RESET" : "+" + xp + "XP");
        tvXpOrDone.setTextColor(done ?
                getColor(R.color.text_done) : getColor(R.color.accent_gold));
        tvXpOrDone.setTextSize(10);
        tvXpOrDone.setTypeface(getResources().getFont(R.font.galmuri11));

// 완료된 퀘스트만 클릭 시 초기화 다이얼로그
        if (done) {
            tvXpOrDone.setOnClickListener(v -> {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("퀘스트 초기화")
                        .setMessage(name + "\n\n이 퀘스트를 초기화할까요?\n획득한 XP는 차감됩니다.")
                        .setPositiveButton("초기화", (dialog, which) -> {
                            try {
                                // 퀘스트 done 초기화
                                String json = prefs.getString("todayQuests", "[]");
                                JSONArray quests = new JSONArray(json);
                                JSONObject q = quests.getJSONObject(index);
                                q.put("done", false);
                                quests.put(index, q);

                                // XP 차감
                                int currentXP = prefs.getInt("xp", 0);
                                int gainedXP = Integer.parseInt(xp);
                                int newXP = Math.max(0, currentXP - gainedXP);

                                // 레벨 재계산
                                int level = prefs.getInt("level", 1);
                                int questClear = prefs.getInt("questClear", 0);

                                prefs.edit()
                                        .putString("todayQuests", quests.toString())
                                        .putInt("xp", newXP)
                                        .putInt("questClear", Math.max(0, questClear - 1))
                                        .apply();

                                Toast.makeText(MainActivity.this,
                                        "-" + gainedXP + " XP 차감됨",
                                        Toast.LENGTH_SHORT).show();

                                updateHeader();
                                loadQuests();

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        })
                        .setNegativeButton("취소", null)
                        .show();
            });
        }
        card.addView(tvXpOrDone);

        // 리롤 버튼
        TextView btnReroll = new TextView(this);
        btnReroll.setText("↺");
        btnReroll.setTextSize(14);
        btnReroll.setPadding(12, 4, 12, 4);
        LinearLayout.LayoutParams rerollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rerollParams.setMargins(12, 0, 0, 0);
        btnReroll.setLayoutParams(rerollParams);

        if (done || reroll <= 0) {
            btnReroll.setTextColor(getColor(R.color.text_dark));
            btnReroll.setAlpha(0.35f);
        } else {
            btnReroll.setTextColor(getColor(R.color.accent_gold));
            btnReroll.setOnClickListener(v -> rerollQuest(index));
        }
        card.addView(btnReroll);

        // 카드 클릭 → 퀘스트 상세
        if (!done) {
            card.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(this, QuestInfoActivity.class);
                    intent.putExtra("questIndex", index);
                    intent.putExtra("questName", quest.getString("name"));
                    intent.putExtra("questXP", quest.getString("xp"));
                    intent.putExtra("questType", quest.getString("type"));
                    startActivity(intent);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            });
        }

        questList.addView(card);
    }

    // 리롤 기능
    void rerollQuest(int index) {
        try {
            String json = prefs.getString("todayQuests", "[]");
            JSONArray quests = new JSONArray(json);

            // 새 퀘스트 랜덤 선택
            ArrayList<String> usedNames = new ArrayList<>();
            for (int i = 0; i < quests.length(); i++) {
                usedNames.add(quests.getJSONObject(i).getString("name"));
            }

            Random rand = new Random();
            String[] newQuest = null;
            int tries = 0;
            while (tries < 50) {
                String[] q = defaultQuests[rand.nextInt(defaultQuests.length)];
                if (!usedNames.contains(q[0])) {
                    newQuest = q;
                    break;
                }
                tries++;
            }

            if (newQuest != null) {
                JSONObject obj = new JSONObject();
                obj.put("name", newQuest[0]);
                obj.put("xp", newQuest[1]);
                obj.put("type", newQuest[2]);
                obj.put("done", false);
                quests.put(index, obj);

                prefs.edit()
                        .putString("todayQuests", quests.toString())
                        .putInt("rerollCount", 0)
                        .apply();

                updateHeader();
                loadQuests();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}