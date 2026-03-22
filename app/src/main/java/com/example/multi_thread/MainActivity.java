package com.example.multi_thread;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private ExecutorService executorService;
    private Handler mainHandler;
    private TextView tvCounter;
    private Button btnStart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ View
        tvCounter = findViewById(R.id.tv_counter);
        btnStart = findViewById(R.id.btn_start);

        // Khởi tạo ExecutorService và Handler
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        btnStart.setOnClickListener(v -> startCounting());
    }

    private void startCounting() {
        // Vô hiệu hóa nút để tránh bấm nhiều lần khi đang chạy
        btnStart.setEnabled(false);
        tvCounter.setText("0");

        executorService.execute(() -> {
            for (int i = 1; i <= 10; i++) {
                final int currentVal = i;
                try {
                    // Nghỉ 1 giây
                    Thread.sleep(1000);

                    // Cập nhật TextView trên UI Thread
                    mainHandler.post(() -> tvCounter.setText(String.valueOf(currentVal)));

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            // Khi đếm xong, hiển thị Toast và bật lại nút bấm
            mainHandler.post(() -> {
                Toast.makeText(MainActivity.this, "Đã đếm xong!", Toast.LENGTH_SHORT).show();
                btnStart.setEnabled(true);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Giải phóng tài nguyên
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}