package com.example.quizmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private RadioGroup radioGroupMode;
    private TextInputLayout tilCount;
    private TextInputEditText etCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        radioGroupMode = findViewById(R.id.radioGroupMode);
        tilCount = findViewById(R.id.tilCount);
        etCount = findViewById(R.id.etCount);

        MaterialCardView btnManage = findViewById(R.id.cardManage);
        MaterialCardView btnSettings = findViewById(R.id.cardSettings);
        View btnStart = findViewById(R.id.btnStartQuiz);

        // 切换模式时显示/隐藏数量输入框
        radioGroupMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbHistory) {
                tilCount.setVisibility(View.VISIBLE);
            } else {
                tilCount.setVisibility(View.GONE);
            }
        });

        btnManage.setOnClickListener(v -> startActivity(new Intent(this, ManageActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            boolean isHistoryMode = (radioGroupMode.getCheckedRadioButtonId() == R.id.rbHistory);
            intent.putExtra("IS_HISTORY_MODE", isHistoryMode);

            if (isHistoryMode) {
                String countStr = etCount.getText().toString();
                if (countStr.isEmpty()) {
                    Toast.makeText(this, "请输入抽取题目数量", Toast.LENGTH_SHORT).show();
                    return;
                }
                intent.putExtra("QUESTION_COUNT", Integer.parseInt(countStr));
            }
            startActivity(intent);
        });
    }
}