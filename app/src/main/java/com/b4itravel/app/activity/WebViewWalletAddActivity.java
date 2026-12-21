package com.b4itravel.app.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.b4itravel.app.R;
import com.b4itravel.app.databinding.ActivityWebviewWalletAddBinding;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;
import com.b4itravel.app.utils.RequestParamUtils;

import org.json.JSONObject;

import java.io.File;
import java.util.Date;

public class WebViewWalletAddActivity extends BaseActivity {

    private String webData, webTitle;
    private static final String TAG = "WebViewWalletAdd";
    private ActivityWebviewWalletAddBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clearCache(this, 1);

        binding = ActivityWebviewWalletAddBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        hideSearchNotification();
        setToolbarTheme();
        showBackButton();
        getIntentData();
        setScreenLayoutDirection();
        showProgress("");

        // ✅ MUST be FIRST (before any load)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            WebView.setWebContentsDebuggingEnabled(true);
        }

        configureWebView();

        try {
            JSONObject jsonObject = new JSONObject();

            String customerId = getPreferences().getString(RequestParamUtils.ID, "");
            jsonObject.put(RequestParamUtils.user_id, customerId);

            if (Constant.IS_WPML_ACTIVE) {
                if (getPreferences().getString(RequestParamUtils.LANGUAGE, "").isEmpty()) {
                    if (!getPreferences().getString(RequestParamUtils.DEFAULTLANGUAGE, "").isEmpty()) {
                        jsonObject.put(
                                RequestParamUtils.Languages,
                                getPreferences().getString(RequestParamUtils.DEFAULTLANGUAGE, "")
                        );
                    }
                } else {
                    jsonObject.put(
                            RequestParamUtils.Languages,
                            getPreferences().getString(RequestParamUtils.LANGUAGE, "")
                    );
                }
            }

            Log.e("jsonObject", jsonObject.toString());

            String postData = jsonObject.toString();

            // ✅ POST request (IMPORTANT: must not be interrupted)
            binding.webview.postUrl(webData, postData.getBytes());

        } catch (Exception e) {
            Log.e("error", String.valueOf(e.getMessage()));
        }
    }

    private void configureWebView() {

        binding.webview.getSettings().setJavaScriptEnabled(true);
        binding.webview.getSettings().setDomStorageEnabled(true);
        binding.webview.getSettings().setLoadsImagesAutomatically(true);

        // 🔥 Important for Stripe / reCAPTCHA / WooCommerce sessions
        binding.webview.getSettings().setDatabaseEnabled(true);
        binding.webview.getSettings().setAllowFileAccess(true);
        binding.webview.getSettings().setAllowContentAccess(true);

        // Optional but improves modern checkout compatibility
        binding.webview.getSettings().setMixedContentMode(
                android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        );

        binding.webview.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);

        // ❌ DO NOT set multiple WebViewClients (you were doing this before)
        binding.webview.setWebChromeClient(new WebChromeClient());
        binding.webview.setWebViewClient(new myWebClient());
    }

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent.hasExtra(RequestParamUtils.TRANSECTION_URL)) {
            webData = intent.getStringExtra(RequestParamUtils.TRANSECTION_URL);
            Log.e("Logged URL", webData);
            settvTitle(getResources().getString(R.string.addtransection));
        } else {
            webData = "";
        }
    }

    // ===================== FIXED WEBVIEW CLIENT =====================
    public class myWebClient extends WebViewClient {

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);

            Log.e("PageStarted", url);

            try {
                String checkUrl = url.split("\\?")[0];

                for (String value : Constant.CheckoutURL) {

                    if (value == null) continue;

                    value = value.replaceAll("^/|/$", "");

                    if (!value.isEmpty() && checkUrl.contains(value)) {

                        SharedPreferences.Editor pre = getPreferences().edit();
                        pre.putString(RequestParamUtils.ABANDONED, "");
                        pre.putString(RequestParamUtils.ABANDONEDTIME, "");
                        pre.apply();

                        Intent intent = new Intent(WebViewWalletAddActivity.this, ThankYouActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);

                        binding.webview.clearCache(true);
                        binding.webview.clearHistory();
                        break;
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "onPageStarted error: " + e.getMessage());
            }
        }

        // ✅ FIX #1: DO NOT override POST / Stripe / internal redirects
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return false;
        }

        // Android 7+ safe override
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return false;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            dismissProgress();
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            super.onPageCommitVisible(view, url);
        }

        // 🔥 Prevent Stripe/WebView renderer crash killing app
        @Override
        public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
            Log.e(TAG, "WebView crashed but app continues");
            return true;
        }
    }

    // ===================== CACHE CLEANER (UNCHANGED) =====================
    static int clearCacheFolder(final File dir, final int numDays) {
        int deletedFiles = 0;
        if (dir != null && dir.isDirectory()) {
            try {
                for (File child : dir.listFiles()) {
                    if (child.isDirectory()) {
                        deletedFiles += clearCacheFolder(child, numDays);
                    }
                    if (child.lastModified() < new Date().getTime() - numDays * DateUtils.DAY_IN_MILLIS) {
                        if (child.delete()) deletedFiles++;
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Cache error: " + e.getMessage());
            }
        }
        return deletedFiles;
    }

    public static void clearCache(final Context context, final int numDays) {
        Log.e(TAG, "Cleaning cache...");
        clearCacheFolder(context.getCacheDir(), numDays);
    }
}