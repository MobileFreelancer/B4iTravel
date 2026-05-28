package com.b4itravel.app.utils;

import com.ciyashop.library.apicall.URLS;

public class APIS {

    //TODO:Copy and Paste URL and Key Below from Admin Panel.
    public final String APP_URL = "https://b4i.travel/";
    public final String WOO_MAIN_URL = APP_URL + "wp-json/wc/v2/";
    public final String MAIN_URL = APP_URL + "wp-json/pgs-woo-api/v1/";
    public static final String CONSUMERKEY = "yzu3y5SUhysC";
    public static final String CONSUMERSECRET = "bb4P1FpMee5WKARiF3L3rsxGrhhIHyhY2SpqWsvo4CXpqD6K";
    public static final String OAUTH_TOKEN = "ksZOFi46THrbKPM4cMVZzfkS";
    public static final String OAUTH_TOKEN_SECRET = "MvuH7MOJtzu85UHw9JMbi38mQ2LApzkCaEj4ZMYEfNfHWcjC";
    public static final String WOOCONSUMERKEY = "ck_b9a2b6f0c2e9912c4389a053f23d6153f057714f";
    public static final String WOOCONSUMERSECRET = "cs_21d1a99baf387d24a6dd3b5142e4caab902bc3ba";
    public static final String version = "5.0.0";
    public static final String purchasekey = "ea75e9f8-dc16-4937-8fc0-b1c5f58fb436";
    public APIS() {
        URLS.APP_URL = APP_URL;
        URLS.NATIVE_API = APP_URL + "wp-json/wc/v3/";
        URLS.WOO_MAIN_URL = WOO_MAIN_URL;
        URLS.MAIN_URL = MAIN_URL;
        URLS.version = version;
        URLS.CONSUMERKEY = CONSUMERKEY;
        URLS.CONSUMERSECRET = CONSUMERSECRET;
        URLS.OAUTH_TOKEN = OAUTH_TOKEN;
        URLS.OAUTH_TOKEN_SECRET = OAUTH_TOKEN_SECRET;
        URLS.WOOCONSUMERKEY = WOOCONSUMERKEY;
        URLS.WOOCONSUMERSECRET = WOOCONSUMERSECRET;
        // URLS.PURCHASE_KEY = purchasekey;
    }

}