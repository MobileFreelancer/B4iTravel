package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class EsimUsageModel implements Serializable {

    @SerializedName("iccid")
    public String iccid;

    @SerializedName("remaining_data")
    public String remainingData;

    @SerializedName("used_data")
    public String usedData;

    @SerializedName("total_data")
    public String totalData;

    @SerializedName("data_unit")
    public String dataUnit;

    @SerializedName("remaining_voice")
    public String remainingVoice;

    @SerializedName("used_voice")
    public String usedVoice;

    @SerializedName("total_voice")
    public String totalVoice;

    @SerializedName("remaining_text")
    public String remainingText;

    @SerializedName("used_text")
    public String usedText;

    @SerializedName("total_text")
    public String totalText;

    @SerializedName("expiry_date")
    public String expiryDate;

    @SerializedName("package_status")
    public String packageStatus; // Active, Exhausted, Expired

    @SerializedName("last_updated")
    public String lastUpdated;

    @SerializedName("is_data_only")
    public boolean isDataOnly;

    public EsimUsageModel() {
    }
}
