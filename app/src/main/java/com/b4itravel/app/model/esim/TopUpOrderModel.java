package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class TopUpOrderModel implements Serializable {

    @SerializedName("order_id")
    public String orderId;

    @SerializedName("iccid")
    public String iccid;

    @SerializedName("package_id")
    public String packageId;

    @SerializedName("package_name")
    public String packageName;

    @SerializedName("price")
    public String price;

    @SerializedName("currency")
    public String currency;

    @SerializedName("payment_status")
    public String paymentStatus; // Paid, Pending, Failed, Cancelled

    @SerializedName("provisioning_status")
    public String provisioningStatus; // Success, Pending, Failed

    @SerializedName("status_message")
    public String statusMessage;

    public TopUpOrderModel() {
    }
}
