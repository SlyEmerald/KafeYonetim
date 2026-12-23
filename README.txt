KAFE YÖNETİM SİSTEMİ

Proje Hakkında:

Kafe Yönetim Sistemi, bir kafenin temel sipariş, masa, menü ve hesap yönetimi 
süreçlerini dijital ortamda kolaylaştırmak amacıyla Java kullanılarak geliştirilmiş 
bir uygulamadır.

Depo Adresi: https://github.com/SlyEmerald/KafeYonetim/tree/main


Gereksinimler ve Java Sürümü:

Bu projeyi derlemek ve çalıştırmak için sisteminizde aşağıdaki sürümün kurulu 
olması gerekmektedir:

- Java Development Kit (JDK): java version "26.0.2" 2026-07-21
                              Java(TM) SE Runtime Environment (build 26.0.2+10-55)
                              Java HotSpot(TM) 64-Bit Server VM (build 26.0.2+10-55, mixed mode, sharing)

- IDE: IntelliJ IDEA 2026.2.3


Kurulum, Derleme ve Çalıştırma Adımları:

1. Depoyu bilgisayarınıza klonlayın veya ZIP olarak indirip çıkartın:
   git clone https://github.com/SlyEmerald/KafeYonetim.git
   cd KafeYonetim

2. Kaynak kodların bulunduğu dizine gidin (eğer kodlar 'src' klasöründeyse):
   cd src

3. Projeyi derleyin:
   javac -d ../bin *.java
   (Not: Proje paket yapısına sahipse ana dizinden şu komutu kullanın:
    javac -d bin src/**/*.java)

4. Projeyi çalıştırın:
   cd ../bin
   java [AnaSinifAdi]
   (Not: [AnaSinifAdi] kısmını main metodunun bulunduğu sınıfın adıyla 
    değiştirin. Örn: java Main)

Not: Projeyi bir IDE (IntelliJ IDEA, Eclipse vb.) üzerinden çalıştırmak 
isterseniz, projeyi IDE ile açıp doğrudan main metodunu barındıran sınıfı 
Run (Çalıştır) seçeneğiyle başlatabilirsiniz.

Tanıtım ve Kullanım Videosu

Projenin çalışma mantığını, arayüzünü ve temel özelliklerini gösteren 
tanıtım videosuna aşağıdaki bağlantıdan ulaşabilirsiniz:

YouTube Bağlantısı: https://youtu.be/UwBlCtPSark?si=Ge4gtnG-Oj2FpER0