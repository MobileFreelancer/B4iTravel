package com.b4itravel.app.model.esim;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class OperatorModel implements Serializable {

    @SerializedName("name")
    public String name;

    @SerializedName("supported_networks")
    public List<String> supportedNetworks;

    @SerializedName("supported_countries")
    public List<String> supportedCountries;

    @SerializedName("network_technology")
    public String networkTechnology; // 4G, 5G, 3G/4G/5G

    public OperatorModel() {
    }

    public OperatorModel(String name, List<String> supportedNetworks, List<String> supportedCountries, String networkTechnology) {
        this.name = name;
        this.supportedNetworks = supportedNetworks;
        this.supportedCountries = supportedCountries;
        this.networkTechnology = networkTechnology;
    }
}
