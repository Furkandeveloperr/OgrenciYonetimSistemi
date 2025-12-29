package model;

public class Student {
    private int id;
    private String studentNo;
    private String ad;       // name
    private String soyad;    // surname
    private String bolum;    // department
    private int sinif;       // classYear

    // ✅ Parametresiz constructor
    public Student() {}

    public Student(String studentNo, String ad, String soyad, String bolum, int sinif) {
        this.studentNo = studentNo;
        this.ad = ad;
        this.soyad = soyad;
        this.bolum = bolum;
        this.sinif = sinif;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    // ✅ TR isimler
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getBolum() { return bolum; }
    public void setBolum(String bolum) { this.bolum = bolum; }

    public int getSinif() { return sinif; }
    public void setSinif(int sinif) { this.sinif = sinif; }

    // ✅ İngilizce alias (uyumluluk)
    public int getClassYear() { return sinif; }
    public void setClassYear(int v) { this.sinif = v; }

    public String getName() { return ad; }
    public void setName(String v) { this.ad = v; }

    public String getSurname() { return soyad; }
    public void setSurname(String v) { this.soyad = v; }

    public String getDepartment() { return bolum; }
    public void setDepartment(String v) { this.bolum = v; }

    // ✅ SENDEKİ SON HATALAR İÇİN (getFirstName/getLastName/getClassLevel)
    public String getFirstName() { return ad; }
    public void setFirstName(String v) { this.ad = v; }

    public String getLastName() { return soyad; }
    public void setLastName(String v) { this.soyad = v; }

    public int getClassLevel() { return sinif; }
    public void setClassLevel(int v) { this.sinif = v; }
}
