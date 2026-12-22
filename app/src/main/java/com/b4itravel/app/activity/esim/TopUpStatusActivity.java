package com.b4itravel.app.activity.esim;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.b4itravel.app.R;
import com.b4itravel.app.databinding.ActivityTopupStatusBinding;
import com.b4itravel.app.model.esim.TopUpOrderModel;
import com.b4itravel.app.repository.esim.TopUpRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

public class TopUpStatusActivity extends BaseActivity {

    private ActivityTopupStatusBinding binding;
    private TopUpRepository topUpRepository;
    private String orderId = "203761";
    private String statusType = "success";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopupStatusBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(getString(R.string.topup_status));
        showBackButton();

        topUpRepository = EsimRepositoryProvider.getTopUpRepository();

        if (getIntent().hasExtra("order_id")) {
            orderId = getIntent().getStringExtra("order_id");
        }
        if (getIntent().hasExtra("status")) {
            statusType = getIntent().getStringExtra("status");
        }

        loadOrderStatus(orderId);

        binding.btnBackToEsims.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyEsimsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void loadOrderStatus(String targetOrderId) {
        showProgress("");
        topUpRepository.getTopUpOrderStatus(targetOrderId, new TopUpRepository.Callback<TopUpOrderModel>() {
            @Override
            public void onSuccess(TopUpOrderModel order) {
                dismissProgress();
                displayOrderStatus(order);
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                dismissProgress();
                Toast.makeText(TopUpStatusActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrderStatus(TopUpOrderModel order) {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        binding.tvStatusOrderNo.setText(String.format("#%s", order.orderId));
        binding.tvStatusIccid.setText(order.iccid);
        binding.tvStatusIccid.setTextColor(secondColor);
        binding.tvStatusProvisioning.setText(order.provisioningStatus);

        if (binding.btnBackToEsims.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnBackToEsims.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnBackToEsims.setBackground(wrapped);
        }

        if ("failed".equalsIgnoreCase(statusType) || "Failed".equalsIgnoreCase(order.provisioningStatus)) {
            binding.ivStatusIcon.setImageResource(R.drawable.ic_close);
            binding.ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.red));
            binding.tvStatusTitle.setText(getString(R.string.topup_failed));
            binding.tvStatusMessage.setText(order.statusMessage != null ? order.statusMessage : "Unable to complete top-up purchase.");
            binding.btnBackToEsims.setText(getString(R.string.retry));
        } else if ("pending".equalsIgnoreCase(statusType) || "Pending".equalsIgnoreCase(order.provisioningStatus)) {
            binding.ivStatusIcon.setImageResource(R.drawable.ic_money);
            binding.ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.yello));
            binding.tvStatusTitle.setText(getString(R.string.topup_pending));
            binding.tvStatusMessage.setText(order.statusMessage != null ? order.statusMessage : "Payment processing. Airalo provisioning in progress...");
        } else if ("cancelled".equalsIgnoreCase(statusType)) {
            binding.ivStatusIcon.setImageResource(R.drawable.ic_close);
            binding.ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.gray_dark));
            binding.tvStatusTitle.setText(getString(R.string.topup_cancelled));
            binding.tvStatusMessage.setText("Checkout was cancelled.");
        } else {
            // Success state
            binding.ivStatusIcon.setImageResource(R.drawable.ic_check);
            binding.ivStatusIcon.setColorFilter(ContextCompat.getColor(this, R.color.green));
            binding.tvStatusTitle.setText(getString(R.string.topup_successful));
            binding.tvStatusMessage.setText(order.statusMessage != null ? order.statusMessage : "Top-up package successfully activated on your eSIM!");
        }
    }
}
