package com.b4itravel.app.activity.esim;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.b4itravel.app.R;
import com.b4itravel.app.adapter.esim.TopUpPackageAdapter;
import com.b4itravel.app.databinding.ActivityEsimUsageBinding;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.repository.esim.EsimRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;
import com.b4itravel.app.utils.RequestParamUtils;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class EsimUsageActivity extends BaseActivity {

    private ActivityEsimUsageBinding binding;
    private EsimRepository repository;
    private TopUpPackageAdapter topUpAdapter;
    private String iccid = "";
    private String knownRef = "";
    private String knownIccid = "";
    private boolean usageReady;
    private boolean topUpsReady;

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

        binding.btnCheckBalanceSubmit.setOnClickListener(v -> checkEnteredIccid());
        binding.tvRefreshUsage.setOnClickListener(v -> {
            if (!iccid.isEmpty()) {
                loadBalanceForRef(iccid);
            }
        });
        binding.etIccidInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                checkEnteredIccid();
                return true;
            }
            return false;
        });

        binding.swipeRefreshUsage.setOnRefreshListener(() -> {
            if (!iccid.isEmpty() && binding.llUsageContent.getVisibility() == View.VISIBLE) {
                loadUsageData(iccid);
                loadTopUpPackages(iccid);
            } else {
                binding.swipeRefreshUsage.setRefreshing(false);
            }
        });

        binding.cvEnterIccid.setVisibility(View.VISIBLE);
        binding.llUsageContent.setVisibility(View.GONE);

        if (getIntent().hasExtra("real_iccid")) {
            String incomingRealIccid = getIntent().getStringExtra("real_iccid");
            if (incomingRealIccid != null && !incomingRealIccid.trim().isEmpty()
                    && !"null".equalsIgnoreCase(incomingRealIccid.trim())) {
                knownIccid = incomingRealIccid.trim();
                binding.etIccidInput.setText(knownIccid);
            }
        }

        if (iccid != null && !iccid.isEmpty()) {
            knownRef = iccid;
            loadBalanceForRef(knownRef);
            prefillIccidFromDetails(knownRef);
        }
    }

    private void checkEnteredIccid() {
        String enteredIccid = digitsOnly(binding.etIccidInput.getText().toString());
        if (enteredIccid.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_enter_iccid), Toast.LENGTH_SHORT).show();
            return;
        }

        hideKeyboard();
        usageReady = false;
        topUpsReady = false;
        binding.llUsageContent.setVisibility(View.GONE);

        if (!knownRef.isEmpty() && enteredIccid.equals(digitsOnly(knownIccid))) {
            loadBalanceForRef(knownRef);
            return;
        }
        if (!knownRef.isEmpty() && enteredIccid.equals(digitsOnly(knownRef))) {
            loadBalanceForRef(knownRef);
            return;
        }

        resolveIccidThenLoad(enteredIccid);
    }

    private void prefillIccidFromDetails(String ref) {
        repository.getEsimDetails(ref, new EsimRepository.Callback<EsimModel>() {
            @Override
            public void onSuccess(EsimModel result) {
                if (result == null) return;
                if (result.id != null && !result.id.isEmpty()) {
                    knownRef = result.id;
                }
                if (result.iccid != null && !result.iccid.trim().isEmpty()
                        && !"null".equalsIgnoreCase(result.iccid.trim())) {
                    knownIccid = result.iccid.trim();
                    if (binding.etIccidInput.getText().toString().trim().isEmpty()) {
                        binding.etIccidInput.setText(knownIccid);
                    }
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                // Keep the ICCID field visible so the user can type and check.
            }
        });
    }

    private void resolveIccidThenLoad(String enteredIccid) {
        String customerId = getPreferences().getString(RequestParamUtils.ID, "");
        repository.getMyEsims(customerId, new EsimRepository.Callback<List<EsimModel>>() {
            @Override
            public void onSuccess(List<EsimModel> result) {
                if (result == null || result.isEmpty()) {
                    Toast.makeText(EsimUsageActivity.this, getString(R.string.iccid_not_found), Toast.LENGTH_SHORT).show();
                    return;
                }
                matchIccidInEsims(result, enteredIccid, 0);
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                Toast.makeText(EsimUsageActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void matchIccidInEsims(List<EsimModel> esims, String enteredIccid, int index) {
        if (index >= esims.size()) {
            Toast.makeText(this, getString(R.string.iccid_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        EsimModel esim = esims.get(index);
        String ref = esim.id != null && !esim.id.isEmpty() ? esim.id : esim.iccid;
        if (ref == null || ref.isEmpty()) {
            matchIccidInEsims(esims, enteredIccid, index + 1);
            return;
        }

        repository.getEsimDetails(ref, new EsimRepository.Callback<EsimModel>() {
            @Override
            public void onSuccess(EsimModel details) {
                if (details != null && enteredIccid.equals(digitsOnly(details.iccid))) {
                    knownRef = details.id != null && !details.id.isEmpty() ? details.id : ref;
                    knownIccid = details.iccid;
                    loadBalanceForRef(knownRef);
                    return;
                }
                matchIccidInEsims(esims, enteredIccid, index + 1);
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                matchIccidInEsims(esims, enteredIccid, index + 1);
            }
        });
    }

    private void loadBalanceForRef(String ref) {
        iccid = ref;
        usageReady = false;
        topUpsReady = false;
        binding.swipeRefreshUsage.setRefreshing(true);
        loadUsageData(ref);
        loadTopUpPackages(ref);
    }

    private String digitsOnly(String value) {
        if (value == null) return "";
        return value.replaceAll("[^0-9]", "");
    }

    private void applyDynamicThemeColors() {
        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        if (binding.btnCheckBalanceSubmit.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnCheckBalanceSubmit.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnCheckBalanceSubmit.setBackground(wrapped);
        }
        binding.tvRefreshUsage.setTextColor(secondColor);
        binding.swipeRefreshUsage.setColorSchemeColors(secondColor);
        binding.tabUsage.setSelectedTabIndicatorColor(secondColor);
        binding.tabUsage.setTabTextColors(Color.parseColor("#9E9E9E"), secondColor);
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
                showUsageCard(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                showUsageCard(tab.getPosition());
            }
        });
    }

    private void showUsageCard(int position) {
        binding.cvDataUsage.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        binding.cvVoiceUsage.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        binding.cvTextUsage.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
    }

    private String usageValue(String value) {
        if (value == null || value.trim().isEmpty() || "null".equalsIgnoreCase(value.trim())) {
            return getString(R.string.not_found);
        }
        return value;
    }

    private void loadUsageData(String targetIccid) {
        repository.getUsage(targetIccid, new EsimRepository.Callback<EsimUsageModel>() {
            @Override
            public void onSuccess(EsimUsageModel result) {
                binding.swipeRefreshUsage.setRefreshing(false);
                usageReady = true;
                displayUsage(result);
                updateContentVisibility();
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                binding.swipeRefreshUsage.setRefreshing(false);
                usageReady = false;
                updateContentVisibility();
                Toast.makeText(EsimUsageActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUsage(EsimUsageModel usage) {
        binding.tabUsage.removeAllTabs();
        binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_data));
        binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_voice));
        binding.tabUsage.addTab(binding.tabUsage.newTab().setText(R.string.tab_sms));
        binding.tabUsage.setVisibility(View.VISIBLE);

        binding.tvRemainingData.setText(usageValue(usage.remainingData));
        binding.tvUsedData.setText(usageValue(usage.usedData));
        binding.tvTotalData.setText(usageValue(usage.totalData));
        binding.tvDataExpiry.setText(usageValue(usage.expiryDate));

        binding.tvRemainingVoice.setText(usageValue(usage.remainingVoice));
        binding.tvUsedVoice.setText(usageValue(usage.usedVoice));
        binding.tvTotalVoice.setText(usageValue(usage.totalVoice));
        binding.tvVoiceExpiry.setText(usageValue(usage.expiryDate));

        binding.tvRemainingText.setText(usageValue(usage.remainingText));
        binding.tvUsedText.setText(usageValue(usage.usedText));
        binding.tvTotalText.setText(usageValue(usage.totalText));
        binding.tvTextExpiry.setText(usageValue(usage.expiryDate));

        TabLayout.Tab tab = binding.tabUsage.getTabAt(0);
        if (tab != null) {
            tab.select();
        }
        showUsageCard(0);
    }

    private void updateContentVisibility() {
        binding.llUsageSection.setVisibility(usageReady ? View.VISIBLE : View.GONE);
        binding.llTopUpSection.setVisibility(topUpsReady ? View.VISIBLE : View.GONE);
        binding.llUsageContent.setVisibility((usageReady || topUpsReady) ? View.VISIBLE : View.GONE);
    }

    private void loadTopUpPackages(String targetIccid) {
        topUpAdapter = new TopUpPackageAdapter(this, targetIccid);
        binding.rvTopUpPackages.setAdapter(topUpAdapter);

        repository.getTopUpPackages(targetIccid, new EsimRepository.Callback<List<TopUpPackageModel>>() {
            @Override
            public void onSuccess(List<TopUpPackageModel> result) {
                if (result != null && !result.isEmpty()) {
                    topUpAdapter.setPackages(result);
                    topUpsReady = true;
                } else {
                    topUpsReady = false;
                }
                updateContentVisibility();
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                topUpsReady = false;
                updateContentVisibility();
            }
        });
    }
}
