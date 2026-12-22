package com.b4itravel.app.repository.esim;

import com.b4itravel.app.model.esim.TopUpOrderModel;

/**
 * Placeholder ApiTopUpRepository for future WordPress / WooCommerce REST API integration.
 */
public class ApiTopUpRepository implements TopUpRepository {

    @Override
    public void validateTopUpPackage(String iccid, String packageId, Callback<Boolean> callback) {
        callback.onError("API endpoint /wp-json/app/v1/topups/validate is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void prepareTopUpCart(String iccid, int productId, String packageId, Callback<String> callback) {
        callback.onError("API endpoint /wp-json/app/v1/topups/add-to-cart is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void getTopUpOrderStatus(String orderId, Callback<TopUpOrderModel> callback) {
        callback.onError("API endpoint /wp-json/app/v1/orders/{order_id}/topup-status is currently under development.", "NOT_IMPLEMENTED");
    }
}
