package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class PurchasedTopUpModel implements Serializable {

    @SerializedName("id")
    public String id;

    @SerializedName("iccid")
    public String iccid;

    @SerializedName("package_name")
    public String packageName;

    @SerializedName("data_allowance")
    public String dataAllowance;

    @SerializedName("validity")
    public String validity;

    @SerializedName("purchase_date")
    public String purchaseDate;

    @SerializedName("order_number")
    public String orderNumber;

    @SerializedName("status")
    public String status; // Completed, Provisioning, Failed

    public PurchasedTopUpModel() {
    }

    public PurchasedTopUpModel(String id, String iccid, String packageName, String dataAllowance, String validity, String purchaseDate, String orderNumber, String status) {
        this.id = id;
        this.iccid = iccid;
        this.packageName = packageName;
        this.dataAllowance = dataAllowance;
        this.validity = validity;
        this.purchaseDate = purchaseDate;
        this.orderNumber = orderNumber;
        this.status = status;
    }
}
