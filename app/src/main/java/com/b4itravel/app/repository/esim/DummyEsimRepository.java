package com.b4itravel.app.repository.esim;

import android.os.Handler;
import android.os.Looper;

import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.OperatorModel;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DummyEsimRepository implements EsimRepository {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final int DELAY_MS = 600; // Simulate network latency

    @Override
    public void getMyEsims(String customerId, Callback<List<EsimModel>> callback) {
        handler.postDelayed(() -> {
            if (customerId == null || customerId.isEmpty()) {
                callback.onError("Customer authentication required.", "UNAUTHORIZED");
                return;
            }

            List<EsimModel> esims = new ArrayList<>();

            // Order #203760 - Active South Africa eSIM
            EsimModel esim1 = new EsimModel();
            esim1.id = "esim_101";
            esim1.orderId = "203760";
            esim1.orderDate = "January 30, 2026";
            esim1.orderStatus = "Completed";
            esim1.packageName = "South Africa eSIM - CellSA, 2 GB - 15 Days";
            esim1.iccid = "89852350925012399483";
            esim1.maskedIccid = "8985 2350 **** **** 9483";
            esim1.dataAllowance = "2.00 GB";
            esim1.validity = "15 Days";
            esim1.status = "Active";
            esim1.isTopUpEligible = true;
            esim1.qrCodeUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=LPA:1$wbg.prod.ondemandconnectivity.com$TJ5STAYMCZ01UDD4D";
            esim1.lpa = "wbg.prod.ondemandconnectivity.com";
            esim1.matchingId = "TJ5STAYMCZ01UDD4D";
            esim1.apnType = "Manual";
            esim1.apnValue = "globaldata";
            esim1.operatorInfo = new OperatorModel("CellSA South Africa", Arrays.asList("Vodacom", "MTN", "Cell C"), Arrays.asList("South Africa"), "4G / 5G");
            esim1.qrInstructions = Arrays.asList(
                    "Settings > Cellular/Mobile > Add Cellular/Mobile Plan.",
                    "Scan the displayed QR code.",
                    "Confirm eSIM plan details.",
                    "Label the eSIM (e.g. Travel South Africa).",
                    "Enable Data Roaming for this eSIM line."
            );
            esim1.manualInstructions = Arrays.asList(
                    "Settings > Cellular/Mobile > Add Cellular/Mobile Plan.",
                    "Manually enter SM-DP+ Address (LPA) and Activation Code.",
                    "Confirm eSIM plan details.",
                    "Label the eSIM.",
                    "Enable Data Roaming."
            );
            esim1.voiceAllowance = "0 mins";
            esim1.textAllowance = "0 texts";

            // Order #201482 - Multiple eSIMs under one order (SIM #1 & SIM #2)
            EsimModel esim2 = new EsimModel();
            esim2.id = "esim_102";
            esim2.orderId = "201482";
            esim2.orderDate = "December 12, 2025";
            esim2.orderStatus = "Completed";
            esim2.packageName = "Europe Regional eSIM - 5 GB - 30 Days";
            esim2.iccid = "89441100223344556677";
            esim2.maskedIccid = "8944 1100 **** **** 6677";
            esim2.dataAllowance = "5.00 GB";
            esim2.validity = "30 Days";
            esim2.status = "Active";
            esim2.isTopUpEligible = true;
            esim2.qrCodeUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=LPA:1$rsp.global.com$MATCH12345";
            esim2.lpa = "rsp.global.com";
            esim2.matchingId = "MATCH12345";
            esim2.apnType = "Automatic";
            esim2.apnValue = "internet";
            esim2.operatorInfo = new OperatorModel("EuroConnect", Arrays.asList("Orange", "Vodafone", "O2"), Arrays.asList("France", "Germany", "Spain", "Italy"), "5G");
            esim2.qrInstructions = esim1.qrInstructions;
            esim2.manualInstructions = esim1.manualInstructions;
            esim2.voiceAllowance = "100 mins";
            esim2.textAllowance = "100 texts";

            EsimModel esim3 = new EsimModel();
            esim3.id = "esim_103";
            esim3.orderId = "201482";
            esim3.orderDate = "December 12, 2025";
            esim3.orderStatus = "Completed";
            esim3.packageName = "USA Unlimited Data - 7 Days";
            esim3.iccid = "89012601122334455668";
            esim3.maskedIccid = "8901 2601 **** **** 5668";
            esim3.dataAllowance = "10.00 GB";
            esim3.validity = "7 Days";
            esim3.status = "Pending";
            esim3.isTopUpEligible = false;
            esim3.qrCodeUrl = "";
            esim3.lpa = "lpa.us.provider.com";
            esim3.matchingId = "US778899XX";
            esim3.apnType = "Manual";
            esim3.apnValue = "wholesale";
            esim3.operatorInfo = new OperatorModel("T-Mobile / AT&T", Arrays.asList("T-Mobile", "AT&T"), Arrays.asList("United States"), "5G");
            esim3.qrInstructions = esim1.qrInstructions;
            esim3.manualInstructions = esim1.manualInstructions;

            // Order #201434 - Expired eSIM
            EsimModel esim4 = new EsimModel();
            esim4.id = "esim_104";
            esim4.orderId = "201434";
            esim4.orderDate = "November 11, 2025";
            esim4.orderStatus = "Completed";
            esim4.packageName = "Japan eSIM - Sakura 3 GB - 10 Days";
            esim4.iccid = "89810123456789012345";
            esim4.maskedIccid = "8981 0123 **** **** 2345";
            esim4.dataAllowance = "3.00 GB";
            esim4.validity = "10 Days";
            esim4.status = "Expired";
            esim4.isTopUpEligible = true;
            esim4.qrCodeUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=LPA:1$jp.ondemand.com$JAP998877";
            esim4.lpa = "jp.ondemand.com";
            esim4.matchingId = "JAP998877";
            esim4.apnType = "Automatic";
            esim4.apnValue = "vmobile.jp";
            esim4.operatorInfo = new OperatorModel("NTT Docomo", Arrays.asList("NTT Docomo", "SoftBank"), Arrays.asList("Japan"), "4G / LTE");
            esim4.qrInstructions = esim1.qrInstructions;
            esim4.manualInstructions = esim1.manualInstructions;

            // Order #201433 - Failed eSIM
            EsimModel esim5 = new EsimModel();
            esim5.id = "esim_105";
            esim5.orderId = "201433";
            esim5.orderDate = "November 7, 2025";
            esim5.orderStatus = "Failed";
            esim5.packageName = "Global eSIM - 1 GB - 7 Days";
            esim5.iccid = "89000011122233344455";
            esim5.maskedIccid = "8900 0011 **** **** 4455";
            esim5.dataAllowance = "1.00 GB";
            esim5.validity = "7 Days";
            esim5.status = "Failed";
            esim5.isTopUpEligible = false;

            esims.add(esim1);
            esims.add(esim2);
            esims.add(esim3);
            esims.add(esim4);
            esims.add(esim5);

            callback.onSuccess(esims);
        }, DELAY_MS);
    }

    @Override
    public void getEsimDetails(String iccid, Callback<EsimModel> callback) {
        getMyEsims("1", new Callback<List<EsimModel>>() {
            @Override
            public void onSuccess(List<EsimModel> result) {
                for (EsimModel esim : result) {
                    if (esim.iccid.equals(iccid) || esim.id.equals(iccid)) {
                        callback.onSuccess(esim);
                        return;
                    }
                }
                if (!result.isEmpty()) {
                    callback.onSuccess(result.get(0));
                } else {
                    callback.onError("eSIM details not found.", "ESIM_NOT_FOUND");
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                callback.onError(errorMessage, errorCode);
            }
        });
    }

    @Override
    public void getUsage(String iccid, Callback<EsimUsageModel> callback) {
        handler.postDelayed(() -> {
            if (iccid == null || iccid.trim().isEmpty()) {
                callback.onError("Please enter a valid ICCID.", "INVALID_ICCID");
                return;
            }

            EsimUsageModel usage = new EsimUsageModel();
            usage.iccid = iccid;
            usage.dataUnit = "GB";
            usage.lastUpdated = "Just now";

            if (iccid.contains("89852350925012399483")) {
                // South Africa 2GB
                usage.remainingData = "2.00 GB";
                usage.usedData = "0.00 GB";
                usage.totalData = "2.00 GB";
                usage.remainingVoice = "0 mins";
                usage.usedVoice = "0 mins";
                usage.totalVoice = "0 mins";
                usage.remainingText = "0 texts";
                usage.usedText = "0 texts";
                usage.totalText = "0 texts";
                usage.expiryDate = "February 14, 2026";
                usage.packageStatus = "Active";
                usage.isDataOnly = true;
            } else if (iccid.contains("89441100223344556677")) {
                // Europe 5GB with voice & SMS
                usage.remainingData = "3.20 GB";
                usage.usedData = "1.80 GB";
                usage.totalData = "5.00 GB";
                usage.remainingVoice = "45 mins";
                usage.usedVoice = "55 mins";
                usage.totalVoice = "100 mins";
                usage.remainingText = "80 texts";
                usage.usedText = "20 texts";
                usage.totalText = "100 texts";
                usage.expiryDate = "March 15, 2026";
                usage.packageStatus = "Active";
                usage.isDataOnly = false;
            } else if (iccid.contains("89810123456789012345")) {
                // Expired / Exhausted
                usage.remainingData = "0.00 GB";
                usage.usedData = "3.00 GB";
                usage.totalData = "3.00 GB";
                usage.remainingVoice = "0 mins";
                usage.usedVoice = "0 mins";
                usage.totalVoice = "0 mins";
                usage.remainingText = "0 texts";
                usage.usedText = "0 texts";
                usage.totalText = "0 texts";
                usage.expiryDate = "November 21, 2025";
                usage.packageStatus = "Exhausted";
                usage.isDataOnly = true;
            } else {
                // Generic ICCID usage fallback
                usage.remainingData = "1.50 GB";
                usage.usedData = "0.50 GB";
                usage.totalData = "2.00 GB";
                usage.remainingVoice = "0 mins";
                usage.usedVoice = "0 mins";
                usage.totalVoice = "0 mins";
                usage.remainingText = "0 texts";
                usage.usedText = "0 texts";
                usage.totalText = "0 texts";
                usage.expiryDate = "30 Days from activation";
                usage.packageStatus = "Active";
                usage.isDataOnly = true;
            }

            callback.onSuccess(usage);
        }, DELAY_MS);
    }

    @Override
    public void getTopUpPackages(String iccid, Callback<List<TopUpPackageModel>> callback) {
        handler.postDelayed(() -> {
            List<TopUpPackageModel> list = new ArrayList<>();
            list.add(new TopUpPackageModel("topup_101", 801, "Top up: 1 GB – 7 days", "1 GB", "7 days", "N/A", "N/A", "$4.00", "$", true));
            list.add(new TopUpPackageModel("topup_102", 802, "Top up: 2 GB – 15 days", "2 GB", "15 days", "N/A", "N/A", "$7.00", "$", true));
            list.add(new TopUpPackageModel("topup_103", 803, "Top up: 3 GB – 30 days", "3 GB", "30 days", "N/A", "N/A", "$9.00", "$", true));
            list.add(new TopUpPackageModel("topup_104", 804, "Top up: 5 GB – 30 days", "5 GB", "30 days", "N/A", "N/A", "$12.50", "$", true));
            list.add(new TopUpPackageModel("topup_105", 805, "Top up: 10 GB – 30 days", "10 GB", "30 days", "N/A", "N/A", "$21.00", "$", true));
            list.add(new TopUpPackageModel("topup_106", 806, "Top up: 20 GB – 30 days", "20 GB", "30 days", "N/A", "N/A", "$33.00", "$", true));

            callback.onSuccess(list);
        }, DELAY_MS);
    }

    @Override
    public void getPurchasedTopUps(String iccid, Callback<List<PurchasedTopUpModel>> callback) {
        handler.postDelayed(() -> {
            List<PurchasedTopUpModel> list = new ArrayList<>();
            if (iccid != null && (iccid.contains("89852350925012399483") || iccid.contains("esim_101"))) {
                list.add(new PurchasedTopUpModel("pt_1", iccid, "Top up: 2 GB – 15 days", "2.00 GB", "15 Days", "Jan 15, 2026", "#203700", "Completed"));
            } else if (iccid != null && iccid.contains("89441100223344556677")) {
                list.add(new PurchasedTopUpModel("pt_2", iccid, "Top up: 5 GB – 30 days", "5.00 GB", "30 Days", "Dec 01, 2025", "#201400", "Completed"));
            }
            callback.onSuccess(list);
        }, DELAY_MS);
    }
}
