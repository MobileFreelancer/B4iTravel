package com.b4itravel.app.repository.esim;

import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;

import java.util.List;

public interface EsimRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage, String errorCode);
    }

    void getMyEsims(String customerId, Callback<List<EsimModel>> callback);

    void getEsimDetails(String iccid, Callback<EsimModel> callback);

    void getUsage(String iccid, Callback<EsimUsageModel> callback);

    void getTopUpPackages(String iccid, Callback<List<TopUpPackageModel>> callback);

    void getPurchasedTopUps(String iccid, Callback<List<PurchasedTopUpModel>> callback);
}
