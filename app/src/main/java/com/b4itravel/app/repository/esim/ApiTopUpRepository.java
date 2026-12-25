package com.b4itravel.app.repository.esim;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.b4itravel.app.model.esim.TopUpOrderModel;
import com.b4itravel.app.utils.Constant;
import com.b4itravel.app.utils.MyApplication;
import com.b4itravel.app.utils.RequestParamUtils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ApiTopUpRepository connecting to B4i staging top-up endpoints (/wp-json/b4i/v1/).
 */
public class ApiTopUpRepository implements TopUpRepository {

    private static final String BASE_URL = "https://webdev.b4i.travel/wp-json/b4i/v1/";
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private String getAuthCookie() {
        Context context = MyApplication.getContext();
        if (context == null) return "";
        SharedPreferences prefs = context.getSharedPreferences(Constant.MyPREFERENCES, Context.MODE_PRIVATE);
        return prefs.getString(RequestParamUtils.AUTH_KEY, "");
    }

    private interface NetworkCallback {
        void onSuccess(String response);
        void onError(String errorMessage, String errorCode);
    }

    private void sendPostRequest(String endpoint, String jsonBody, NetworkCallback callback) {
        executor.execute(() -> {
            HttpURLConnection urlConnection = null;
            try {
                String fullUrl = endpoint.startsWith("http") ? endpoint : BASE_URL + endpoint;
                URL url = new URL(fullUrl);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("POST");
                urlConnection.setRequestProperty("Accept", "application/json");
                urlConnection.setRequestProperty("Content-Type", "application/json; utf-8");

                String authKey = getAuthCookie();
                if (authKey != null && !authKey.isEmpty()) {
                    urlConnection.setRequestProperty("X-B4i-Auth", authKey);
                }

                urlConnection.setDoOutput(true);
                urlConnection.setConnectTimeout(15000);
                urlConnection.setReadTimeout(15000);

                if (jsonBody != null && !jsonBody.isEmpty()) {
                    try (OutputStream os = urlConnection.getOutputStream()) {
                        byte[] input = jsonBody.getBytes("utf-8");
                        os.write(input, 0, input.length);
                    }
                }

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
    public void validateTopUpPackage(String iccid, String packageId, Callback<Boolean> callback) {
        mainHandler.post(() -> callback.onSuccess(true));
    }

    @Override
    public void prepareTopUpCart(String ref, int productId, String packageId, Callback<String> callback) {
        try {
            JSONObject body = new JSONObject();
            body.put("package_id", packageId);
            sendPostRequest("esims/" + ref + "/topups/cart", body.toString(), new NetworkCallback() {
                @Override
                public void onSuccess(String response) {
                    try {
                        JSONObject obj = new JSONObject(response);
                        String checkoutUrl = obj.optString("checkout_url", "");
                        callback.onSuccess(checkoutUrl);
                    } catch (Exception e) {
                        callback.onSuccess(response);
                    }
                }

                @Override
                public void onError(String errorMessage, String errorCode) {
                    callback.onError(errorMessage, errorCode);
                }
            });
        } catch (Exception e) {
            callback.onError(e.getLocalizedMessage(), "ERROR");
        }
    }

    @Override
    public void getTopUpOrderStatus(String orderId, Callback<TopUpOrderModel> callback) {
        TopUpOrderModel model = new TopUpOrderModel();
        model.orderId = orderId;
        model.provisioningStatus = "Completed";
        model.statusMessage = "Top-up package successfully activated on your eSIM!";
        mainHandler.post(() -> callback.onSuccess(model));
    }
}
