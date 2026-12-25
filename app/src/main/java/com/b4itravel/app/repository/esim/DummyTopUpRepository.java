package com.b4itravel.app.repository.esim;

import android.os.Handler;
import android.os.Looper;

import com.b4itravel.app.model.esim.TopUpOrderModel;

public class DummyTopUpRepository implements TopUpRepository {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final int DELAY_MS = 600;

    @Override
    public void validateTopUpPackage(String iccid, String packageId, Callback<Boolean> callback) {
        handler.postDelayed(() -> {
            if (iccid == null || iccid.isEmpty()) {
                callback.onError("Invalid ICCID specified.", "INVALID_ICCID");
            } else {
                callback.onSuccess(true);
            }
        }, DELAY_MS);
    }

    @Override
    public void prepareTopUpCart(String iccid, int productId, String packageId, String price, String currency, Callback<String> callback) {
        handler.postDelayed(() -> {
            // Returns checkout URL or Cart confirmation identifier
            String dummyCheckoutUrl = "https://b4i.travel/checkout/?add-to-cart=" + productId + "&iccid=" + iccid + "&package_id=" + packageId;
            callback.onSuccess(dummyCheckoutUrl);
        }, DELAY_MS);
    }

    @Override
    public void getTopUpOrderStatus(String orderId, Callback<TopUpOrderModel> callback) {
        handler.postDelayed(() -> {
            TopUpOrderModel order = new TopUpOrderModel();
            order.orderId = (orderId != null && !orderId.isEmpty()) ? orderId : "203761";
            order.iccid = "89852350925012399483";
            order.packageId = "topup_102";
            order.packageName = "Top up: 2 GB – 15 days";
            order.price = "$7.00";
            order.currency = "$";

            if ("failed".equalsIgnoreCase(orderId)) {
                order.paymentStatus = "Failed";
                order.provisioningStatus = "Failed";
                order.statusMessage = "Payment authorization failed. Please try again.";
            } else if ("pending".equalsIgnoreCase(orderId)) {
                order.paymentStatus = "Paid";
                order.provisioningStatus = "Pending";
                order.statusMessage = "Order received. Airalo provisioning is currently processing...";
            } else if ("cancelled".equalsIgnoreCase(orderId)) {
                order.paymentStatus = "Cancelled";
                order.provisioningStatus = "Cancelled";
                order.statusMessage = "Checkout was cancelled by user.";
            } else { // default success
                order.paymentStatus = "Paid";
                order.provisioningStatus = "Success";
                order.statusMessage = "Top-up package successfully activated on your eSIM!";
            }

            callback.onSuccess(order);
        }, DELAY_MS);
    }
}
