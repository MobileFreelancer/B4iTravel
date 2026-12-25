package com.b4itravel.app.repository.esim;

public class EsimRepositoryProvider {

    private static boolean USE_DUMMY_DATA = false;

    private static EsimRepository esimRepository;
    private static TopUpRepository topUpRepository;

    public static synchronized EsimRepository getEsimRepository() {
        if (esimRepository == null) {
            if (USE_DUMMY_DATA) {
                esimRepository = new DummyEsimRepository();
            } else {
                esimRepository = new ApiEsimRepository();
            }
        }
        return esimRepository;
    }

    public static synchronized TopUpRepository getTopUpRepository() {
        if (topUpRepository == null) {
            if (USE_DUMMY_DATA) {
                topUpRepository = new DummyTopUpRepository();
            } else {
                topUpRepository = new ApiTopUpRepository();
            }
        }
        return topUpRepository;
    }

    public static void setUseDummyData(boolean useDummy) {
        USE_DUMMY_DATA = useDummy;
        esimRepository = null;
        topUpRepository = null;
    }
}
