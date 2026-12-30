
package com.example.gradechecker;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> history = new ArrayList<>();

    private LinearLayout historyBox;

    private static final String KEY_GRADE = "grade";
    private static final String KEY_HISTORY = "history";
    private static final String TAG = "GradeChecker";

    private EditText etMark;
    private TextView tvGrade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etMark = findViewById(R.id.etMark);
        tvGrade = findViewById(R.id.tvGrade);
        historyBox = findViewById(R.id.historyBox);

        if (savedInstanceState != null) {

            tvGrade.setText(savedInstanceState.getString(KEY_GRADE, ""));

            ArrayList<String> saved =
                    savedInstanceState.getStringArrayList(KEY_HISTORY);

            if (saved != null) {
                history = saved;

                for (String line : history) {
                    addHistoryRow(line);
                }
            }
        }

        Button btnCheck = findViewById(R.id.btnCheck);
        Button btnClear = findViewById(R.id.btnClear);

        btnClear.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear the mark?")
                        .setMessage("The box will be emptied.")
                        .setPositiveButton("Clear", (d, w) -> {
                            etMark.setText("");
                            tvGrade.setText("");
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        btnCheck.setOnClickListener(v -> {

            String text = etMark.getText().toString();

            if (text.isEmpty()) {
                etMark.setError("Enter a mark");
                return;
            }

            int mark = Integer.parseInt(text);

            if (mark < 0 || mark > 100) {
                etMark.setError("Enter a mark between 0 and 100");
                return;
            }

            Log.d(TAG, "mark = " + mark);

            AlertDialog wait = new MaterialAlertDialogBuilder(this)
                    .setView(R.layout.dialog_wait)
                    .setCancelable(false)
                    .show();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {

                wait.dismiss();

                String grade = toGrade(mark);

                tvGrade.setText("Grade: " + grade);

                // Add result to history
                String line = mark + " -> " + grade;

                history.add(line);
                addHistoryRow(line);

                Intent intent = new Intent(
                        MainActivity.this,
                        ResultActivity.class
                );

                intent.putExtra(ResultActivity.EXTRA_MARK, mark);
                intent.putExtra(ResultActivity.EXTRA_GRADE, grade);

                startActivity(intent);

            }, 1500);
        });

        Log.d(TAG, "Main onCreate");
    }


    private void addHistoryRow(String line) {

        TextView tv = new TextView(this);

        tv.setText(line);

        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);

        tv.setPadding(0, dp(4), 0, dp(4));

        historyBox.addView(tv, 0);
    }


    private int dp(int v) {

        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                v,
                getResources().getDisplayMetrics()
        ));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putString(KEY_GRADE, tvGrade.getText().toString());

        outState.putStringArrayList(KEY_HISTORY, history);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "Main onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "Main onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "Main onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "Main onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Main onDestroy");
    }

    private String toGrade(int mark) {

        if (mark >= 80) return "A";
        else if (mark >= 65) return "B";
        else if (mark >= 50) return "C";
        else if (mark >= 40) return "D";
        else return "F (fail)";
    }
}
