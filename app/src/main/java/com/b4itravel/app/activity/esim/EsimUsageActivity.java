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
import com.google.android.material.tabs.TabLayout;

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
        // Title: Check Balance & Top-Up
        settvTitle(getString(R.string.check_balance_and_topup));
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
        setupTabListener();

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

        // Check Balance Flow visibility
        if (iccid != null && !iccid.isEmpty()) {
            binding.etIccidInput.setText(iccid);
            binding.cvEnterIccid.setVisibility(View.GONE);
            binding.llUsageContent.setVisibility(View.VISIBLE);
            loadUsageData(iccid);
            loadTopUpPackages(iccid);
        } else {
            binding.cvEnterIccid.setVisibility(View.VISIBLE);
            binding.llUsageContent.setVisibility(View.GONE);
        }
    }

    private void applyDynamicThemeColors() {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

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

    private void setupTabListener() {
        binding.tabUsage.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                scrollToCard(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                scrollToCard(tab.getPosition());
            }
        });
    }

    private void scrollToCard(int position) {
        if (position == 0 && binding.cvDataUsage != null) {
            binding.nsvUsage.post(() -> binding.nsvUsage.smoothScrollTo(0, binding.cvDataUsage.getTop()));
        } else if (position == 1 && binding.cvVoiceUsage != null) {
            binding.nsvUsage.post(() -> binding.nsvUsage.smoothScrollTo(0, binding.cvVoiceUsage.getTop()));
        } else if (position == 2 && binding.cvTextUsage != null) {
            binding.nsvUsage.post(() -> binding.nsvUsage.smoothScrollTo(0, binding.cvTextUsage.getTop()));
        }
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
        // Setup Mobile TabBar dynamically
        binding.tabUsage.removeAllTabs();

        binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_data));

        boolean hasVoice = !usage.isDataOnly && !"0 mins".equals(usage.totalVoice) && usage.totalVoice != null && !usage.totalVoice.isEmpty();
        boolean hasSMS = !usage.isDataOnly && !"0 texts".equals(usage.totalText) && usage.totalText != null && !usage.totalText.isEmpty();

        if (hasVoice) {
            binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_voice));
            binding.cvVoiceUsage.setVisibility(View.VISIBLE);
        } else {
            binding.cvVoiceUsage.setVisibility(View.GONE);
        }

        if (hasSMS) {
            binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_sms));
            binding.cvTextUsage.setVisibility(View.VISIBLE);
        } else {
            binding.cvTextUsage.setVisibility(View.GONE);
        }

        // Always show Data Usage Card
        binding.cvDataUsage.setVisibility(View.VISIBLE);

        // Hide TabBar if data-only
        if (!hasVoice && !hasSMS) {
            binding.tabUsage.setVisibility(View.GONE);
        } else {
            binding.tabUsage.setVisibility(View.VISIBLE);
        }

        // 1. Data Usage Card (Orange #EE6C37)
        binding.tvRemainingData.setText(usage.remainingData != null ? usage.remainingData : "0.00 GB");
        binding.tvUsedData.setText(usage.usedData != null ? usage.usedData : "0.00 GB");
        binding.tvTotalData.setText(usage.totalData != null ? usage.totalData : "0.00 GB");
        binding.tvDataExpiry.setText(usage.expiryDate != null ? usage.expiryDate : getString(R.string.not_applicable));

        // 2. Voice Usage Card (Red #E64A38)
        binding.tvRemainingVoice.setText(usage.remainingVoice != null ? usage.remainingVoice : "0 mins");
        binding.tvUsedVoice.setText(usage.usedVoice != null ? usage.usedVoice : "0 mins");
        binding.tvTotalVoice.setText(usage.totalVoice != null ? usage.totalVoice : "0 mins");
        binding.tvVoiceExpiry.setText(usage.expiryDate != null ? usage.expiryDate : getString(R.string.not_applicable));

        // 3. SMS Usage Card (Yellow #F2A73B)
        binding.tvRemainingText.setText(usage.remainingText != null ? usage.remainingText : "0 texts");
        binding.tvUsedText.setText(usage.usedText != null ? usage.usedText : "0 texts");
        binding.tvTotalText.setText(usage.totalText != null ? usage.totalText : "0 texts");
        binding.tvTextExpiry.setText(usage.expiryDate != null ? usage.expiryDate : getString(R.string.not_applicable));

        // Select Data Tab by default
        if (binding.tabUsage.getTabCount() > 0) {
            TabLayout.Tab tab = binding.tabUsage.getTabAt(0);
            if (tab != null) {
                tab.select();
            }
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
