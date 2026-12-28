package com.eralp.base.domain;

public interface Kisi {
    String getId();
    String getAd();
    String getSoyad();
    String getTc();
    void setAd(String ad);
    void setSoyad(String soyad);
    void setTc(String tc);

    default String kimlikOzeti() {
        String tc = getTc();
        return tc == null || tc.length() != 11 ? "—" : "•••••••" + tc.substring(7);
    }

    default String etiket() {
        return "%s %s · %s".formatted(getAd(), getSoyad(), kimlikOzeti());
    }
}
