package com.example.dailyquest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StatusActivity extends AppCompatActivity {

    SharedPreferences prefs;

    String[] titleNames = {"새싹 모험가", "견습 용사", "불꽃 탐험가", "전설의 퀘스터"};
    int[] titleLevels = {1, 3, 5, 10};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        prefs = getSharedPreferences("DailyQuest", MODE_PRIVATE);

        updateHeader();
        loadTitleList();

        // 하단 네비게이션
        findViewById(R.id.navQuest).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        findViewById(R.id.navCustom).setOnClickListener(v -> {
            startActivity(new Intent(this, CustomQuestActivity.class));
            finish();
        });
    }

    // 헤더 업데이트
    void updateHeader() {
        int xp = prefs.getInt("xp", 0);
        int level = prefs.getInt("level", 1);
        int questClear = prefs.getInt("questClear", 0);
        int streak = prefs.getInt("streak", 0);
        int maxXP = level * 100 + 300;

        String title = titleNames[Math.min(level - 1, titleNames.length - 1)];

        ((TextView) findViewById(R.id.tvLevel)).setText("LV." + level);
        ((TextView) findViewById(R.id.tvTitle)).setText(title);
        ((TextView) findViewById(R.id.tvXP)).setText(xp + "/" + maxXP);
        ((TextView) findViewById(R.id.tvQuestClear)).setText(String.valueOf(questClear));
        ((TextView) findViewById(R.id.tvStreak)).setText(String.valueOf(streak));

        // 획득한 칭호 수
        int titleCount = 0;
        for (int lvReq : titleLevels) {
            if (level >= lvReq) titleCount++;
        }
        ((TextView) findViewById(R.id.tvTitleCount)).setText(String.valueOf(titleCount));

        ProgressBar progressXP = findViewById(R.id.progressXP);
        progressXP.setMax(maxXP);
        progressXP.setProgress(xp);
    }

    // 칭호 목록 로드
    void loadTitleList() {
        int level = prefs.getInt("level", 1);
        LinearLayout titleList = findViewById(R.id.titleList);
        titleList.removeAllViews();

        Typeface galmuri = getResources().getFont(R.font.galmuri11_bold);
        Typeface pressStart = getResources().getFont(R.font.pressstart2p_regular);

        for (int i = 0; i < titleNames.length; i++) {
            boolean unlocked = level >= titleLevels[i];
            boolean current = (level >= titleLevels[i]) &&
                    (i == titleNames.length - 1 || level < titleLevels[i + 1]);

            // 칭호 행
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(20, 16, 20, 16);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(current ?
                    R.drawable.card_current : R.drawable.card_normal);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 8);
            row.setLayoutParams(rowParams);

            if (!unlocked) row.setAlpha(0.35f);

            // LV 뱃지
            TextView tvLv = new TextView(this);
            tvLv.setText("LV" + titleLevels[i]);
            tvLv.setTextSize(9);
            tvLv.setTypeface(pressStart);
            tvLv.setTextColor(unlocked ?
                    getColor(R.color.accent_gold) : getColor(R.color.text_dark));
            tvLv.setPadding(8, 4, 8, 4);
            tvLv.setBackgroundResource(unlocked ?
                    R.drawable.badge_gold : R.drawable.badge_dark);
            row.addView(tvLv);

            // 칭호 이름
            TextView tvName = new TextView(this);
            tvName.setText(titleNames[i]);
            tvName.setTextSize(14);
            tvName.setTypeface(galmuri);
            tvName.setTextColor(current ?
                    getColor(R.color.accent_gold) :
                    unlocked ? getColor(R.color.text_main) : getColor(R.color.text_dark));
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            nameParams.setMargins(16, 0, 16, 0);
            tvName.setLayoutParams(nameParams);
            row.addView(tvName);

            // 상태 아이콘
            TextView tvIcon = new TextView(this);
            tvIcon.setTextSize(14);
            tvIcon.setTypeface(galmuri);
            if (current) {
                tvIcon.setText("★");
                tvIcon.setTextColor(getColor(R.color.accent_gold));
            } else if (unlocked) {
                tvIcon.setText("✓");
                tvIcon.setTextColor(getColor(R.color.text_done));
            } else {
                tvIcon.setText("🔒");
            }
            row.addView(tvIcon);

            titleList.addView(row);
        }
    }
}