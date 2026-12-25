package com.b4itravel.app.activity.esim;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.b4itravel.app.R;
import com.b4itravel.app.adapter.esim.PurchasedTopUpAdapter;
import com.b4itravel.app.databinding.ActivityEsimDetailBinding;
import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.repository.esim.EsimRepository;
import com.b4itravel.app.repository.esim.EsimRepositoryProvider;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

import java.util.List;

public class EsimDetailActivity extends BaseActivity {

    private ActivityEsimDetailBinding binding;
    private EsimRepository esimRepository;
    private EsimModel esimModel;
    private PurchasedTopUpAdapter purchasedTopUpAdapter;
    private String iccid = "";
    private final Handler qrHandler = new Handler(Looper.getMainLooper());
    private Runnable qrTimeoutRunnable;
    private String currentQrUrl;
    private String detailRef;
    private boolean detailsLoaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEsimDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setToolbarTheme();
        setScreenLayoutDirection();
        settvTitle(getString(R.string.esim_details));
        showBackButton();

        esimRepository = EsimRepositoryProvider.getEsimRepository();
        binding.llQrRetry.setOnClickListener(v -> retryQrCode());

        if (getIntent().hasExtra("esim")) {
            esimModel = (EsimModel) getIntent().getSerializableExtra("esim");
        }
        if (getIntent().hasExtra("iccid")) {
            iccid = getIntent().getStringExtra("iccid");
        }

        if (esimModel != null) {
            displayEsimDetails(esimModel);
            String targetRef = esimModel.id != null ? esimModel.id : esimModel.iccid;
            if (targetRef != null && !targetRef.isEmpty()) {
                detailRef = targetRef;
                loadEsimDetailsByIccid(targetRef);
            }
        } else if (iccid != null && !iccid.isEmpty()) {
            detailRef = iccid;
            loadEsimDetailsByIccid(iccid);
        } else {
            Toast.makeText(this, getString(R.string.esim_info_not_available), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadEsimDetailsByIccid(String targetIccid) {
        esimRepository.getEsimDetails(targetIccid, new EsimRepository.Callback<EsimModel>() {
            @Override
            public void onSuccess(EsimModel result) {
                esimModel = result;
                detailsLoaded = true;
                displayEsimDetails(result);
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                Toast.makeText(EsimDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                if (!detailsLoaded) {
                    showQrRetry();
                }
            }
        });
    }

    private void displayEsimDetails(EsimModel esim) {
        this.iccid = esim.iccid;

        int secondColor = Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR));

        binding.tvPackageTitle.setText(esim.packageName);
        binding.tvDetailIccid.setText(esim.getDisplayIccid());
        binding.tvDetailIccid.setTextColor(secondColor);
        binding.tvLpa.setText(esim.lpa != null ? esim.lpa : getString(R.string.not_available));
        binding.tvMatchingId.setText(esim.matchingId != null ? esim.matchingId : getString(R.string.not_available));
        binding.tvApnValue.setText(isMissingValue(esim.apnValue) ? "--" : esim.apnValue);

        // Copy icon tinting
        binding.ivCopyIccid.setColorFilter(secondColor);
        binding.ivCopyLpa.setColorFilter(secondColor);
        binding.ivCopyMatchingId.setColorFilter(secondColor);
        binding.ivCopyApn.setColorFilter(secondColor);

        // Tint Buttons
        if (binding.btnCheckBalance.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnCheckBalance.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnCheckBalance.setBackground(wrapped);
        }
        if (binding.btnInstallAndroid.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnInstallAndroid.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnInstallAndroid.setBackground(wrapped);
        }
        if (binding.btnInstallIos.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnInstallIos.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnInstallIos.setBackground(wrapped);
        }
        if (binding.btnBottomTopUp.getBackground() != null) {
            Drawable wrapped = DrawableCompat.wrap(binding.btnBottomTopUp.getBackground().mutate());
            DrawableCompat.setTint(wrapped, secondColor);
            binding.btnBottomTopUp.setBackground(wrapped);
        }

        loadQrCode(esim.qrCodeUrl);

        // Operator Info
        if (esim.operatorInfo != null) {
            StringBuilder op = new StringBuilder();
            op.append(getString(R.string.operator_prefix, esim.operatorInfo.name)).append("\n");
            if (esim.operatorInfo.supportedNetworks != null) {
                op.append(getString(R.string.networks_prefix, String.join(", ", esim.operatorInfo.supportedNetworks))).append("\n");
            }
            if (esim.operatorInfo.supportedCountries != null) {
                op.append(getString(R.string.countries_prefix, String.join(", ", esim.operatorInfo.supportedCountries))).append("\n");
            }
            if (esim.operatorInfo.networkTechnology != null) {
                op.append(getString(R.string.technology_prefix, esim.operatorInfo.networkTechnology));
            }
            binding.tvOperatorDetails.setText(op.toString());
        } else {
            binding.tvOperatorDetails.setText(getString(R.string.operator_info_unavailable));
        }

        // QR Instructions
        if (esim.qrInstructions != null && !esim.qrInstructions.isEmpty()) {
            StringBuilder sb = new StringBuilder(getString(R.string.qr_scan_note)).append("\n");
            for (int i = 0; i < esim.qrInstructions.size(); i++) {
                sb.append(i + 1).append(". ").append(esim.qrInstructions.get(i)).append("\n");
            }
            binding.tvQrInstructions.setText(sb.toString().trim());
        }

        // Manual Instructions
        if (esim.manualInstructions != null && !esim.manualInstructions.isEmpty()) {
            StringBuilder sb = new StringBuilder(getString(R.string.manual_setup_note)).append("\n");
            for (int i = 0; i < esim.manualInstructions.size(); i++) {
                sb.append(i + 1).append(". ").append(esim.manualInstructions.get(i)).append("\n");
            }
            binding.tvManualInstructions.setText(sb.toString().trim());
        }

        // Copy buttons
        binding.ivCopyIccid.setOnClickListener(v -> copyToClipboard("ICCID", esim.iccid));
        binding.ivCopyLpa.setOnClickListener(v -> copyToClipboard("LPA", esim.lpa));
        binding.ivCopyMatchingId.setOnClickListener(v -> copyToClipboard("Matching ID", esim.matchingId));
        binding.ivCopyApn.setOnClickListener(v -> {
            if (isMissingValue(esim.apnValue)) return;
            copyToClipboard("APN Value", esim.apnValue);
        });

        // Check Balance Click
        binding.btnCheckBalance.setOnClickListener(v -> {
            Intent intent = new Intent(this, EsimUsageActivity.class);
            intent.putExtra("iccid", esim.id);
            if (esim.iccid != null && !esim.iccid.trim().isEmpty()
                    && !"null".equalsIgnoreCase(esim.iccid.trim())
                    && !esim.iccid.equals(esim.id)) {
                intent.putExtra("real_iccid", esim.iccid);
            }
            startActivity(intent);
        });

        binding.btnInstallAndroid.setOnClickListener(v -> openInstallUrl(esim.installLinkAndroid));
        binding.btnInstallIos.setOnClickListener(v -> openInstallUrl(esim.installLinkIos));

        // Top Up Button
        if (esim.isTopUpEligible) {
            binding.btnBottomTopUp.setVisibility(View.VISIBLE);
            binding.btnBottomTopUp.setOnClickListener(v -> {
                Intent intent = new Intent(this, TopUpDetailActivity.class);
                intent.putExtra("iccid", esim.id);
                intent.putExtra("esim", esim);
                startActivity(intent);
            });
        } else {
            binding.btnBottomTopUp.setVisibility(View.GONE);
        }

        // Purchased Top-Ups List
        loadPurchasedTopUps(esim.iccid);
    }

    private void loadPurchasedTopUps(String targetIccid) {
        purchasedTopUpAdapter = new PurchasedTopUpAdapter(this);
        binding.rvPurchasedTopUps.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPurchasedTopUps.setAdapter(purchasedTopUpAdapter);

        esimRepository.getPurchasedTopUps(targetIccid, new EsimRepository.Callback<List<PurchasedTopUpModel>>() {
            @Override
            public void onSuccess(List<PurchasedTopUpModel> result) {
                if (result != null && !result.isEmpty()) {
                    binding.tvPurchasedTopUpsHeader.setVisibility(View.VISIBLE);
                    binding.rvPurchasedTopUps.setVisibility(View.VISIBLE);
                    purchasedTopUpAdapter.setItems(result);
                } else {
                    binding.tvPurchasedTopUpsHeader.setVisibility(View.GONE);
                    binding.rvPurchasedTopUps.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                binding.tvPurchasedTopUpsHeader.setVisibility(View.GONE);
                binding.rvPurchasedTopUps.setVisibility(View.GONE);
            }
        });
    }

    private void openInstallUrl(String url) {
        if (url == null || url.trim().isEmpty() || "null".equalsIgnoreCase(url.trim())) {
            Toast.makeText(this, getString(R.string.url_not_found), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())));
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.url_not_found), Toast.LENGTH_SHORT).show();
        }
    }

    private void retryQrCode() {
        if (!detailsLoaded && detailRef != null && !detailRef.isEmpty()) {
            showQrLoading();
            loadEsimDetailsByIccid(detailRef);
            return;
        }
        loadQrCode(currentQrUrl);
    }

    private void loadQrCode(String qrUrl) {
        currentQrUrl = qrUrl;
        if (qrTimeoutRunnable != null) qrHandler.removeCallbacks(qrTimeoutRunnable);
        Glide.with(this).clear(binding.ivQrCode);
        showQrLoading();

        if (qrUrl == null || qrUrl.trim().isEmpty() || "null".equalsIgnoreCase(qrUrl.trim())) {
            if (detailsLoaded) {
                showQrRetry();
            }
            return;
        }

        qrTimeoutRunnable = this::showQrRetry;
        qrHandler.postDelayed(qrTimeoutRunnable, 30000);

        Glide.with(this)
                .load(qrUrl)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        qrHandler.removeCallbacks(qrTimeoutRunnable);
                        showQrRetry();
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        qrHandler.removeCallbacks(qrTimeoutRunnable);
                        showQrImage();
                        return false;
                    }
                })
                .into(binding.ivQrCode);
    }

    private void showQrLoading() {
        binding.ivQrCode.setVisibility(View.INVISIBLE);
        binding.ivQrCode.setImageDrawable(null);
        binding.pbQrLoading.setVisibility(View.VISIBLE);
        binding.llQrRetry.setVisibility(View.GONE);
    }

    private void showQrImage() {
        binding.pbQrLoading.setVisibility(View.GONE);
        binding.llQrRetry.setVisibility(View.GONE);
        binding.ivQrCode.setVisibility(View.VISIBLE);
    }

    private void showQrRetry() {
        binding.ivQrCode.setVisibility(View.INVISIBLE);
        binding.ivQrCode.setImageDrawable(null);
        binding.pbQrLoading.setVisibility(View.GONE);
        binding.llQrRetry.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (qrTimeoutRunnable != null) qrHandler.removeCallbacks(qrTimeoutRunnable);
        super.onDestroy();
    }

    private boolean isMissingValue(String value) {
        return value == null || value.trim().isEmpty() || "null".equalsIgnoreCase(value.trim());
    }

    private void copyToClipboard(String label, String value) {
        if (value == null || value.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, value);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, label + " " + getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show();
        }
    }
}
