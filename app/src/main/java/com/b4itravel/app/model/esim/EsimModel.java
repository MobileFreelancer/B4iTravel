package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class EsimModel implements Serializable {

    @SerializedName("id")
    public String id;

    @SerializedName("order_id")
    public String orderId;

    @SerializedName("order_date")
    public String orderDate;

    @SerializedName("order_status")
    public String orderStatus;

    @SerializedName("package_name")
    public String packageName;

    @SerializedName("iccid")
    public String iccid;

    @SerializedName("masked_iccid")
    public String maskedIccid;

    @SerializedName("data_allowance")
    public String dataAllowance;

    @SerializedName("validity")
    public String validity;

    @SerializedName("status")
    public String status; // Active, Pending, Expired, Inactive, Failed

    @SerializedName("is_topup_eligible")
    public boolean isTopUpEligible;

    @SerializedName("qr_code_url")
    public String qrCodeUrl;

    @SerializedName("lpa")
    public String lpa;

    @SerializedName("matching_id")
    public String matchingId;

    @SerializedName("install_link_android")
    public String installLinkAndroid;

    @SerializedName("install_link_ios")
    public String installLinkIos;

    @SerializedName("apn_type")
    public String apnType;

    @SerializedName("apn_value")
    public String apnValue;

    @SerializedName("operator_info")
    public OperatorModel operatorInfo;

    @SerializedName("qr_instructions")
    public List<String> qrInstructions;

    @SerializedName("manual_instructions")
    public List<String> manualInstructions;

    @SerializedName("voice_allowance")
    public String voiceAllowance;

    @SerializedName("text_allowance")
    public String textAllowance;

    public EsimModel() {
    }

    public String getDisplayIccid() {
        if (maskedIccid != null && !maskedIccid.isEmpty()) {
            return maskedIccid;
        }
        if (iccid != null && iccid.length() > 8) {
            int len = iccid.length();
            return iccid.substring(0, 4) + " **** **** " + iccid.substring(len - 4);
        }
        return iccid != null ? iccid : "";
    }
}
