package com.b4itravel.app.repository.esim;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.OperatorModel;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;
import com.b4itravel.app.utils.Constant;
import com.b4itravel.app.utils.MyApplication;
import com.b4itravel.app.utils.RequestParamUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Implementation of ApiEsimRepository connecting to B4i staging endpoints (/wp-json/b4i/v1/).
 */
public class ApiEsimRepository implements EsimRepository {

    private static final String BASE_URL = "https://webdev.b4i.travel/wp-json/b4i/v1/";
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private String getAuthCookie() {
        Context context = MyApplication.getContext();
        if (context == null) return "";
        SharedPreferences prefs = context.getSharedPreferences(Constant.MyPREFERENCES, Context.MODE_PRIVATE);
        return prefs.getString(RequestParamUtils.AUTH_KEY, "");
    }

    private void clearAuthCookie() {
        Context context = MyApplication.getContext();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(Constant.MyPREFERENCES, Context.MODE_PRIVATE);
            prefs.edit().remove(RequestParamUtils.AUTH_KEY).apply();
        }
    }

    private String getSelectedCurrency() {
        Context context = MyApplication.getContext();
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(Constant.MyPREFERENCES, Context.MODE_PRIVATE);
            String currencyText = prefs.getString(RequestParamUtils.CurrencyText, "");
            if (currencyText != null && currencyText.contains("currency=")) {
                String currency = currencyText.substring(currencyText.indexOf("currency=") + "currency=".length()).trim();
                int amp = currency.indexOf('&');
                if (amp >= 0) currency = currency.substring(0, amp);
                if (!currency.isEmpty()) return currency;
            }
        }
        if (Constant.CURRENCYCODE != null && !Constant.CURRENCYCODE.trim().isEmpty()) {
            return Constant.CURRENCYCODE.trim();
        }
        return "USD";
    }

    private interface NetworkCallback {
        void onSuccess(String response);
        void onError(String errorMessage, String errorCode);
    }

    private void sendGetRequest(String endpoint, NetworkCallback callback) {
        executor.execute(() -> {
            HttpURLConnection urlConnection = null;
            try {
                String fullUrl = endpoint.startsWith("http") ? endpoint : BASE_URL + endpoint;
                URL url = new URL(fullUrl);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setRequestProperty("Accept", "application/json");

                String authKey = getAuthCookie();
                if (authKey != null && !authKey.isEmpty()) {
                    urlConnection.setRequestProperty("X-B4i-Auth", authKey);
                }

                urlConnection.setConnectTimeout(15000);
                urlConnection.setReadTimeout(15000);

                int responseCode = urlConnection.getResponseCode();
                InputStream is = (responseCode >= 200 && responseCode < 300)
                        ? urlConnection.getInputStream()
                        : urlConnection.getErrorStream();

                StringBuilder sb = new StringBuilder();
                if (is != null) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();
                }
                String responseBody = sb.toString();

                if (responseCode == 401) {
                    clearAuthCookie();
                    mainHandler.post(() -> callback.onError("Authentication required. Please log in.", "b4i_auth_required"));
                    return;
                }

                if (responseCode >= 200 && responseCode < 300) {
                    mainHandler.post(() -> callback.onSuccess(responseBody));
                } else {
                    String message = "Server error (" + responseCode + ")";
                    String code = "SERVER_ERROR";
                    try {
                        JSONObject errJson = new JSONObject(responseBody);
                        if (errJson.has("message")) message = errJson.getString("message");
                        if (errJson.has("code")) code = errJson.getString("code");
                    } catch (Exception ignored) {}

                    final String finalMsg = message;
                    final String finalCode = code;
                    mainHandler.post(() -> callback.onError(finalMsg, finalCode));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Network error: " + e.getLocalizedMessage(), "NETWORK_ERROR"));
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        });
    }

    @Override
    public void getMyEsims(String customerId, Callback<List<EsimModel>> callback) {
        sendGetRequest("esims", new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    List<EsimModel> esims = new ArrayList<>();
                    JSONObject jsonObj = new JSONObject(response);
                    if (jsonObj.has("orders")) {
                        JSONArray ordersArray = jsonObj.getJSONArray("orders");
                        for (int i = 0; i < ordersArray.length(); i++) {
                            JSONObject orderObj = ordersArray.getJSONObject(i);
                            String orderId = orderObj.optString("order_number", orderObj.optString("order_id"));
                            String orderDate = orderObj.optString("date_created");
                            String orderStatus = orderObj.optString("status");

                            if (orderObj.has("items")) {
                                JSONArray itemsArray = orderObj.getJSONArray("items");
                                for (int j = 0; j < itemsArray.length(); j++) {
                                    JSONObject itemObj = itemsArray.getJSONObject(j);
                                    String planName = itemObj.optString("plan");

                                    if (itemObj.has("sims")) {
                                        JSONArray simsArray = itemObj.getJSONArray("sims");
                                        for (int k = 0; k < simsArray.length(); k++) {
                                            JSONObject simObj = simsArray.getJSONObject(k);
                                            EsimModel esim = new EsimModel();
                                            esim.id = simObj.optString("ref");
                                            esim.iccid = simObj.optString("ref");
                                            esim.orderId = orderId;
                                            esim.orderDate = orderDate;
                                            esim.orderStatus = orderStatus;
                                            esim.packageName = planName;
                                            boolean ready = simObj.optBoolean("installation_ready", false);
                                            esim.isTopUpEligible = ready;
                                            esim.status = ready ? "Active" : "Pending";
                                            esims.add(esim);
                                        }
                                    }
                                }
                            }
                        }
                    }
                    callback.onSuccess(esims);
                } catch (Exception e) {
                    callback.onError("Failed to parse eSIMs data.", "PARSE_ERROR");
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                callback.onError(errorMessage, errorCode);
            }
        });
    }

    @Override
    public void getEsimDetails(String ref, Callback<EsimModel> callback) {
        sendGetRequest("esims/" + ref, new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject obj = new JSONObject(response);
                    EsimModel esim = new EsimModel();
                    esim.id = obj.optString("ref");
                    esim.iccid = obj.isNull("iccid") ? null : obj.optString("iccid", null);
                    esim.orderId = obj.optString("order_number", obj.optString("order_id"));
                    esim.orderDate = obj.optString("order_date");
                    esim.packageName = obj.optString("plan");
                    esim.qrCodeUrl = nullableText(obj, "qr_code_url");
                    esim.lpa = nullableText(obj, "lpa");
                    esim.matchingId = nullableText(obj, "matching_id");
                    if (obj.has("install_links") && !obj.isNull("install_links")) {
                        JSONObject links = obj.getJSONObject("install_links");
                        esim.installLinkAndroid = nullableText(links, "android");
                        esim.installLinkIos = nullableText(links, "ios");
                    }

                    if (obj.has("apn") && !obj.isNull("apn")) {
                        JSONObject apnObj = obj.getJSONObject("apn");
                        esim.apnType = nullableText(apnObj, "type");
                        esim.apnValue = nullableText(apnObj, "value");
                    }

                    if (obj.has("operator") && !obj.isNull("operator")) {
                        JSONObject opObj = obj.getJSONObject("operator");
                        String opName = opObj.optString("name");

                        List<String> networks = new ArrayList<>();
                        if (opObj.has("networks")) {
                            JSONArray netArray = opObj.getJSONArray("networks");
                            for (int i = 0; i < netArray.length(); i++) networks.add(netArray.getString(i));
                        }

                        List<String> countries = new ArrayList<>();
                        if (opObj.has("countries")) {
                            JSONArray cntArray = opObj.getJSONArray("countries");
                            for (int i = 0; i < cntArray.length(); i++) countries.add(cntArray.getString(i));
                        }

                        String tech = opObj.optString("esim_type", "4G / 5G");
                        esim.operatorInfo = new OperatorModel(opName, networks, countries, tech);
                    }

                    if (obj.has("instructions") && !obj.isNull("instructions")) {
                        JSONObject instObj = obj.getJSONObject("instructions");
                        if (instObj.has("qr")) {
                            JSONArray qrArr = instObj.getJSONArray("qr");
                            List<String> qrList = new ArrayList<>();
                            for (int i = 0; i < qrArr.length(); i++) qrList.add(qrArr.getString(i));
                            esim.qrInstructions = qrList;
                        }
                        if (instObj.has("manual")) {
                            JSONArray manArr = instObj.getJSONArray("manual");
                            List<String> manList = new ArrayList<>();
                            for (int i = 0; i < manArr.length(); i++) manList.add(manArr.getString(i));
                            esim.manualInstructions = manList;
                        }
                    }

                    boolean ready = obj.optBoolean("installation_ready", true);
                    esim.isTopUpEligible = ready;

                    callback.onSuccess(esim);
                } catch (Exception e) {
                    callback.onError("Failed to parse eSIM details.", "PARSE_ERROR");
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                callback.onError(errorMessage, errorCode);
            }
        });
    }

    @Override
    public void getUsage(String ref, Callback<EsimUsageModel> callback) {
        sendGetRequest("esims/" + ref + "/usage", new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject obj = new JSONObject(response);
                    EsimUsageModel usage = new EsimUsageModel();
                    usage.iccid = obj.optString("ref");
                    usage.packageStatus = obj.optString("status");
                    usage.expiryDate = nullableText(obj, "expires_at");
                    usage.lastUpdated = obj.optString("fetched_at", "Just now");

                    if (obj.has("data") && !obj.isNull("data")) {
                        JSONObject dataObj = obj.getJSONObject("data");
                        usage.remainingData = formatUsageNumber(dataObj, "remaining");
                        usage.usedData = formatUsageNumber(dataObj, "used");
                        usage.totalData = formatUsageNumber(dataObj, "total");
                    }

                    boolean isVoiceNull = !obj.has("voice") || obj.isNull("voice");
                    boolean isSmsNull = !obj.has("sms") || obj.isNull("sms");
                    usage.isDataOnly = isVoiceNull && isSmsNull;
                    if (!isVoiceNull) {
                        JSONObject voiceObj = obj.getJSONObject("voice");
                        usage.remainingVoice = formatUsageNumber(voiceObj, "remaining");
                        usage.usedVoice = formatUsageNumber(voiceObj, "used");
                        usage.totalVoice = formatUsageNumber(voiceObj, "total");
                    }
                    if (!isSmsNull) {
                        JSONObject smsObj = obj.getJSONObject("sms");
                        usage.remainingText = formatUsageNumber(smsObj, "remaining");
                        usage.usedText = formatUsageNumber(smsObj, "used");
                        usage.totalText = formatUsageNumber(smsObj, "total");
                    }

                    callback.onSuccess(usage);
                } catch (Exception e) {
                    callback.onError("Failed to parse usage data.", "PARSE_ERROR");
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                callback.onError(errorMessage, errorCode);
            }
        });
    }

    @Override
    public void getTopUpPackages(String ref, Callback<List<TopUpPackageModel>> callback) {
        String currency = getSelectedCurrency();
        String endpoint = "esims/" + ref + "/topups";
        try {
            endpoint += "?currency=" + URLEncoder.encode(currency, "UTF-8");
        } catch (Exception ignored) {
            endpoint += "?currency=" + currency;
        }
        sendGetRequest(endpoint, new NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    List<TopUpPackageModel> packages = new ArrayList<>();
                    JSONObject obj = new JSONObject(response);
                    if (obj.has("offers")) {
                        JSONArray offersArray = obj.getJSONArray("offers");
                        for (int i = 0; i < offersArray.length(); i++) {
                            JSONObject offer = offersArray.getJSONObject(i);
                            String pkgId = offer.optString("package_id");
                            String name = offer.optString("name");
                            String validity = offer.optString("validity_days") + " Days";
                            String price = offer.optString("price");
                            String currency = offer.optString("currency", "");

                            String data = "N/A";
                            if (offer.has("data") && !offer.isNull("data")) {
                                JSONObject dataObj = offer.getJSONObject("data");
                                double mb = dataObj.optDouble("amount", 0);
                                data = mb == Math.rint(mb) ? String.valueOf((int) mb) : String.format(Locale.US, "%.2f", mb);
                            }

                            packages.add(new TopUpPackageModel(pkgId, 800 + i, name, data, validity, "N/A", "N/A", price, currency, true));
                        }
                    }
                    callback.onSuccess(packages);
                } catch (Exception e) {
                    callback.onError("Failed to parse top-up offers.", "PARSE_ERROR");
                }
            }

            @Override
            public void onError(String errorMessage, String errorCode) {
                callback.onError(errorMessage, errorCode);
            }
        });
    }

    @Override
    public void getPurchasedTopUps(String ref, Callback<List<PurchasedTopUpModel>> callback) {
        mainHandler.post(() -> callback.onSuccess(new ArrayList<>()));
    }

    private static String nullableText(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return null;
        String value = obj.optString(key, null);
        if (value == null || value.isEmpty() || "null".equals(value)) return null;
        return value;
    }

    private static String formatUsageNumber(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return null;
        double value = obj.optDouble(key, 0);
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((int) Math.rint(value));
        }
        return String.format(Locale.US, "%.2f", value);
    }

    private static String formatAllowance(JSONObject obj, String key, String suffix) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return null;
        double value = obj.optDouble(key);
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return ((int) Math.rint(value)) + suffix;
        }
        return String.format(Locale.US, "%.2f", value) + suffix;
    }
}
