import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class DosyaYoneticisi {

    public static String dosyaAdiOlustur(String kimlik) {
        if (kimlik == null || kimlik.trim().isEmpty()) {
            return "arsiv_verileri.txt";
        }
        String guvenli = kimlik.trim().toLowerCase().replaceAll("[^a-z0-9]", "_");
        return "arsiv_" + guvenli + ".txt";
    }

    private static String metinKodla(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.replace("\\", "\\\\")
                .replace(";", "\\s")
                .replace("|", "\\p")
                .replace(":", "\\c")
                .replace("\n", "\\n")
                .replace("\r", "");
    }

    private static String metinCoz(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.replace("\\n", "\n")
                .replace("\\c", ":")
                .replace("\\p", "|")
                .replace("\\s", ";")
                .replace("\\\\", "\\");
    }

    private static String sezonBolumListesiniKodla(Dizi d) {
        int[] dizi = d.getSezonBolumSayilariDizisi();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dizi.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(dizi[i]);
        }
        return sb.toString();
    }

    private static int[] sezonBolumListesiniCoz(String veri, int varsayilanToplamBolum) {
        if (veri == null || veri.trim().isEmpty()) {
            return new int[]{Math.max(1, varsayilanToplamBolum)};
        }
        String[] parcalar = veri.split(",");
        int[] sonuc = new int[parcalar.length];
        int gecerliAdet = 0;
        for (String p : parcalar) {
            try {
                int val = Integer.parseInt(p.trim());
                if (val >= 1 && val <= 1000) {
                    sonuc[gecerliAdet++] = val;
                }
            } catch (NumberFormatException ignored) {}
        }
        if (gecerliAdet == 0) {
            return new int[]{Math.max(1, varsayilanToplamBolum)};
        }
        int[] kirpilmis = new int[gecerliAdet];
        System.arraycopy(sonuc, 0, kirpilmis, 0, gecerliAdet);
        return kirpilmis;
    }

    private static String bolumNotlariniKodla(Dizi d) {
        Map<Integer, String> notlar = d.getTumBolumNotlari();
        if (notlar.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, String> entry : notlar.entrySet()) {
            if (sb.length() > 0) sb.append("|");
            sb.append(entry.getKey()).append(":").append(metinKodla(entry.getValue()));
        }
        return sb.toString();
    }

    private static void bolumNotlariniCoz(Dizi d, String veri) {
        if (veri == null || veri.isEmpty()) return;
        String[] parcalar = veri.split("\\|");
        for (String parca : parcalar) {
            int ikiNokta = parca.indexOf(':');
            if (ikiNokta > 0) {
                try {
                    int bolumNo = Integer.parseInt(parca.substring(0, ikiNokta));
                    String metin = metinCoz(parca.substring(ikiNokta + 1));
                    d.setBolumNotu(bolumNo, metin);
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private static String bolumPuanlariniKodla(Dizi d) {
        Map<Integer, Double> puanlar = d.getTumBolumPuanlari();
        if (puanlar.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Double> entry : puanlar.entrySet()) {
            if (sb.length() > 0) sb.append("|");
            sb.append(entry.getKey()).append(":").append(entry.getValue());
        }
        return sb.toString();
    }

    private static void bolumPuanlariniCoz(Dizi d, String veri) {
        if (veri == null || veri.isEmpty()) return;
        String[] parcalar = veri.split("\\|");
        for (String parca : parcalar) {
            int ikiNokta = parca.indexOf(':');
            if (ikiNokta > 0) {
                try {
                    int bolumNo = Integer.parseInt(parca.substring(0, ikiNokta));
                    double puan = Double.parseDouble(parca.substring(ikiNokta + 1));
                    d.setBolumPuani(bolumNo, puan);
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    public static void kaydet(String dosyaAdi, DoublyLinkedList arsiv, IzlemePlaniKuyrugu kuyruk) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(dosyaAdi), StandardCharsets.UTF_8))) {
            for (Icerik icerik : arsiv.diziyeCevir()) {
                boolean sirada = kuyruk.planda(icerik.getId());
                if (icerik instanceof Film) {
                    Film f = (Film) icerik;
                    pw.println("FILM;"
                            + f.getId() + ";"
                            + metinKodla(f.getAd()) + ";"
                            + metinKodla(f.getTur()) + ";"
                            + f.getSure() + ";"
                            + metinKodla(f.getYonetmen()) + ";"
                            + f.isIzlendiMi() + ";"
                            + f.getPuan() + ";"
                            + f.getDurum().name() + ";"
                            + f.isFavoriMi() + ";"
                            + sirada + ";"
                            + metinKodla(f.getYorum()) + ";"
                            + metinKodla(f.getAfisYolu()));
                } else if (icerik instanceof Dizi) {
                    Dizi d = (Dizi) icerik;
                    pw.println("DIZI;"
                            + d.getId() + ";"
                            + metinKodla(d.getAd()) + ";"
                            + metinKodla(d.getTur()) + ";"
                            + d.getSure() + ";"
                            + d.getToplamBolum() + ";"
                            + d.getIzlenenBolum() + ";"
                            + d.isIzlendiMi() + ";"
                            + d.getPuan() + ";"
                            + d.getDurum().name() + ";"
                            + d.isFavoriMi() + ";"
                            + sirada + ";"
                            + metinKodla(d.getYorum()) + ";"
                            + metinKodla(d.getAfisYolu()) + ";"
                            + bolumNotlariniKodla(d) + ";"
                            + bolumPuanlariniKodla(d) + ";"
                            + sezonBolumListesiniKodla(d));
                }
            }
        } catch (IOException e) {
            System.err.println("Dosya kaydetme hatası (" + dosyaAdi + "): " + e.getMessage());
        }
    }

    public static int yukle(String dosyaAdi, DoublyLinkedList arsiv, IzlemePlaniKuyrugu kuyruk, Map<Integer, YiginTest> yiginHaritasi) {
        File dosya = new File(dosyaAdi);
        int enYuksekId = 0;

        if (!dosya.exists()) {
            return 1;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                String[] p = satir.split(";", -1);
                String tip = p[0];

                if ("FILM".equals(tip) && p.length >= 13) {
                    int id = Integer.parseInt(p[1]);
                    String ad = metinCoz(p[2]);
                    String tur = metinCoz(p[3]);
                    int sure = Integer.parseInt(p[4]);
                    String yonetmen = metinCoz(p[5]);
                    boolean izlendi = Boolean.parseBoolean(p[6]);
                    double puan = Double.parseDouble(p[7]);
                    IzlemeDurumu durum = IzlemeDurumu.valueOf(p[8]);
                    boolean favori = Boolean.parseBoolean(p[9]);
                    boolean sirada = Boolean.parseBoolean(p[10]);
                    String yorum = metinCoz(p[11]);
                    String afis = metinCoz(p[12]);

                    Film f = new Film(id, ad, tur, sure, yonetmen);
                    f.durumuGeriYukle(ad, tur, sure, izlendi, puan, durum);
                    f.setFavoriMi(favori);
                    f.setYorum(yorum);
                    f.setAfisYolu(afis);

                    arsiv.ekle(f);
                    yiginHaritasi.put(id, new YiginTest(f));
                    if (sirada && durum != IzlemeDurumu.TAMAMLANDI) {
                        kuyruk.sirayaEkle(f);
                    }
                    enYuksekId = Math.max(enYuksekId, id);

                } else if ("DIZI".equals(tip) && p.length >= 14) {
                    int id = Integer.parseInt(p[1]);
                    String ad = metinCoz(p[2]);
                    String tur = metinCoz(p[3]);
                    int sure = Integer.parseInt(p[4]);
                    int toplamBolum = Integer.parseInt(p[5]);
                    int izlenenBolum = Integer.parseInt(p[6]);
                    boolean izlendi = Boolean.parseBoolean(p[7]);
                    double puan = Double.parseDouble(p[8]);
                    IzlemeDurumu durum = IzlemeDurumu.valueOf(p[9]);
                    boolean favori = Boolean.parseBoolean(p[10]);
                    boolean sirada = Boolean.parseBoolean(p[11]);
                    String yorum = metinCoz(p[12]);
                    String afis = metinCoz(p[13]);

                    int[] sezonBolumleri;
                    if (p.length >= 17 && !p[16].trim().isEmpty()) {
                        sezonBolumleri = sezonBolumListesiniCoz(p[16], toplamBolum);
                    } else if (p.length >= 18) {
                        int sSayisi = Math.max(1, Integer.parseInt(p[16]));
                        int bSayisi = Math.max(1, Integer.parseInt(p[17]));
                        sezonBolumleri = new int[sSayisi];
                        for (int i = 0; i < sSayisi; i++) sezonBolumleri[i] = bSayisi;
                    } else {
                        sezonBolumleri = new int[]{Math.max(1, toplamBolum)};
                    }

                    Dizi d = new Dizi(id, ad, tur, sure, sezonBolumleri);
                    d.sezonBolumleriAyarla(sezonBolumleri, izlenenBolum);
                    d.durumuGeriYukle(ad, tur, sure, izlendi, puan, durum);
                    d.setFavoriMi(favori);
                    d.setYorum(yorum);
                    d.setAfisYolu(afis);

                    if (p.length >= 15) {
                        bolumNotlariniCoz(d, p[14]);
                    }
                    if (p.length >= 16) {
                        bolumPuanlariniCoz(d, p[15]);
                    }

                    arsiv.ekle(d);
                    yiginHaritasi.put(id, new YiginTest(d));
                    if (sirada && durum != IzlemeDurumu.TAMAMLANDI) {
                        kuyruk.sirayaEkle(d);
                    }
                    enYuksekId = Math.max(enYuksekId, id);
                }
            }
        } catch (Exception e) {
            System.err.println("Dosya okuma hatası (" + dosyaAdi + "): " + e.getMessage());
        }

        return enYuksekId + 1;
    }
}