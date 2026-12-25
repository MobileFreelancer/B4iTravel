package com.b4itravel.app.activity;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.bumptech.glide.Glide;
import com.ciyashop.library.apicall.PostApi;
import com.ciyashop.library.apicall.URLS;
import com.ciyashop.library.apicall.interfaces.OnResponseListner;
import com.b4itravel.app.R;
import com.b4itravel.app.databinding.ActivitySignUpsBinding;
import com.b4itravel.app.javaclasses.SyncWishList;
import com.b4itravel.app.model.LogIn;
import com.b4itravel.app.utils.BaseActivity;
import com.b4itravel.app.utils.Constant;
import com.b4itravel.app.utils.CustomToast;
import com.b4itravel.app.utils.RequestParamUtils;
import com.b4itravel.app.utils.Utils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

public class SignUpActivity extends BaseActivity implements OnResponseListner {

    private static final String TAG = SignUpActivity.class.getSimpleName();

    AlertDialog alertDialog;
    private CustomToast toast;
    private ActivitySignUpsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySignUpsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setClickEvent();

        toast = new CustomToast(this);
        setScreenLayoutDirection();
        setThemeColor();
    }

    public void setClickEvent() {
        binding.tvSignInNow.setOnClickListener(v -> {
            finish();
        });

        binding.ivBlackBackButton.setOnClickListener(v -> onBackPressed());

        binding.tvSignUp.setOnClickListener(v -> {
            if (binding.etUsername.getText().toString().length() == 0) {
                Toast.makeText(this, R.string.enter_username, Toast.LENGTH_SHORT).show();
            } else if (binding.etEmail.getText().toString().length() == 0) {
                Toast.makeText(this, R.string.enter_email_address, Toast.LENGTH_SHORT).show();
            } else if (!Utils.isValidEmail(binding.etEmail.getText().toString())) {
                Toast.makeText(this, R.string.enter_valid_email_address, Toast.LENGTH_SHORT).show();
            } else if (binding.etContact.getText().toString().isEmpty()) {
                Toast.makeText(this, R.string.enter_contact_number, Toast.LENGTH_SHORT).show();
            } else if (binding.etPass.getText().toString().isEmpty()) {
                Toast.makeText(this, R.string.enter_password, Toast.LENGTH_SHORT).show();
            } else if (binding.etConfirmPass.getText().toString().isEmpty()) {
                Toast.makeText(this, R.string.enter_confirm_password, Toast.LENGTH_SHORT).show();
            } else if (binding.etPass.getText().toString().equals(binding.etConfirmPass.getText().toString())) {
                registerUser();
            } else {
                Toast.makeText(this, R.string.password_and_confirm_password_not_matched, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void setThemeColor() {
        if (Constant.APPLOGO != null && !Constant.APPLOGO.equals("")) {
            Glide.with(this).load(Constant.APPLOGO).error(R.drawable.logo).into(binding.ivLogo);
        }
        Drawable mDrawable = ResourcesCompat.getDrawable(getResources(), R.drawable.login, null);
        if (mDrawable != null) {
            mDrawable.setColorFilter(new
                    PorterDuffColorFilter(Color.parseColor(getPreferences().getString(Constant.APP_COLOR, Constant.PRIMARY_COLOR)), PorterDuff.Mode.OVERLAY));
        }
        binding.tvSignInNow.setTextColor(Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR)));
        Drawable unwrappedDrawable = binding.tvSignUp.getBackground();
        Drawable wrappedDrawable = DrawableCompat.wrap(unwrappedDrawable);
        DrawableCompat.setTint(wrappedDrawable, (Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));

        setTextViewDrawableColor(binding.etUsername, (Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));
        setTextViewDrawableColor(binding.etEmail, (Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));
        setTextViewDrawableColor(binding.etConfirmPass, (Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));
        setTextViewDrawableColor(binding.etPass, (Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));
        binding.ivBlackBackButton.setColorFilter((Color.parseColor(getPreferences().getString(Constant.SECOND_COLOR, Constant.SECONDARY_COLOR))));
    }

    public void registerUser() {
        if (Utils.isInternetConnected(this)) {
            showProgress("");
            PostApi postApi = new PostApi(this, "create_customer", this, getlanuage());
            JSONObject object = new JSONObject();
            try {
                object.put(RequestParamUtils.email, binding.etEmail.getText().toString());
                object.put(RequestParamUtils.username, binding.etUsername.getText().toString());
                object.put(RequestParamUtils.mobile, binding.ccp.getSelectedCountryCodeWithPlus() + binding.etContact.getText().toString().trim());
                object.put(RequestParamUtils.PASSWORD, binding.etPass.getText().toString());
                object.put(RequestParamUtils.deviceType, Constant.DEVICE_TYPE);

                String token = getPreferences().getString(RequestParamUtils.NOTIFICATION_TOKEN, "");
                object.put(RequestParamUtils.deviceToken, token);
                Log.d("FCM_TOKEN", "Token: " + token);

                postApi.callPostApi(new URLS().CREATE_CUSTOMER, object.toString());
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, R.string.something_went_wrong_try_after_somtime, Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, R.string.internet_not_working, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onResponse(final String response, String methodName) {
        if (methodName.equals(RequestParamUtils.createCustomer)) {
            if (response != null && response.length() > 0) {
                try {
                    final LogIn loginRider = new Gson().fromJson(
                            response, new TypeToken<LogIn>() {
                            }.getType());

                    JSONObject jsonObj = new JSONObject(response);
                    String status = jsonObj.getString("status");

                    if (status.equals("error")) {
                        Toast.makeText(getApplicationContext(), jsonObj.getString("message"), Toast.LENGTH_SHORT).show();
                    } else {
                        runOnUiThread(() -> {
                            if (loginRider.status.equals("success")) {
                                SharedPreferences.Editor pre = getPreferences().edit();
                                pre.putString(RequestParamUtils.CUSTOMER, "");
                                pre.putString(RequestParamUtils.ID, loginRider.user.id + "");
                                pre.putString(RequestParamUtils.PASSWORD, binding.etPass.getText().toString());
                                pre.apply();
                                loginAfterRegistration();
                            } else {
                                dismissProgress();
                                Toast.makeText(getApplicationContext(), R.string.enter_proper_detail, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                    if (status.equals("error")) {
                        dismissProgress();
                    }
                } catch (Exception e) {
                    dismissProgress();
                    Log.e(methodName + "Gson Exception is ", e.getMessage());
                    Toast.makeText(getApplicationContext(), R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                }
            }
        } else if (methodName.equals(RequestParamUtils.login)) {
            dismissProgress();
            if (response != null && response.length() > 0) {
                try {
                    JSONObject jsonObj = new JSONObject(response);
                    if ("success".equals(jsonObj.optString("status"))) {
                        final LogIn loginRider = new Gson().fromJson(response, new TypeToken<LogIn>() {}.getType());
                        SharedPreferences.Editor pre = getPreferences().edit();
                        if (loginRider.cookie != null && !loginRider.cookie.isEmpty()) {
                            pre.putString(RequestParamUtils.AUTH_KEY, loginRider.cookie);
                        }
                        if (loginRider.user != null) {
                            pre.putString(RequestParamUtils.ID, loginRider.user.id + "");
                        }
                        pre.apply();
                    }
                } catch (Exception e) {
                    Log.e(methodName + "Gson Exception is ", e.getMessage());
                }
            }
            new SyncWishList(SignUpActivity.this).syncWishList(getPreferences().getString(RequestParamUtils.ID, ""), false);
            finish();
        }
    }

    private void loginAfterRegistration() {
        PostApi postApi = new PostApi(this, RequestParamUtils.login, this, getlanuage());
        try {
            JSONObject object = new JSONObject();
            object.put(RequestParamUtils.email, binding.etEmail.getText().toString());
            object.put(RequestParamUtils.PASSWORD, binding.etPass.getText().toString());
            object.put(RequestParamUtils.deviceType, "2");
            String token = getPreferences().getString(RequestParamUtils.NOTIFICATION_TOKEN, "");
            object.put(RequestParamUtils.deviceToken, token);
            postApi.callPostApi(new URLS().LOGIN, object.toString());
        } catch (JSONException e) {
            dismissProgress();
            finish();
        }
    }
}
