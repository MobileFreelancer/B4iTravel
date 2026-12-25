package com.b4itravel.app.utils;

import com.ciyashop.library.apicall.URLS;

public class APIS {

    // Staging config for eSIM API testing. Switch back to live after sign-off.
    public final String APP_URL = "https://webdev.b4i.travel/";
    public final String WOO_MAIN_URL = APP_URL + "wp-json/wc/v2/";
    public final String MAIN_URL = APP_URL + "wp-json/pgs-woo-api/v1/";
    public static final String CONSUMERKEY = "T9Lw5ugOE9iW";
    public static final String CONSUMERSECRET = "GGdQ39VlNFnWIiIsDE8tHairel0wtTZMfg7Pk3L1Mi9s2l5a";
    public static final String OAUTH_TOKEN = "a7EHReyVjJakn3qnBVRbR883";
    public static final String OAUTH_TOKEN_SECRET = "ntmt2b2SnwBfVkhQ8Q593pdraUqs6TkOlMm3FFoSpsVluZ8K";
    public static final String WOOCONSUMERKEY = "ck_4fc426d5ce5811f91208c4c24b020bdfac88d4b2";
    public static final String WOOCONSUMERSECRET = "cs_3d4fda3eabcec32f0bc18cf08ed64a21ae9e86ca";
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