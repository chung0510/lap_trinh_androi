package com.example.smartbox;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.smartbox.api.ApiService;
import com.example.smartbox.api.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String LOCKER_ID = "HN001";

    Button btnNhapMa, btnThueTu;
    TextView tvLockerStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnNhapMa = findViewById(R.id.btnNhapMa);
        btnThueTu = findViewById(R.id.btnThueTu);
        tvLockerStatus = findViewById(R.id.tvLockerStatus);

        btnNhapMa.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, NhapMaTuActivity.class));
            overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        btnThueTu.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ThueTuActivity.class));
            overridePendingTransition(
                    android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkLockerStatus();
    }

    private void checkLockerStatus() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getAvailableSlotsByLocker(LOCKER_ID).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                boolean isActive = response.body() != null;

                checkLockerActiveStatus();
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkLockerActiveStatus() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getLockerStatus(LOCKER_ID).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                boolean isActive = response.isSuccessful()
                        && response.body() != null
                        && response.body();

                runOnUiThread(() -> {
                    if (isActive) {
                        // Tủ đang hoạt động bình thường
                        btnNhapMa.setEnabled(true);
                        btnNhapMa.setClickable(true);
                        btnNhapMa.setAlpha(1.0f);

                        btnThueTu.setEnabled(true);
                        btnThueTu.setClickable(true);
                        btnThueTu.setAlpha(1.0f);

                        tvLockerStatus.setVisibility(View.GONE);
                    } else {
                        // Tủ đang bị vô hiệu hóa
                        btnNhapMa.setEnabled(false);
                        btnNhapMa.setClickable(false);
                        btnNhapMa.setFocusable(false);
                        btnNhapMa.setAlpha(0.4f);

                        btnThueTu.setEnabled(false);
                        btnThueTu.setClickable(false);
                        btnThueTu.setFocusable(false);
                        btnThueTu.setAlpha(0.4f);

                        tvLockerStatus.setVisibility(View.VISIBLE);
                        tvLockerStatus.setText("Tủ đang bị vô hiệu hóa\nVui lòng quay lại sau");
                    }
                });
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
            }
        });
    }
}