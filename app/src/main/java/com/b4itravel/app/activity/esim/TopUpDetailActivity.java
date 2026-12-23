package com.b4itravel.app.activity.esim;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Toast;

import androidx.core.graphics.drawable.DrawableCompat;

import com.b4itravel.app.R;
import com.b4itravel.app.databinding.ActivityTopupDetailBinding;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.repository.esim.TopUpRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

public class TopUpDetailActivity extends BaseActivity {

    private ActivityTopupDetailBinding binding;
    private TopUpRepository topUpRepository;
    private TopUpPackageModel packageModel;
    private EsimModel esimModel;
    private String iccid = "";
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTopupDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        topUpRepository = EsimRepositoryProvider.getTopUpRepository();

        if (getIntent().hasExtra("package")) {
            packageModel = (TopUpPackageModel) getIntent().getSerializableExtra("package");
        }
        if (getIntent().hasExtra("esim")) {
            esimModel = (EsimModel) getIntent().getSerializableExtra("esim");
        }
        if (getIntent().hasExtra("iccid")) {
            iccid = getIntent().getStringExtra("iccid");
        }

        if (packageModel == null) {
            // Default dummy package if navigated directly
            packageModel = new TopUpPackageModel("topup_102", 802, "Top up: 2 GB – 15 days", "2 GB", "15 days", "N/A", "N/A", "$7.00", "$", true);
        }

        if (iccid == null || iccid.isEmpty()) {
            iccid = esimModel != null ? esimModel.iccid : "89852350925012399483";
        }

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(packageModel.packageName != null ? packageModel.packageName : getString(R.string.top_up));
        showBackButton();

        displayProductDetails();
        setupQuantityControls();

        binding.btnAddToCart.setOnClickListener(v -> proceedToCheckout());
    }

    private void displayProductDetails() {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        binding.tvTargetIccid.setText(iccid);
        binding.tvTargetIccid.setTextColor(secondColor);

        binding.ivProductGraphic.setColorFilter(secondColor);

        binding.tvProductTitle.setText(packageModel.packageName);

        binding.tvProductPrice.setText(packageModel.price);
        binding.tvProductPrice.setTextColor(secondColor);

        binding.tvSummaryData.setText(packageModel.dataAllowance);
        binding.tvSummaryValidity.setText(packageModel.validity);

        binding.tvSummaryTotal.setText(packageModel.price);
        binding.tvSummaryTotal.setTextColor(secondColor);

        if (binding.btnAddToCart.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnAddToCart.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnAddToCart.setBackground(wrapped);
        }
    }

    private void setupQuantityControls() {
        binding.tvQuantity.setText(String.valueOf(quantity));

        binding.ivPlus.setOnClickListener(v -> {
            quantity++;
            binding.tvQuantity.setText(String.valueOf(quantity));
        });

        binding.ivMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                binding.tvQuantity.setText(String.valueOf(quantity));
            }
        });
    }

    private void proceedToCheckout() {
        showProgress("");
        topUpRepository.prepareTopUpCart(iccid, packageModel.productId, packageModel.packageId, new TopUpRepository.Callback<String>() {
            @Override
            public void onSuccess(String checkoutUrl) {
                dismissProgress();
                Toast.makeText(TopUpDetailActivity.this, getString(R.string.topup_cart_prepared_successfully), Toast.LENGTH_SHORT).show();

                // Launch TopUpStatusActivity
                Intent intent = new Intent(TopUpDetailActivity.this, TopUpStatusActivity.class);
                intent.putExtra("order_id", "203761");
                intent.putExtra("iccid", iccid);
                intent.putExtra("status", "success");
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                dismissProgress();
                Toast.makeText(TopUpDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
