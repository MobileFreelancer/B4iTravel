package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class EsimInstallationModel implements Serializable {

    @SerializedName("qr_code_url")
    public String qrCodeUrl;

    @SerializedName("lpa")
    public String lpa;

    @SerializedName("matching_id")
    public String matchingId;

    @SerializedName("apn_type")
    public String apnType;

    @SerializedName("apn_value")
    public String apnValue;

    @SerializedName("qr_instructions")
    public List<String> qrInstructions;

    @SerializedName("manual_instructions")
    public List<String> manualInstructions;

    public EsimInstallationModel() {
    }
}
