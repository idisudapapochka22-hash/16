package ru.grishin.backgrounddemo;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {

    // ========== ТАЙМЕР ==========
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;
    private Runnable mTimerRunnable;

    // ========== ФОНОВАЯ ЗАГРУЗКА ==========
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);

        initTimer();
        initLoading();

        // Кнопка перехода к уведомлениям
        Button goToNotifications = findViewById(R.id.go_to_notifications_button);
        goToNotifications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BackgroundDemoActivity.this, NotificationDemoActivity.class);
                startActivity(intent);
            }
        });
    }

    // ==================== ТАЙМЕР ====================
    private void initTimer() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        };

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    // ==================== ФОНОВАЯ ЗАГРУЗКА ====================
    private void initLoading() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        // КНОПКА ОТМЕНЫ ЗАГРУЗКИ (Задание 1)
        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mLoadingTask != null && !mLoadingTask.isCancelled()) {
                    mLoadingTask.cancel(true);
                    mResultText.setText("Загрузка отменена пользователем");
                    mStartLoadingButton.setEnabled(true);
                    mCancelLoadingButton.setEnabled(false);
                }
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");

        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    // AsyncTask с эмуляцией ошибки (Задание 2)
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        private Random mRandom = new Random();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) {
                        return "Загрузка прервана";
                    }

                    // Эмуляция задержки
                    Thread.sleep(mRandom.nextInt(100) + 50);

                    // Эмуляция ошибки сети (10% вероятность)
                    if (mRandom.nextInt(10) == 0) {
                        return "Ошибка сети! Не удалось загрузить данные";
                    }

                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            if (result.contains("Ошибка")) {
                Toast.makeText(BackgroundDemoActivity.this, result, Toast.LENGTH_LONG).show();
            }
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mLoadingTask = null;
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mLoadingTask = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null && !mLoadingTask.isCancelled()) {
            mLoadingTask.cancel(true);
        }
    }
}