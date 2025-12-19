package com.example.quizmaster;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quizmaster.db.QuizDbHelper;
import com.example.quizmaster.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class QuizActivity extends AppCompatActivity {

    private List<Question> quizList;
    private int currentQuestionIndex = 0;

    private TextView tvProgress, tvQuestion;
    private LinearLayout optionsContainer;
    private Button btnSubmit;

    // 奖惩数据
    private List<String> rewards;
    private List<String> punishments;
    private Random random = new Random();

    // SharedPreferences 键名 (需与 SettingsActivity 保持一致)
    private static final String PREFS = "QuizPrefs";
    private static final String KEY_REWARDS = "rewards";
    private static final String KEY_PUNISHMENTS = "punishments";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        optionsContainer = findViewById(R.id.optionsContainer);
        btnSubmit = findViewById(R.id.btnSubmit);

        // 1. 先加载配置（奖惩列表）
        loadConfig();

        // 2. 再加载题目
        loadQuestions();

        if (quizList == null || quizList.isEmpty()) {
            Toast.makeText(this, "题库为空，请先添加题目！", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        showQuestion();

        btnSubmit.setOnClickListener(v -> checkAnswer());
    }

    /**
     * 加载 SettingsActivity 中保存的奖惩设置
     */
    private void loadConfig() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);

        // 获取保存的集合，如果为空则返回 new HashSet
        Set<String> rewardSet = sp.getStringSet(KEY_REWARDS, new HashSet<>());
        Set<String> punishSet = sp.getStringSet(KEY_PUNISHMENTS, new HashSet<>());

        rewards = new ArrayList<>(rewardSet);
        punishments = new ArrayList<>(punishSet);

        // 【关键修复】如果不判空，新用户第一次用会没有内容
        // 这里提供和 SettingsActivity 一致的默认值，保证逻辑闭环
        if(rewards.isEmpty()) {
            rewards.add("喝一杯奶茶");
            rewards.add("看一集剧");
            rewards.add("奖励自己玩10分钟手机");
        }

        if(punishments.isEmpty()) {
            punishments.add("做10个俯卧撑");
            punishments.add("不准吃晚饭");
            punishments.add("原地深蹲20个");
            punishments.add("背诵这道题3遍");
        }
    }

    private void loadQuestions() {
        QuizDbHelper db = new QuizDbHelper(this);
        boolean isHistory = getIntent().getBooleanExtra("IS_HISTORY_MODE", false);
        List<Question> allQuestions;

        if (isHistory) {
            allQuestions = db.getQuestions(true, null);
            Collections.shuffle(allQuestions);
            int limit = getIntent().getIntExtra("QUESTION_COUNT", 5);
            if (limit > allQuestions.size()) limit = allQuestions.size();
            quizList = allQuestions.subList(0, limit);
        } else {
            allQuestions = db.getQuestions(false, null);
            quizList = allQuestions;
        }
    }

    private void showQuestion() {
        if (currentQuestionIndex >= quizList.size()) {
            finishQuiz();
            return;
        }

        Question q = quizList.get(currentQuestionIndex);
        tvProgress.setText("Question " + (currentQuestionIndex + 1) + " / " + quizList.size());
        tvQuestion.setText(q.getContent());

        optionsContainer.removeAllViews();
        List<String> opts = q.getOptions();

        for (int i = 0; i < opts.size(); i++) {
            CheckBox cb = new CheckBox(this);
            cb.setText(opts.get(i));
            cb.setTextSize(18);
            cb.setTextColor(getResources().getColor(R.color.text_primary));
            cb.setPadding(16, 16, 16, 16);
            cb.setTag(i);
            optionsContainer.addView(cb);
        }
    }

    private void checkAnswer() {
        Question q = quizList.get(currentQuestionIndex);
        List<Integer> correctIndices = q.getCorrectIndices();
        List<Integer> selectedIndices = new ArrayList<>();

        for (int i = 0; i < optionsContainer.getChildCount(); i++) {
            CheckBox cb = (CheckBox) optionsContainer.getChildAt(i);
            if (cb.isChecked()) {
                selectedIndices.add((Integer) cb.getTag());
            }
        }

        Collections.sort(selectedIndices);
        Collections.sort(correctIndices);

        boolean isCorrect = selectedIndices.equals(correctIndices);
        showCustomResultDialog(isCorrect);
    }

    /**
     * 显示结果弹窗（核心修改部分）
     */
    private void showCustomResultDialog(boolean isCorrect) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_quiz_result, null);

        TextView tvTitle = view.findViewById(R.id.tvResultTitle);
        TextView tvMessage = view.findViewById(R.id.tvResultMessage);
        Button btnNext = view.findViewById(R.id.btnNextQuestion);

        if (isCorrect) {
            // --- 回答正确逻辑 ---
            tvTitle.setText("回答正确！🎉");
            tvTitle.setTextColor(ContextCompat.getColor(this, R.color.success));

            // 随机抽取奖励
            String reward = rewards.get(random.nextInt(rewards.size()));
            tvMessage.setText("🎁 获得奖励: " + reward);

        } else {
            // --- 回答错误逻辑 (修复点) ---
            tvTitle.setText("回答错误 😞");
            tvTitle.setTextColor(ContextCompat.getColor(this, R.color.error));

            // 随机抽取惩罚
            String punish;
            if (punishments != null && !punishments.isEmpty()) {
                punish = punishments.get(random.nextInt(punishments.size()));
            } else {
                punish = "复习这道题"; // 防止万一列表为空的兜底
            }

            // 明确显示 "接受惩罚"
            tvMessage.setText("⚠️ 接受惩罚: " + punish);
        }

        // 设置按钮文本
        if (currentQuestionIndex >= quizList.size() - 1) {
            btnNext.setText("完成挑战");
        } else {
            btnNext.setText("下一题");
        }

        AlertDialog dialog = builder.setView(view)
                .setCancelable(false)
                .create();

        // 设置背景透明，显示圆角
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnNext.setOnClickListener(v -> {
            dialog.dismiss();
            currentQuestionIndex++;
            showQuestion();
        });

        dialog.show();
    }

    private void finishQuiz() {
        new AlertDialog.Builder(this)
                .setTitle("挑战结束")
                .setMessage("所有题目已完成！")
                .setCancelable(false)
                .setPositiveButton("返回主页", (d, w) -> finish())
                .show();
    }
}