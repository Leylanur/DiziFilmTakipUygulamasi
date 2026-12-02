import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

enum IzlemeDurumu {
  IZLENECEK,
  IZLENIYOR,
  TAMAMLANDI
}

abstract class Icerik {
  private final int id;
  private String ad;
  private String tur;
  private int sure;
  private boolean izlendiMi;
  private double puan;
  private IzlemeDurumu durum;
  private boolean favoriMi;
  private String yorum;
  private String afisYolu;

  public Icerik(int id, String ad, String tur, int sure) {
    this.id = id;
    this.ad = ad;
    this.tur = tur;
    this.sure = Math.max(0, sure);
    this.izlendiMi = false;
    this.puan = 0.0;
    this.durum = IzlemeDurumu.IZLENECEK;
    this.favoriMi = false;
    this.yorum = "";
    this.afisYolu = "";
  }

  public int getId() { return id; }
  public String getAd() { return ad; }
  public String getTur() { return tur; }
  public int getSure() { return sure; }
  public boolean isIzlendiMi() { return izlendiMi; }
  public double getPuan() { return puan; }
  public IzlemeDurumu getDurum() { return durum; }
  public boolean isFavoriMi() { return favoriMi; }
  public String getYorum() { return yorum; }
  public String getAfisYolu() { return afisYolu; }

  public void setIzlendiMi(boolean izlendiMi) { this.izlendiMi = izlendiMi; }
  public void setDurum(IzlemeDurumu durum) { this.durum = durum; }
  public void setFavoriMi(boolean favoriMi) { this.favoriMi = favoriMi; }
  public void setYorum(String yorum) { this.yorum = (yorum == null) ? "" : yorum; }
  public void setAfisYolu(String afisYolu) { this.afisYolu = (afisYolu == null) ? "" : afisYolu; }

  public void setPuan(double puan) {
    if (puan < 0.0) this.puan = 0.0;
    else if (puan > 10.0) this.puan = 10.0;
    else this.puan = puan;
  }

  public void durumuGeriYukle(String ad, String tur, int sure, boolean izlendiMi, double puan, IzlemeDurumu durum) {
    this.ad = ad;
    this.tur = tur;
    this.sure = Math.max(0, sure);
    this.izlendiMi = izlendiMi;
    setPuan(puan);
    this.durum = durum;
  }

  public abstract double tamamlanmaOrani();
  public abstract int toplamSure();
  public abstract int kalanSure();
}

class Film extends Icerik {
  private String yonetmen;

  public Film(int id, String ad, String tur, int sure, String yonetmen) {
    super(id, ad, tur, sure);
    this.yonetmen = yonetmen;
  }

  public String getYonetmen() { return yonetmen; }
  public void setYonetmen(String yonetmen) { this.yonetmen = yonetmen; }

  public void izlendiIsaretle(boolean izlendi) {
    setIzlendiMi(izlendi);
    setDurum(izlendi ? IzlemeDurumu.TAMAMLANDI : IzlemeDurumu.IZLENECEK);
  }

  @Override
  public double tamamlanmaOrani() {
    return isIzlendiMi() ? 100.0 : 0.0;
  }

  @Override
  public int toplamSure() {
    return getSure();
  }

  @Override
  public int kalanSure() {
    return isIzlendiMi() ? 0 : getSure();
  }
}

class Dizi extends Icerik {
  private final List<Integer> sezonBolumSayilari = new ArrayList<>();
  private int izlenenBolum;
  // genel bölüm sırası (1 .. toplamBolum) üzerinden not ve puan saklanır
  private final Map<Integer, String> bolumNotlari = new HashMap<>();
  private final Map<Integer, Double> bolumPuanlari = new HashMap<>();

  public Dizi(int id, String ad, String tur, int sure, int toplamBolum) {
    this(id, ad, tur, sure, new int[]{Math.max(1, toplamBolum)});
  }

  public Dizi(int id, String ad, String tur, int sure, int sezonSayisi, int sezonBasiBolum) {
    super(id, ad, tur, sure);
    int sSayisi = Math.max(1, sezonSayisi);
    int bSayisi = Math.max(1, sezonBasiBolum);
    for (int i = 0; i < sSayisi; i++) {
      sezonBolumSayilari.add(bSayisi);
    }
    this.izlenenBolum = 0;
  }

  public Dizi(int id, String ad, String tur, int sure, int[] sezonBolumleri) {
    super(id, ad, tur, sure);
    sezonBolumleriAyarla(sezonBolumleri, 0);
  }

  public void sezonBolumleriAyarla(int[] sezonBolumleri, int yeniIzlenenBolum) {
    sezonBolumSayilari.clear();
    if (sezonBolumleri == null || sezonBolumleri.length == 0) {
      sezonBolumSayilari.add(1);
    } else {
      for (int b : sezonBolumleri) {
        sezonBolumSayilari.add(Math.max(1, b));
      }
    }
    this.izlenenBolum = Math.max(0, Math.min(yeniIzlenenBolum, getToplamBolum()));
    durumuSenkronizeEt();
  }

  public int getSezonSayisi() {
    return sezonBolumSayilari.size();
  }

  public int getSezonBolumSayisi(int sezonNo) {
    if (sezonNo < 1 || sezonNo > sezonBolumSayilari.size()) return 1;
    return sezonBolumSayilari.get(sezonNo - 1);
  }

  public int[] getSezonBolumSayilariDizisi() {
    int[] dizi = new int[sezonBolumSayilari.size()];
    for (int i = 0; i < sezonBolumSayilari.size(); i++) {
      dizi[i] = sezonBolumSayilari.get(i);
    }
    return dizi;
  }

  public String sezonBolumleriMetni() {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < sezonBolumSayilari.size(); i++) {
      if (i > 0) sb.append(", ");
      sb.append(sezonBolumSayilari.get(i));
    }
    return sb.toString();
  }

  public int getToplamBolum() {
    int toplam = 0;
    for (int b : sezonBolumSayilari) {
      toplam += b;
    }
    return Math.max(1, toplam);
  }

  public int getIzlenenBolum() {
    return izlenenBolum;
  }

  public int genelBolumNo(int sezonNo, int bolumNo) {
    int s = Math.max(1, Math.min(sezonNo, getSezonSayisi()));
    int sBolumSayisi = getSezonBolumSayisi(s);
    int b = Math.max(1, Math.min(bolumNo, sBolumSayisi));

    int oncekiToplam = 0;
    for (int i = 1; i < s; i++) {
      oncekiToplam += getSezonBolumSayisi(i);
    }
    return oncekiToplam + b;
  }

  // izlenen bölüme göre mevcut sezon ve bölüm etiketi (ör. S02B05)
  public String mevcutSezonBolumEtiketi() {
    int toplam = getToplamBolum();
    if (izlenenBolum <= 0) return "S01B00";
    int aktif = Math.min(izlenenBolum, toplam);

    int gecen = 0;
    for (int s = 1; s <= getSezonSayisi(); s++) {
      int sBolum = getSezonBolumSayisi(s);
      if (aktif <= gecen + sBolum) {
        int bolumIcinde = aktif - gecen;
        return String.format("S%02dB%02d", s, bolumIcinde);
      }
      gecen += sBolum;
    }
    int sonSezon = getSezonSayisi();
    return String.format("S%02dB%02d", sonSezon, getSezonBolumSayisi(sonSezon));
  }

  public void bolumIlerlet() {
    if (izlenenBolum < getToplamBolum()) {
      izlenenBolum++;
    }
    durumuSenkronizeEt();
  }

  public void bolumIzle(int bolumSayisi) {
    if (bolumSayisi <= 0) return;
    this.izlenenBolum = Math.min(getToplamBolum(), this.izlenenBolum + bolumSayisi);
    durumuSenkronizeEt();
  }

  private void durumuSenkronizeEt() {
    int toplam = getToplamBolum();
    if (izlenenBolum >= toplam) {
      setDurum(IzlemeDurumu.TAMAMLANDI);
      setIzlendiMi(true);
    } else if (izlenenBolum > 0) {
      setDurum(IzlemeDurumu.IZLENIYOR);
      setIzlendiMi(false);
    } else {
      setDurum(IzlemeDurumu.IZLENECEK);
      setIzlendiMi(false);
    }
  }

  public void sezonVeBolumGeriYukle(int sezonSayisi, int sezonBasiBolum, int izlenenBolum) {
    int sSayisi = Math.max(1, sezonSayisi);
    int bSayisi = Math.max(1, sezonBasiBolum);
    int[] dizi = new int[sSayisi];
    for (int i = 0; i < sSayisi; i++) dizi[i] = bSayisi;
    sezonBolumleriAyarla(dizi, izlenenBolum);
  }

  public void bolumDurumunuGeriYukle(int toplamBolum, int izlenenBolum) {
    sezonBolumleriAyarla(new int[]{Math.max(1, toplamBolum)}, izlenenBolum);
  }

  public String getBolumNotu(int genelBolumNo) {
    return bolumNotlari.getOrDefault(genelBolumNo, "");
  }

  public void setBolumNotu(int genelBolumNo, String not) {
    if (not == null || not.trim().isEmpty()) {
      bolumNotlari.remove(genelBolumNo);
    } else {
      bolumNotlari.put(genelBolumNo, not.trim());
    }
  }

  public String getSezonBolumNotu(int sezon, int bolum) {
    return getBolumNotu(genelBolumNo(sezon, bolum));
  }

  public void setSezonBolumNotu(int sezon, int bolum, String not) {
    setBolumNotu(genelBolumNo(sezon, bolum), not);
  }

  public boolean sezondaNotVarMi(int sezon) {
    int sBolum = getSezonBolumSayisi(sezon);
    for (int b = 1; b <= sBolum; b++) {
      if (!getSezonBolumNotu(sezon, b).isEmpty()) return true;
    }
    return false;
  }

  public Map<Integer, String> getTumBolumNotlari() {
    return bolumNotlari;
  }

  public double getBolumPuani(int genelBolumNo) {
    return bolumPuanlari.getOrDefault(genelBolumNo, 0.0);
  }

  public void setBolumPuani(int genelBolumNo, double yildiz) {
    if (yildiz <= 0.0) {
      bolumPuanlari.remove(genelBolumNo);
    } else {
      bolumPuanlari.put(genelBolumNo, Math.max(0.5, Math.min(5.0, yildiz)));
    }
  }

  public double getSezonBolumPuani(int sezon, int bolum) {
    return getBolumPuani(genelBolumNo(sezon, bolum));
  }

  public void setSezonBolumPuani(int sezon, int bolum, double yildiz) {
    setBolumPuani(genelBolumNo(sezon, bolum), yildiz);
  }

  public Map<Integer, Double> getTumBolumPuanlari() {
    return bolumPuanlari;
  }

  public double ortalamaBolumPuani() {
    if (bolumPuanlari.isEmpty()) return 0.0;
    double toplam = 0.0;
    for (double p : bolumPuanlari.values()) {
      toplam += p;
    }
    return toplam / bolumPuanlari.size();
  }

  @Override
  public double tamamlanmaOrani() {
    int toplam = getToplamBolum();
    if (toplam <= 0) return 0.0;
    return (izlenenBolum * 100.0) / toplam;
  }

  @Override
  public int toplamSure() {
    return getSure() * getToplamBolum();
  }

  @Override
  public int kalanSure() {
    return getSure() * Math.max(0, getToplamBolum() - izlenenBolum);
  }
}

class Node {
  Icerik veri;
  Node onceki;
  Node sonraki;

  public Node(Icerik veri) {
    this.veri = veri;
  }
}

class DoublyLinkedList {
  private Node bas;
  private Node son;
  private int boyut;

  public void ekle(Icerik veri) {
    Node yeni = new Node(veri);
    if (bas == null) {
      bas = son = yeni;
    } else {
      son.sonraki = yeni;
      yeni.onceki = son;
      son = yeni;
    }
    boyut++;
  }

  public boolean sil(int id) {
    Node gecici = bas;
    while (gecici != null) {
      if (gecici.veri.getId() == id) {
        if (gecici.onceki != null) gecici.onceki.sonraki = gecici.sonraki;
        else bas = gecici.sonraki;

        if (gecici.sonraki != null) gecici.sonraki.onceki = gecici.onceki;
        else son = gecici.onceki;

        boyut--;
        return true;
      }
      gecici = gecici.sonraki;
    }
    return false;
  }

  public Icerik ara(int id) {
    Node gecici = bas;
    while (gecici != null) {
      if (gecici.veri.getId() == id) return gecici.veri;
      gecici = gecici.sonraki;
    }
    return null;
  }

  public int getBoyut() {
    return boyut;
  }

  public Icerik[] diziyeCevir() {
    Icerik[] dizi = new Icerik[boyut];
    Node gecici = bas;
    int i = 0;
    while (gecici != null) {
      dizi[i++] = gecici.veri;
      gecici = gecici.sonraki;
    }
    return dizi;
  }
}

public class ArsivTest {
  public static void main(String[] args) {
    DoublyLinkedList liste = new DoublyLinkedList();
    Film f1 = new Film(1, "Inception", "Bilim Kurgu", 148, "Christopher Nolan");
    Dizi d1 = new Dizi(2, "Dark", "Gerilim", 60, new int[]{10, 8, 8});
    d1.bolumIzle(10);

    liste.ekle(f1);
    liste.ekle(d1);
    System.out.println("Arşivdeki toplam kayıt: " + liste.getBoyut());
  }
}