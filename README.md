# Öğrenci Yönetim Sistemi

Bu proje, Nesne Tabanlı Programlama dersi kapsamında geliştirilmiş
Java tabanlı bir masaüstü öğrenci yönetim sistemidir. Projenin amacı,
öğrenci, öğretmen ve yönetici işlemlerinin tek bir sistem üzerinden
düzenli ve kolay bir şekilde yönetilmesini sağlamaktır.

Uygulama Java programlama dili kullanılarak Eclipse IDE üzerinde
geliştirilmiştir. Kullanıcı arayüzü Java Swing kütüphanesi ile
oluşturulmuş olup, masaüstü ortamında çalışmaktadır. Verilerin
kalıcı olarak saklanabilmesi için SQLite veritabanı kullanılmıştır.

Sistem içerisinde kullanıcı girişi bulunmaktadır. Kullanıcılar
sisteme giriş yaptıktan sonra yetkilerine göre farklı ekranlara
yönlendirilmektedir. Yönetici kullanıcılar öğrenci ve öğretmen
işlemlerini yönetebilirken, öğrenciler kendilerine ait notları ve
duyuruları görüntüleyebilmektedir.

Proje yapısı, kodun daha anlaşılır ve düzenli olması amacıyla
5 farklı paket olacak şekilde tasarlanmıştır. Bu paketleme yapısı
sayesinde her sınıfın görevi net bir şekilde ayrılmıştır.

## 🎥 Proje Tanıtım Videosu
https://youtu.be/cxJyyy-cqcM

## 📂 Proje Yapısı

- **app**  
  Uygulamanın çalışmasını başlatan Main sınıfı bu pakette yer almaktadır.

- **dao**  
  Veritabanı ile ilgili tüm işlemler bu pakette toplanmıştır.
  Öğrenci, ders, not, kullanıcı ve duyuru işlemlerini yapan DAO
  sınıfları bu pakette bulunmaktadır.

- **model**  
  Öğrenci, öğretmen, kullanıcı ve duyuru gibi sistemde kullanılan
  temel veri sınıfları bu pakette yer almaktadır.

- **ui**  
  Kullanıcıların etkileşimde bulunduğu tüm arayüz ekranları ve
  paneller bu pakette bulunmaktadır. Giriş ekranı, öğrenci,
  öğretmen ve yönetici ekranları bu pakette yer almaktadır.

- **util**  
  Veritabanı bağlantısı ve tarih işlemleri gibi ortak kullanılan
  yardımcı sınıflar bu pakette toplanmıştır.

## 🛠 Kullanılan Teknolojiler
- Java
- Java Swing
- SQLite
- Eclipse IDE
- Git & GitHub
