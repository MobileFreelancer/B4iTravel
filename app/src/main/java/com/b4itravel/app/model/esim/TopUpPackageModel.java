package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class TopUpPackageModel implements Serializable {

    @SerializedName("package_id")
    public String packageId;

    @SerializedName("product_id")
    public int productId;

    @SerializedName("package_name")
    public String packageName;

    @SerializedName("data_allowance")
    public String dataAllowance;

    @SerializedName("validity")
    public String validity;

    @SerializedName("voice")
    public String voice;

    @SerializedName("text")
    public String text;

    @SerializedName("price")
    public String price;

    @SerializedName("currency")
    public String currency;

    @SerializedName("is_available")
    public boolean isAvailable;

    @SerializedName("image_url")
    public String imageUrl;

    public TopUpPackageModel() {
    }

    public TopUpPackageModel(String packageId, int productId, String packageName, String dataAllowance, String validity, String voice, String text, String price, String currency, boolean isAvailable) {
        this.packageId = packageId;
        this.productId = productId;
        this.packageName = packageName;
        this.dataAllowance = dataAllowance;
        this.validity = validity;
        this.voice = voice;
        this.text = text;
        this.price = price;
        this.currency = currency;
        this.isAvailable = isAvailable;
    }
}
