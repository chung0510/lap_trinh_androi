package com.example.smartbox;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartbox.api.ApiService;
import com.example.smartbox.api.Order;
import com.example.smartbox.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;

import java.util.List;
import java.util.ArrayList;

public class NhapMaTuActivity extends AppCompatActivity {

    private static final String LOCKER_ID = "HN001";

    EditText edtCode;
    TextView tvError;
    Spinner spinnerSlot;
    Button btnMoTu;
    StringBuilder code = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nhap_ma_tu);

        edtCode = findViewById(R.id.edtCode);
        tvError = findViewById(R.id.tvError);
        spinnerSlot = findViewById(R.id.spinnerSlot);
        btnMoTu = findViewById(R.id.btnMoTu);

        setupButton(R.id.btn1, "1");
        setupButton(R.id.btn2, "2");
        setupButton(R.id.btn3, "3");
        setupButton(R.id.btn4, "4");
        setupButton(R.id.btn5, "5");
        setupButton(R.id.btn6, "6");
        setupButton(R.id.btn7, "7");
        setupButton(R.id.btn8, "8");
        setupButton(R.id.btn9, "9");
        setupButton(R.id.btn0, "0");

        Button btnDelete = findViewById(R.id.btnDelete);

        btnDelete.setOnClickListener(v -> {
            if (code.length() > 0) {
                code.deleteCharAt(code.length() - 1);
                edtCode.setText(code.toString());
                spinnerSlot.setAdapter(null);
                tvError.setText("");
            }
        });

        btnMoTu.setOnClickListener(v -> {
            if (spinnerSlot.getSelectedItem() == null) {
                tvError.setText("Vui lòng nhập mã tủ hợp lệ");
                return;
            }

            Order order = new Order();
            order.setLockerCode(code.toString());
            order.setSelectedSlot(spinnerSlot.getSelectedItem().toString());
            order.setLockerId(LOCKER_ID);

            ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

            apiService.checkLocker(order).enqueue(new Callback<Boolean>() {
                @Override
                public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Boolean success = response.body();
                        if (success) {
                            startActivity(new Intent(NhapMaTuActivity.this, MainActivity.class));
                            finish();
                        } else {
                            tvError.setText("Sai mã hoặc tủ đang bị vô hiệu hóa");
                        }
                    } else {
                        tvError.setText("Lỗi server");
                    }

                }

                @Override
                public void onFailure(Call<Boolean> call, Throwable t) {
                    tvError.setText("Lỗi kết nối");
                }
            });
        });

        // Check trạng thái tủ ngay khi vào màn hình
        checkLockerStatus();
    }

    private void checkLockerStatus() {
        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getAvailableSlotsByLocker(LOCKER_ID).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                // Nếu trả về rỗng → tủ bị vô hiệu hóa
                if (response.body() == null || response.body().isEmpty()) {
                    tvError.setText("Tủ đang bị vô hiệu hóa");
                    btnMoTu.setEnabled(false);
                    btnMoTu.setClickable(false);
                    btnMoTu.setFocusable(false);
                    btnMoTu.setAlpha(0.5f);
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                tvError.setText("Lỗi kết nối");
            }
        });
    }

    private void setupButton(int id, String number) {
        Button btn = findViewById(id);
        btn.setOnClickListener(v -> {
            if (!btnMoTu.isEnabled()) return; // Tủ đang bị vô hiệu hóa, không cho nhập

            code.append(number);
            edtCode.setText(code.toString());
            tvError.setText("");
            if (code.length() == 4) {
                loadSlotsByLockerCode(code.toString());
            }
        });
    }

    private void loadSlotsByLockerCode(String lockerCode) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getOrderByLockerCode(lockerCode, LOCKER_ID)
                .enqueue(new Callback<Order>() {
                    @Override
                    public void onResponse(Call<Order> call, Response<Order> response) {
                        if (response.body() == null) {
                            tvError.setText("Không tìm thấy mã (hoặc không thuộc tủ này)");
                            spinnerSlot.setAdapter(null);
                            return;
                        }
                        List<String> slots = response.body().getSlots();
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                NhapMaTuActivity.this,
                                android.R.layout.simple_spinner_dropdown_item,
                                slots);
                        spinnerSlot.setAdapter(adapter);
                        tvError.setText("");
                    }

                    @Override
                    public void onFailure(Call<Order> call, Throwable t) {
                        tvError.setText("Lỗi kết nối");
                    }
                });
    }
}