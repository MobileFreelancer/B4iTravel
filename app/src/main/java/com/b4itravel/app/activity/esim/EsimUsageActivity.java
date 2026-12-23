package com.b4itravel.app.activity.esim;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.b4itravel.app.R;
import com.b4itravel.app.adapter.esim.TopUpPackageAdapter;
import com.b4itravel.app.databinding.ActivityEsimUsageBinding;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.repository.esim.EsimRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;

import java.util.List;

public class EsimUsageActivity extends BaseActivity {

    private ActivityEsimUsageBinding binding;
    private EsimRepository repository;
    private TopUpPackageAdapter topUpAdapter;
    private String iccid = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEsimUsageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(getString(R.string.usage));
        showBackButton();

        applyDynamicThemeColors();

        repository = EsimRepositoryProvider.getEsimRepository();

        if (getIntent().hasExtra("iccid")) {
            String incomingIccid = getIntent().getStringExtra("iccid");
            if (incomingIccid != null && !incomingIccid.trim().isEmpty()) {
                iccid = incomingIccid.trim();
            }
        }

        setupTopUpRecyclerView();

        binding.btnCheckBalanceSubmit.setOnClickListener(v -> {
            String enteredIccid = binding.etIccidInput.getText().toString().trim();
            if (enteredIccid.isEmpty()) {
                Toast.makeText(this, getString(R.string.please_enter_iccid), Toast.LENGTH_SHORT).show();
            } else {
                iccid = enteredIccid;
                binding.llUsageContent.setVisibility(View.VISIBLE);
                loadUsageData(iccid);
                loadTopUpPackages(iccid);
            }
        });

        binding.swipeRefreshUsage.setOnRefreshListener(() -> {
            if (!iccid.isEmpty() && binding.llUsageContent.getVisibility() == View.VISIBLE) {
                loadUsageData(iccid);
                loadTopUpPackages(iccid);
            } else {
                binding.swipeRefreshUsage.setRefreshing(false);
            }
        });

        // Requirement 3: Check Balance Flow visibility
        if (iccid != null && !iccid.isEmpty()) {
            binding.etIccidInput.setText(iccid);
            binding.llUsageContent.setVisibility(View.VISIBLE);
            loadUsageData(iccid);
            loadTopUpPackages(iccid);
        } else {
            binding.llUsageContent.setVisibility(View.GONE);
        }
    }

    private void applyDynamicThemeColors() {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        binding.ivDataIcon.setColorFilter(secondColor);
        binding.ivVoiceIcon.setColorFilter(secondColor);
        binding.ivTextIcon.setColorFilter(secondColor);

        if (binding.btnCheckBalanceSubmit.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnCheckBalanceSubmit.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnCheckBalanceSubmit.setBackground(wrapped);
        }
    }

    private void setupTopUpRecyclerView() {
        topUpAdapter = new TopUpPackageAdapter(this, iccid);
        binding.rvTopUpPackages.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvTopUpPackages.setAdapter(topUpAdapter);
    }

    private void loadUsageData(String targetIccid) {
        repository.getUsage(targetIccid, new EsimRepository.Callback<EsimUsageModel>() {
            @Override
            public void onSuccess(EsimUsageModel result) {
                binding.swipeRefreshUsage.setRefreshing(false);
                displayUsage(result);
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                binding.swipeRefreshUsage.setRefreshing(false);
                Toast.makeText(EsimUsageActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUsage(EsimUsageModel usage) {
        // Data Usage
        binding.tvRemainingData.setText(usage.remainingData != null ? usage.remainingData : "0.00 GB");
        binding.tvUsedData.setText(usage.usedData != null ? usage.usedData : "0.00 GB");
        binding.tvTotalData.setText(usage.totalData != null ? usage.totalData : "0.00 GB");
        binding.tvDataExpiry.setText(usage.expiryDate != null ? usage.expiryDate : getString(R.string.not_applicable));

        // Voice Usage (Hide for data-only)
        if (usage.isDataOnly || "0 mins".equals(usage.totalVoice)) {
            binding.cvVoiceUsage.setVisibility(View.GONE);
        } else {
            binding.cvVoiceUsage.setVisibility(View.VISIBLE);
            binding.tvRemainingVoice.setText(usage.remainingVoice);
            binding.tvUsedVoice.setText(usage.usedVoice);
            binding.tvTotalVoice.setText(usage.totalVoice);
            binding.tvVoiceExpiry.setText(usage.expiryDate);
        }

        // Text Usage (Hide for data-only)
        if (usage.isDataOnly || "0 texts".equals(usage.totalText)) {
            binding.cvTextUsage.setVisibility(View.GONE);
        } else {
            binding.cvTextUsage.setVisibility(View.VISIBLE);
            binding.tvRemainingText.setText(usage.remainingText);
            binding.tvUsedText.setText(usage.usedText);
            binding.tvTotalText.setText(usage.totalText);
            binding.tvTextExpiry.setText(usage.expiryDate);
        }
    }

    private void loadTopUpPackages(String targetIccid) {
        topUpAdapter = new TopUpPackageAdapter(this, targetIccid);
        binding.rvTopUpPackages.setAdapter(topUpAdapter);

        repository.getTopUpPackages(targetIccid, new EsimRepository.Callback<List<TopUpPackageModel>>() {
            @Override
            public void onSuccess(List<TopUpPackageModel> result) {
                if (result != null && !result.isEmpty()) {
                    topUpAdapter.setPackages(result);
                    binding.rvTopUpPackages.setVisibility(View.VISIBLE);
                } else {
                    binding.rvTopUpPackages.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                binding.rvTopUpPackages.setVisibility(View.GONE);
            }
        });
    }
}
