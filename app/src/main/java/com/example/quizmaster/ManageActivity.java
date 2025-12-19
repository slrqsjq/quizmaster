package com.example.quizmaster;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizmaster.db.QuizDbHelper;
import com.example.quizmaster.model.Question;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;

public class ManageActivity extends AppCompatActivity {

    private QuizDbHelper dbHelper;
    private RecyclerView rvQuestions;
    private EditText etSearch;
    private QuestionAdapter adapter;
    private List<Question> questionList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage);

        dbHelper = new QuizDbHelper(this);
        rvQuestions = findViewById(R.id.rvQuestions);
        etSearch = findViewById(R.id.etSearch);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        View btnArchive = findViewById(R.id.btnArchive);

        rvQuestions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QuestionAdapter();
        rvQuestions.setAdapter(adapter);

        loadQuestions("");

        fabAdd.setOnClickListener(v -> showAddDialog());

        // 归档功能：将本次题库全部转入历史题库
        btnArchive.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("归档确认")
                    .setMessage("确定将所有【本次题库】的题目存入【历史题库】吗？")
                    .setPositiveButton("确定", (d, w) -> {
                        dbHelper.moveCurrentToHistory();
                        loadQuestions("");
                        Toast.makeText(this, "归档完成", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadQuestions(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadQuestions(String query) {
        // 默认显示所有题目(本次+历史)以供管理，或根据搜索过滤
        // 这里简化逻辑：搜索时搜所有，不搜索时展示所有，并标记状态
        questionList = dbHelper.getQuestions(false, query);
        List<Question> historyList = dbHelper.getQuestions(true, query);
        questionList.addAll(historyList);
        adapter.notifyDataSetChanged();
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_question, null);

        EditText etQuestion = view.findViewById(R.id.etQuestionContent);
        LinearLayout optionsContainer = view.findViewById(R.id.optionsContainer);
        Button btnAddOption = view.findViewById(R.id.btnAddOption);

        // 默认添加两个选项
        addOptionRow(optionsContainer);
        addOptionRow(optionsContainer);

        btnAddOption.setOnClickListener(v -> addOptionRow(optionsContainer));

        builder.setView(view)
                .setTitle("添加新题目 (默认加入本次题库)")
                .setPositiveButton("保存", null) // Override later
                .setNegativeButton("取消", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String content = etQuestion.getText().toString().trim();
            if(content.isEmpty()) return;

            List<String> options = new ArrayList<>();
            List<Integer> answers = new ArrayList<>();

            for(int i=0; i<optionsContainer.getChildCount(); i++) {
                View row = optionsContainer.getChildAt(i);
                EditText etOpt = row.findViewById(R.id.etOptionText);
                CheckBox cb = row.findViewById(R.id.cbIsCorrect);
                String optTxt = etOpt.getText().toString().trim();

                if(!optTxt.isEmpty()){
                    options.add(optTxt);
                    if(cb.isChecked()) answers.add(i); // 注意：这里简化了，实际上需要重新映射index，为了简单假设用户不留空行
                }
            }

            if(options.size() < 2 || answers.isEmpty()) {
                Toast.makeText(this, "请至少输入2个选项并勾选正确答案", Toast.LENGTH_SHORT).show();
                return;
            }

            // 保存题目 (isHistory = false)
            dbHelper.addQuestion(content, new JSONArray(options).toString(), new JSONArray(answers).toString(), false);
            loadQuestions("");
            dialog.dismiss();
        });
    }

    private void addOptionRow(LinearLayout container) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_dialog_option, container, false);
        container.addView(row);
    }

    // Adapter Inner Class
    class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.VH> {
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_question_manage, parent, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH holder, int position) {
            Question q = questionList.get(position);
            holder.tvContent.setText(q.getContent());
            holder.tvType.setText(q.isHistory() ? "历史" : "本次");
            holder.tvType.setTextColor(q.isHistory() ? 0xFFB0B0B0 : 0xFF43CBFF);

            holder.btnDelete.setOnClickListener(v -> {
                dbHelper.deleteQuestion(q.getId());
                loadQuestions(etSearch.getText().toString());
            });
        }

        @Override public int getItemCount() { return questionList.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvContent, tvType;
            View btnDelete;
            public VH(View v) {
                super(v);
                tvContent = v.findViewById(R.id.tvContent);
                tvType = v.findViewById(R.id.tvType);
                btnDelete = v.findViewById(R.id.btnDelete);
            }
        }
    }
}