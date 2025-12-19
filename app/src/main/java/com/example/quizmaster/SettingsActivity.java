package com.example.quizmaster;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "QuizPrefs";
    private static final String KEY_REWARDS = "rewards";
    private static final String KEY_PUNISHMENTS = "punishments";

    private List<String> rewards;
    private List<String> punishments;
    private ArrayAdapter<String> rewardAdapter;
    private ArrayAdapter<String> punishAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ListView lvRewards = findViewById(R.id.lvRewards);
        ListView lvPunishments = findViewById(R.id.lvPunishments);
        Button btnAddReward = findViewById(R.id.btnAddReward);
        Button btnAddPunish = findViewById(R.id.btnAddPunish);

        rewards = loadList(KEY_REWARDS);
        punishments = loadList(KEY_PUNISHMENTS);

        // 初始化默认值
        if(rewards.isEmpty()) { rewards.add("喝一杯奶茶"); rewards.add("看一集剧"); }
        if(punishments.isEmpty()) { punishments.add("做10个俯卧撑"); punishments.add("不准吃晚饭"); }

        rewardAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rewards);
        punishAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, punishments);

        // 注意：为了深色模式可见性，实际这里最好自定义 item layout，这里简化使用系统默认但可能需调整 Theme
        lvRewards.setAdapter(rewardAdapter);
        lvPunishments.setAdapter(punishAdapter);

        btnAddReward.setOnClickListener(v -> showAddDialog(true));
        btnAddPunish.setOnClickListener(v -> showAddDialog(false));

        lvRewards.setOnItemLongClickListener((parent, view, position, id) -> {
            rewards.remove(position);
            saveList(KEY_REWARDS, rewards);
            rewardAdapter.notifyDataSetChanged();
            return true;
        });

        lvPunishments.setOnItemLongClickListener((parent, view, position, id) -> {
            punishments.remove(position);
            saveList(KEY_PUNISHMENTS, punishments);
            punishAdapter.notifyDataSetChanged();
            return true;
        });
    }

    private void showAddDialog(boolean isReward) {
        EditText input = new EditText(this);
        new AlertDialog.Builder(this)
                .setTitle(isReward ? "添加奖励" : "添加惩罚")
                .setView(input)
                .setPositiveButton("添加", (d, w) -> {
                    String txt = input.getText().toString();
                    if(!txt.isEmpty()){
                        if(isReward) {
                            rewards.add(txt);
                            saveList(KEY_REWARDS, rewards);
                            rewardAdapter.notifyDataSetChanged();
                        } else {
                            punishments.add(txt);
                            saveList(KEY_PUNISHMENTS, punishments);
                            punishAdapter.notifyDataSetChanged();
                        }
                    }
                })
                .show();
    }

    private List<String> loadList(String key) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> set = sp.getStringSet(key, new HashSet<>());
        return new ArrayList<>(set);
    }

    private void saveList(String key, List<String> list) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        sp.edit().putStringSet(key, new HashSet<>(list)).apply();
    }
}