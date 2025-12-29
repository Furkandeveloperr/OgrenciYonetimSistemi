package model;

public class Teacher {

    private int id;
    private String ad;
    private String soyad;
    private String unvan;
    private String brans;

    public Teacher() {
    }

    public Teacher(int id, String ad, String soyad, String unvan, String brans) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.unvan = unvan;
        this.brans = brans;
    }

    public Teacher(int id, String ad, String soyad) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getUnvan() {
        return unvan;
    }

    public void setUnvan(String unvan) {
        this.unvan = unvan;
    }

    public String getBrans() {
        return brans;
    }

    public void setBrans(String brans) {
        this.brans = brans;
    }

    @Override
    public String toString() {
        String u = (unvan == null || unvan.trim().isEmpty()) ? "" : (unvan + " ");
        return u + ad + " " + soyad;
    }
}
