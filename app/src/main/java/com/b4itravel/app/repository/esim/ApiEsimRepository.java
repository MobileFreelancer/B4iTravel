package com.b4itravel.app.repository.esim;

import com.b4itravel.app.model.esim.EsimModel;
import com.b4itravel.app.model.esim.EsimUsageModel;
import com.b4itravel.app.model.esim.PurchasedTopUpModel;
import com.b4itravel.app.model.esim.TopUpPackageModel;

import java.util.List;

/**
 * Placeholder ApiEsimRepository for future WordPress / WooCommerce / Airalo REST API integration.
 */
public class ApiEsimRepository implements EsimRepository {

    @Override
    public void getMyEsims(String customerId, Callback<List<EsimModel>> callback) {
        callback.onError("API endpoint /wp-json/app/v1/my-esims is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void getEsimDetails(String iccid, Callback<EsimModel> callback) {
        callback.onError("API endpoint /wp-json/app/v1/my-esims/{iccid} is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void getUsage(String iccid, Callback<EsimUsageModel> callback) {
        callback.onError("API endpoint /wp-json/app/v1/my-esims/{iccid}/usage is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void getTopUpPackages(String iccid, Callback<List<TopUpPackageModel>> callback) {
        callback.onError("API endpoint /wp-json/app/v1/my-esims/{iccid}/topups is currently under development.", "NOT_IMPLEMENTED");
    }

    @Override
    public void getPurchasedTopUps(String iccid, Callback<List<PurchasedTopUpModel>> callback) {
        callback.onError("API endpoint is currently under development.", "NOT_IMPLEMENTED");
    }
}
