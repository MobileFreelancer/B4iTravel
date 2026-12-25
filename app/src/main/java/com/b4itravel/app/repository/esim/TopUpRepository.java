package com.b4itravel.app.repository.esim;

import com.b4itravel.app.model.esim.TopUpOrderModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;

public interface TopUpRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage, String errorCode);
    }

    void validateTopUpPackage(String iccid, String packageId, Callback<Boolean> callback);

    void prepareTopUpCart(String iccid, int productId, String packageId, String price, String currency, Callback<String> callback);

    void getTopUpOrderStatus(String orderId, Callback<TopUpOrderModel> callback);
}
