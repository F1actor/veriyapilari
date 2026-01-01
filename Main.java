import java.util.Scanner;

public class Main {

    // --- DÜĞÜM SINIFI ---
    // Her bir başlığı temsil eden yapı.
    // LinkedList mantığını kendimiz kuruyoruz.
    static class Dugum {
        String baslik;      // Başlığın metni (Örn: "Giriş")
        Dugum sonraki;      // Yanındaki başlık (Kardeş)
        Dugum alt;          // Altındaki başlık (Çocuk)

        public Dugum(String baslik) {
            this.baslik = baslik;
            this.sonraki = null;
            this.alt = null;
        }
    }

    // Listenin en başını (Kökünü) tutan değişken.
    static Dugum baslangic = null; 

    public static void main(String[] args) {
        // Program başlarken hocanın istediği o uzun listeyi otomatik yüklüyoruz.
        hazirVerileriYukle(); 

        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Sistem Hazır. Komut bekleniyor...");
        System.out.println("Örnekler: 'yazdir', 'Ekle, 1.2, Yeni Baslik', 'cikis'");

        // Sonsuz döngü: Kullanıcı 'cikis' yazana kadar çalışır.
        while (true) {
            System.out.print("> "); // Kullanıcı giriş yapsın diye işaret
            String satir = scanner.nextLine(); 

            // Boş enter'a basılırsa döngü başa dönsün
            if (satir.trim().isEmpty()) continue;

            // Virgül ile ayırıyoruz: "Ekle, 1.2, Başlık" -> ["Ekle", " 1.2", " Başlık"]
            String[] parcalar = satir.split(","); 
            String komut = parcalar[0].trim();

            if (komut.equalsIgnoreCase("yazdir")) {
                System.out.println("\n--- İÇİNDEKİLER TABLOSU ---");
                if (baslangic != null) {
                    // Recursive (kendini çağıran) fonksiyonla yazdırıyoruz
                    listeyiYazdir(baslangic, "");
                } else {
                    System.out.println("Liste şu an boş.");
                }
                System.out.println("---------------------------\n");
            } 
            else if (komut.equalsIgnoreCase("Ekle")) {
                // Ekleme formatı kontrolü
                if (parcalar.length >= 3) {
                    String pozisyon = parcalar[1].trim(); // Örn: 1.2
                    String baslikAdi = parcalar[2].trim(); // Örn: Giriş
                    elemanEkle(pozisyon, baslikAdi);
                } else {
                    System.out.println("Hatalı format! Doğrusu: Ekle, 1.2, Başlık");
                }
            } 
            else if (komut.equalsIgnoreCase("cikis")) {
                System.out.println("Program kapatılıyor...");
                break;
            }
            else {
                System.out.println("Geçersiz komut.");
            }
        }
    }

    // --- EKLEME FONKSİYONU (NAVİGASYON) ---
    // Bu fonksiyon "1.2.1" gibi adresi parçalar ve doğru yere gider.
    public static void elemanEkle(String pozisyon, String ad) {
        // Noktalara göre parçala: "1.2.1" -> ["1", "2", "1"]
        // \\. işareti regex'te nokta demektir.
        String[] indeksler = pozisyon.split("\\."); 
        
        // Ebeveyn (Parent) düğümü takip etmek için.
        // Başlangıçta null yani en üst seviyedeyiz.
        Dugum ebeveyn = null;

        // Hedeflenen son rakam hariç, diğerleri klasör yoludur. O yolda ilerliyoruz.
        for (int i = 0; i < indeksler.length - 1; i++) {
            int gidilecekSira = Integer.parseInt(indeksler[i]);
            
            // Eğer ebeveyn null ise ana listede arıyoruz, değilse alt listede.
            Dugum gezgin = (ebeveyn == null) ? baslangic : ebeveyn.alt;
            
            int sayac = 1;
            // İstenilen sıraya kadar ilerle
            while (gezgin != null && sayac < gidilecekSira) {
                gezgin = gezgin.sonraki;
                sayac++;
            }

            // Eğer yol üzerinde öyle bir başlık yoksa hata verip çıkıyoruz.
            if (gezgin == null) {
                System.out.println("Hata: " + pozisyon + " konumuna giden üst başlıklar bulunamadı.");
                return;
            }

            // Bir alt kata iniyoruz.
            ebeveyn = gezgin;
        }

        // Döngü bitti, artık ekleme yapacağımız listeyi (ebeveynin altı) bulduk.
        // Son rakam bizim o listedeki sıra numaramız.
        int hedefSira = Integer.parseInt(indeksler[indeksler.length - 1]);
        
        // Asıl eklemeyi yapan yardımcı fonksiyonu çağırıyoruz.
        listeyeBagla(ebeveyn, hedefSira, ad);
    }

    // --- LİSTEYE BAĞLAMA (LINKED LIST MANTIĞI) ---
    // Bu fonksiyon doğru sıraya düğümü yerleştirir (Araya, başa veya sona).
    public static void listeyeBagla(Dugum ebeveyn, int sira, String ad) {
        // Hangi listenin başındayız?
        Dugum listeBasi = (ebeveyn == null) ? baslangic : ebeveyn.alt;

        // KURAL: Aynı isim kontrolü
        Dugum kontrol = listeBasi;
        while (kontrol != null) {
            if (kontrol.baslik.equalsIgnoreCase(ad)) {
                System.out.println("Uyarı: Bu seviyede '" + ad + "' zaten var, eklenmedi.");
                return;
            }
            kontrol = kontrol.sonraki;
        }

        Dugum yeniDugum = new Dugum(ad);

        // Durum 1: Liste boşsa direkt başa ekle.
        if (listeBasi == null) {
            if (ebeveyn == null) baslangic = yeniDugum;
            else ebeveyn.alt = yeniDugum;
            
            if (sira != 1) System.out.println("Bilgi: Liste boş olduğu için mecburen 1. sıraya eklendi.");
            return;
        }

        // Durum 2: 1. sıraya ekleme isteği (Listenin başına ekleme)
        if (sira == 1) {
            yeniDugum.sonraki = listeBasi;
            if (ebeveyn == null) baslangic = yeniDugum;
            else ebeveyn.alt = yeniDugum;
            return;
        }

        // Durum 3: Araya veya Sona ekleme
        Dugum gezgin = listeBasi;
        int sayac = 1;

        // Hedef sıranın BİR ÖNCESİNE kadar gitmeliyiz.
        // Eğer liste o kadar uzun değilse, gidebildiğimiz son yere kadar gidiyoruz.
        while (gezgin.sonraki != null && sayac < sira - 1) {
            gezgin = gezgin.sonraki;
            sayac++;
        }

        // Bağlantıları yapıyoruz
        yeniDugum.sonraki = gezgin.sonraki;
        gezgin.sonraki = yeniDugum;

        // Eğer kullanıcı 10. sıra dedi ama biz 3. sıraya eklediysek bilgi ver.
        if (sayac < sira - 1) {
            System.out.println("Bilgi: İstenilen sıra çok büyük, listenin sonuna (" + (sayac + 1) + ". sıraya) eklendi.");
        }
    }

    // --- YAZDIRMA FONKSİYONU (RECURSIVE) ---
    // Ağacı dolaşır ve girintili şekilde yazar.
    public static void listeyiYazdir(Dugum dugum, String numaraOnEki) {
        int sayac = 1;
        Dugum gezgin = dugum;

        while (gezgin != null) {
            // Numarayı oluştur: "1." + "1." = "1.1."
            String guncelNumara = numaraOnEki + sayac + ".";

            // Girinti (Boşluk) ayarı
            String bosluk = "";
            for (int i = 0; i < numaraOnEki.length(); i++) {
                bosluk += "  "; // Her seviye için 2 boşluk
            }

            System.out.println(bosluk + guncelNumara + " " + gezgin.baslik);

            // Eğer alt başlıkları varsa, fonksiyon kendini tekrar çağırır (Recursion)
            if (gezgin.alt != null) {
                listeyiYazdir(gezgin.alt, guncelNumara);
            }

            gezgin = gezgin.sonraki;
            sayac++;
        }
    }

    // --- HAZIR VERİLERİ YÜKLEME ---
    // Hocanın mailde istediği tabloyu otomatik oluşturur.
    public static void hazirVerileriYukle() {
        // 1. Ünite
        elemanEkle("1", "Veri Yapıları ve Algoritmalar");
        elemanEkle("1.1", "Veri Yapısı Nedir");
        elemanEkle("1.2", "Algoritma Nedir");
        elemanEkle("1.2.1", "Kaba Kod");
        elemanEkle("1.2.2", "Akış Şeması");
        elemanEkle("1.2.3", "Algoritma Analizi");
        elemanEkle("1.2.3.1", "En İyi Durum Analizi");
        elemanEkle("1.2.3.2", "Ortalama Durum Analizi");
        elemanEkle("1.2.3.3", "En Kötü Durum Analizi");

        // 2. Ünite
        elemanEkle("2", "Sıralama");
        elemanEkle("2.1", "Sıralama Nedir");
        elemanEkle("2.2", "Sıralama Algoritmaları");
        elemanEkle("2.2.1", "Araya Sokma Sıralaması");
        elemanEkle("2.2.1.1", "Kaba Kodu");
        elemanEkle("2.2.1.1.1", "C Kodu");
        elemanEkle("2.2.1.1.2", "Java Kodu");
        elemanEkle("2.2.1.1.2.1", "Ekleme");
        elemanEkle("2.2.1.1.2.2", "Silme");
        elemanEkle("2.2.1.1.2.2", "Gezinme"); // PDF'te burası aynı numara verilmiş, sona eklenir.

        elemanEkle("2.2.1.2", "Örnekler");
        elemanEkle("2.2.1.2.1", "Örnek 1");
        elemanEkle("2.2.1.2.2", "Örnek 2");

        elemanEkle("2.2.1.3", "Algoritmanın Analizi");
        elemanEkle("2.2.2", "Seçmeli Sıralama");
        elemanEkle("2.2.3", "Kabarcık Sıralama");

        // 3. ve 4. Üniteler
        elemanEkle("3", "Arama");
        elemanEkle("4", "Ağaçlar");
        elemanEkle("4.1", "Ağaç Nedir");
    }
}