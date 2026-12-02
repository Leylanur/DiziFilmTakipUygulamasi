import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class GirisArayuzu extends JFrame {
    // ana arayüz ile aynı renk paleti
    private static final Color BG_TUVAL = new Color(17, 18, 21);         // #111215
    private static final Color BG_KART = new Color(29, 32, 38);          // #1D2026
    private static final Color BG_GIRIS = new Color(40, 44, 52);         // #282C34
    private static final Color KENARLIK = new Color(48, 53, 63);         // #30353F

    private static final Color YAZI_ANA = new Color(245, 245, 247);      // #F5F5F7
    private static final Color YAZI_IKINCIL = new Color(152, 160, 174);  // #98A0AE

    private static final Color KEHRIBAR = new Color(245, 176, 65);       // #F5B041
    private static final Color YESIL = new Color(46, 204, 113);          // #2ECC71
    private static final Color KIRMIZI = new Color(224, 108, 117);       // #E06C75
    private static final Color MAVI = new Color(66, 133, 244);           // #4285F4

    private static final String FONT_ANA = "Segoe UI";
    private static final String KULLANICI_DOSYASI = "kullanicilar.txt";
    private static final String OTURUM_DOSYASI = "oturum.txt";

    // kullanıcı veri yapısı (HashMap ile hızlı erişim)
    private final Map<String, Hesap> hesaplar = new LinkedHashMap<>();

    private final JPanel merkezKart;
    private boolean adminModu = false;

    // dahili hesap modeli
    public static class Hesap {
        public final String ad;
        public final String soyad;
        public final String kimlik;
        public final String sifre;
        public final boolean admin;

        public Hesap(String ad, String soyad, String kimlik, String sifre, boolean admin) {
            this.ad = ad;
            this.soyad = soyad;
            this.kimlik = kimlik;
            this.sifre = sifre;
            this.admin = admin;
        }
    }

    public GirisArayuzu() {
        AnaArayuz.turkceArayuzMetinleriniAyarla();
        hesaplariYukle();

        setTitle("Dizi ve Film Koleksiyonu - Giriş");
        setSize(980, 800);
        setMinimumSize(new Dimension(560, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel arkaPlan = new JPanel(new GridBagLayout());
        arkaPlan.setBackground(BG_TUVAL);

        merkezKart = new JPanel();
        merkezKart.setLayout(new BoxLayout(merkezKart, BoxLayout.Y_AXIS));
        merkezKart.setBackground(BG_KART);
        merkezKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK, 1),
                new EmptyBorder(26, 36, 26, 36)
        ));

        arkaPlan.add(merkezKart);

        JScrollPane scroll = new JScrollPane(arkaPlan);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        setContentPane(scroll);

        girisEkraniniCiz();
    }

    // ana arayüzden çağrılan güvenli hesap silme ve oturum kapatma akışı
    public boolean hesabiSilVeOturumuKapat(String kimlik) {
        if (kimlik == null || kimlik.trim().isEmpty()) {
            return false;
        }
        Hesap silinecek = hesaplar.get(kimlik.trim());
        if (silinecek == null) {
            return false;
        }
        hesaplar.remove(silinecek.kimlik);
        hesaplariKaydet();
        oturumuTemizle();
        adminModu = false;
        girisEkraniniCiz();
        return true;
    }

    // =========================================================================
    // 1. giriş ekranı
    // =========================================================================
    private void girisEkraniniCiz() {
        merkezKart.removeAll();

        JLabel ustBaslik = new JLabel("Dizi ve Film Koleksiyonu");
        ustBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 24));
        ustBaslik.setForeground(KEHRIBAR);
        ustBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altBaslik = new JLabel(adminModu
                ? "Yönetici (Admin) hesabı ile giriş yapın"
                : "Kendi koleksiyonunuza erişmek için giriş yapın");
        altBaslik.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        altBaslik.setForeground(YAZI_IKINCIL);
        altBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField kimlikAlani = kutuOlustur();
        GozluSifreKutusu sifreAlani = new GozluSifreKutusu();

        JCheckBox beniHatirlaKutusu = new JCheckBox("Beni hatırla (sonraki açılışta otomatik giriş yap)");
        beniHatirlaKutusu.setBackground(BG_KART);
        beniHatirlaKutusu.setForeground(YAZI_IKINCIL);
        beniHatirlaKutusu.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        beniHatirlaKutusu.setFocusPainted(false);
        beniHatirlaKutusu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        beniHatirlaKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        Buton girisBtn = new Buton(adminModu ? "Admin Girişi Yap" : "Giriş Yap", KEHRIBAR, BG_TUVAL);
        girisBtn.addActionListener(e -> {
            String girilenKimlik = kimlikAlani.getText().trim();
            String girilenSifre = sifreAlani.getSifre();

            if (girilenKimlik.isEmpty() || girilenSifre.isEmpty()) {
                uyariVer("Lütfen kullanıcı adı/e-posta ve şifre alanlarını doldurun.");
                return;
            }

            Hesap bulunan = hesaplar.get(girilenKimlik);
            if (bulunan == null || !bulunan.sifre.equals(girilenSifre)) {
                uyariVer("Kullanıcı adı veya şifre hatalı.");
                sifreAlani.temizle();
                return;
            }

            if (adminModu && !bulunan.admin) {
                uyariVer("Bu hesap yönetici (admin) yetkisine sahip değil.");
                return;
            }

            if (beniHatirlaKutusu.isSelected()) {
                oturumuKaydet(bulunan.kimlik, adminModu);
            } else {
                oturumuTemizle();
            }

            if (bulunan.admin && adminModu) {
                adminPaneliniCiz(bulunan);
            } else {
                anaArayuzuBaslat(bulunan);
            }
        });

        Buton yeniHesapBtn = new Buton(
                adminModu ? "Yeni Admin Hesabı Oluştur" : "Yeni Kullanıcı Hesabı Oluştur",
                BG_GIRIS,
                YAZI_ANA
        );
        yeniHesapBtn.addActionListener(e -> kayitEkraniniCiz(adminModu, null));

        Buton sifreUnuttumBtn = new Buton("Şifremi Unuttum", BG_GIRIS, YAZI_IKINCIL);
        sifreUnuttumBtn.addActionListener(e -> sifreSifirlamaEkraniniCiz());

        Buton modDegistirBtn = new Buton(
                adminModu ? "Standart Kullanıcı Girişine Dön" : "Admin Girişine Geç",
                BG_TUVAL,
                YAZI_IKINCIL
        );
        modDegistirBtn.addActionListener(e -> {
            adminModu = !adminModu;
            girisEkraniniCiz();
        });

        merkezKart.add(ustBaslik);
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(altBaslik);
        merkezKart.add(Box.createVerticalStrut(20));

        merkezKart.add(etiket("Kullanıcı Adı veya E-posta"));
        merkezKart.add(Box.createVerticalStrut(5));
        merkezKart.add(kimlikAlani);
        merkezKart.add(Box.createVerticalStrut(12));

        merkezKart.add(etiket("Şifre"));
        merkezKart.add(Box.createVerticalStrut(5));
        merkezKart.add(sifreAlani);
        merkezKart.add(Box.createVerticalStrut(10));

        merkezKart.add(beniHatirlaKutusu);
        merkezKart.add(Box.createVerticalStrut(16));

        merkezKart.add(girisBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(yeniHesapBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(sifreUnuttumBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(modDegistirBtn);

        getRootPane().setDefaultButton(girisBtn);
        kartYenile();
    }

    // =========================================================================
    // şifre sıfırlama ekranı (ad + soyad + kimlik doğrulaması ile)
    // =========================================================================
    private void sifreSifirlamaEkraniniCiz() {
        merkezKart.removeAll();

        JLabel ustBaslik = new JLabel("Şifre Sıfırlama");
        ustBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 22));
        ustBaslik.setForeground(KEHRIBAR);
        ustBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altBaslik = new JLabel("Hesap bilgilerinizi doğrulayarak yeni şifre belirleyin");
        altBaslik.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        altBaslik.setForeground(YAZI_IKINCIL);
        altBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField kimlikAlani = kutuOlustur();
        JTextField adAlani = kutuOlustur();
        JTextField soyadAlani = kutuOlustur();
        GozluSifreKutusu yeniSifreAlani = new GozluSifreKutusu();
        GozluSifreKutusu yeniSifreTekrarAlani = new GozluSifreKutusu();

        SifreKuralPaneli kuralPaneli = new SifreKuralPaneli();
        JLabel eslesmeLbl = new JLabel(" ");
        eslesmeLbl.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        eslesmeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable kontrol = () -> {
            String s1 = yeniSifreAlani.getSifre();
            String s2 = yeniSifreTekrarAlani.getSifre();
            kuralPaneli.guncelle(s1);
            if (s2.isEmpty()) {
                eslesmeLbl.setText(" ");
            } else if (s1.equals(s2)) {
                eslesmeLbl.setText("[+] Şifreler eşleşti");
                eslesmeLbl.setForeground(YESIL);
            } else {
                eslesmeLbl.setText("[!] Şifreler eşleşmiyor");
                eslesmeLbl.setForeground(KIRMIZI);
            }
        };
        yeniSifreAlani.onMetinDegisimi(kontrol);
        yeniSifreTekrarAlani.onMetinDegisimi(kontrol);

        Buton guncelleBtn = new Buton("Şifreyi Güncelle", KEHRIBAR, BG_TUVAL);
        guncelleBtn.addActionListener(e -> {
            String kimlik = kimlikAlani.getText().trim();
            String ad = adAlani.getText().trim();
            String soyad = soyadAlani.getText().trim();
            String s1 = yeniSifreAlani.getSifre();
            String s2 = yeniSifreTekrarAlani.getSifre();

            Hesap bulunan = hesaplar.get(kimlik);
            if (bulunan == null || !bulunan.ad.equalsIgnoreCase(ad) || !bulunan.soyad.equalsIgnoreCase(soyad)) {
                uyariVer("Girdiğiniz kullanıcı adı/e-posta, ad ve soyad bilgileriyle eşleşen bir hesap bulunamadı.");
                return;
            }
            if (s1.contains(" ") || s1.contains(";")) {
                uyariVer("Şifrede boşluk veya noktalı virgül (;) karakteri kullanılamaz.");
                return;
            }
            if (!SifreKuralPaneli.tumKurallarTamamMi(s1)) {
                uyariVer("Yeni şifreniz aşağıdaki 5 kuralın tamamını sağlamalıdır.");
                return;
            }
            if (!s1.equals(s2)) {
                uyariVer("Girdiğiniz yeni şifreler birbiriyle eşleşmiyor.");
                return;
            }

            hesaplar.put(kimlik, new Hesap(bulunan.ad, bulunan.soyad, bulunan.kimlik, s1, bulunan.admin));
            hesaplariKaydet();
            JOptionPane.showMessageDialog(this, "Şifreniz başarıyla güncellendi! Yeni şifrenizle giriş yapabilirsiniz.");
            girisEkraniniCiz();
        });

        Buton geriBtn = new Buton("Giriş Ekranına Dön", BG_GIRIS, YAZI_ANA);
        geriBtn.addActionListener(e -> girisEkraniniCiz());

        merkezKart.add(ustBaslik);
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(altBaslik);
        merkezKart.add(Box.createVerticalStrut(14));

        merkezKart.add(etiket("Kullanıcı Adı veya E-posta"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(kimlikAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Kayıtlı Adınız"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(adAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Kayıtlı Soyadınız"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(soyadAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Yeni Şifre"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(yeniSifreAlani);
        merkezKart.add(Box.createVerticalStrut(6));
        merkezKart.add(kuralPaneli);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Yeni Şifre Tekrar"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(yeniSifreTekrarAlani);
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(eslesmeLbl);
        merkezKart.add(Box.createVerticalStrut(14));

        merkezKart.add(guncelleBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(geriBtn);

        getRootPane().setDefaultButton(guncelleBtn);
        kartYenile();
    }

    // =========================================================================
    // 2. kayıt olma ekranı (ad-soyad rakam yasağı + canlı 5 şifre kuralı)
    // =========================================================================
    private void kayitEkraniniCiz(boolean adminOlarakKayit, Hesap donulecekAdmin) {
        merkezKart.removeAll();

        JLabel ustBaslik = new JLabel(adminOlarakKayit ? "Yeni Admin Hesabı" : "Yeni Hesap Oluştur");
        ustBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 22));
        ustBaslik.setForeground(adminOlarakKayit ? MAVI : KEHRIBAR);
        ustBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altBaslik = new JLabel("Oluşturulan her hesap kendi özel koleksiyon dosyasına sahip olur");
        altBaslik.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        altBaslik.setForeground(YAZI_IKINCIL);
        altBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField adAlani = kutuOlustur();
        JTextField soyadAlani = kutuOlustur();
        JTextField kimlikAlani = kutuOlustur();
        GozluSifreKutusu sifreAlani = new GozluSifreKutusu();
        GozluSifreKutusu sifreTekrarAlani = new GozluSifreKutusu();

        SifreKuralPaneli kuralPaneli = new SifreKuralPaneli();

        JLabel eslesmeLbl = new JLabel(" ");
        eslesmeLbl.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        eslesmeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable sifreKontrolAksiyonu = () -> {
            String s1 = sifreAlani.getSifre();
            String s2 = sifreTekrarAlani.getSifre();
            kuralPaneli.guncelle(s1);

            if (s2.isEmpty()) {
                eslesmeLbl.setText(" ");
            } else if (s1.equals(s2)) {
                eslesmeLbl.setText("[+] Şifreler eşleşti");
                eslesmeLbl.setForeground(YESIL);
            } else {
                eslesmeLbl.setText("[!] Şifreler eşleşmiyor");
                eslesmeLbl.setForeground(KIRMIZI);
            }
        };

        sifreAlani.onMetinDegisimi(sifreKontrolAksiyonu);
        sifreTekrarAlani.onMetinDegisimi(sifreKontrolAksiyonu);

        JCheckBox beniHatirlaKutusu = new JCheckBox("Beni hatırla (otomatik giriş açık kalsın)");
        beniHatirlaKutusu.setBackground(BG_KART);
        beniHatirlaKutusu.setForeground(YAZI_IKINCIL);
        beniHatirlaKutusu.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        beniHatirlaKutusu.setFocusPainted(false);
        beniHatirlaKutusu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        beniHatirlaKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);
        beniHatirlaKutusu.setVisible(donulecekAdmin == null);

        Buton olusturBtn = new Buton(
                adminOlarakKayit ? "Admin Hesabını Kaydet" : "Kaydı Tamamla",
                adminOlarakKayit ? MAVI : KEHRIBAR,
                BG_TUVAL
        );
        olusturBtn.addActionListener(e -> {
            String ad = adAlani.getText().trim();
            String soyad = soyadAlani.getText().trim();
            String kimlik = kimlikAlani.getText().trim();
            String s1 = sifreAlani.getSifre();
            String s2 = sifreTekrarAlani.getSifre();

            if (ad.isEmpty() || soyad.isEmpty() || kimlik.isEmpty() || s1.isEmpty()) {
                uyariVer("Lütfen tüm alanları doldurun.");
                return;
            }
            if (ad.matches(".*[0-9].*") || soyad.matches(".*[0-9].*")) {
                uyariVer("Ad ve soyad alanlarında rakam kullanılamaz.");
                return;
            }
            if (kimlik.contains(";") || ad.contains(";") || soyad.contains(";")) {
                uyariVer("Alanlarda noktalı virgül (;) karakteri kullanılamaz.");
                return;
            }
            if (s1.contains(" ") || s1.contains(";")) {
                uyariVer("Şifrede boşluk veya noktalı virgül (;) karakteri kullanılamaz.");
                return;
            }
            if (!SifreKuralPaneli.tumKurallarTamamMi(s1)) {
                uyariVer("Şifreniz aşağıdaki kuralların tamamını sağlamalıdır:\n"
                        + "- En az 6 karakter uzunluğunda olmalı\n"
                        + "- En az 1 büyük harf (A-Z) içermeli\n"
                        + "- En az 1 küçük harf (a-z) içermeli\n"
                        + "- En az 1 rakam (0-9) içermeli\n"
                        + "- En az 1 özel sembol (#, !, @...) içermeli");
                return;
            }
            if (!s1.equals(s2)) {
                uyariVer("Girdiğiniz şifreler birbiriyle eşleşmiyor.");
                return;
            }
            if (hesaplar.containsKey(kimlik)) {
                uyariVer("Bu kullanıcı adı veya e-posta zaten kayıtlı.");
                return;
            }

            Hesap yeni = new Hesap(ad, soyad, kimlik, s1, adminOlarakKayit);
            hesaplar.put(kimlik, yeni);
            hesaplariKaydet();

            if (donulecekAdmin != null) {
                JOptionPane.showMessageDialog(this, "Yeni hesap eklendi ve yönetici listesine işlendi.");
                adminPaneliniCiz(donulecekAdmin);
                return;
            }

            if (beniHatirlaKutusu.isSelected()) {
                oturumuKaydet(yeni.kimlik, adminOlarakKayit);
            }

            if (adminOlarakKayit) {
                adminPaneliniCiz(yeni);
            } else {
                anaArayuzuBaslat(yeni);
            }
        });

        Buton geriBtn = new Buton(
                donulecekAdmin != null ? "Yönetici Paneline Dön" : "Giriş Ekranına Dön",
                BG_GIRIS,
                YAZI_ANA
        );
        geriBtn.addActionListener(e -> {
            if (donulecekAdmin != null) {
                adminPaneliniCiz(donulecekAdmin);
            } else {
                girisEkraniniCiz();
            }
        });

        merkezKart.add(ustBaslik);
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(altBaslik);
        merkezKart.add(Box.createVerticalStrut(14));

        merkezKart.add(etiket("Ad"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(adAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Soyad"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(soyadAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Kullanıcı Adı veya E-posta"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(kimlikAlani);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Şifre"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(sifreAlani);
        merkezKart.add(Box.createVerticalStrut(6));
        merkezKart.add(kuralPaneli);
        merkezKart.add(Box.createVerticalStrut(8));

        merkezKart.add(etiket("Şifre Tekrar"));
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(sifreTekrarAlani);
        merkezKart.add(Box.createVerticalStrut(4));
        merkezKart.add(eslesmeLbl);
        merkezKart.add(Box.createVerticalStrut(6));

        if (donulecekAdmin == null) {
            merkezKart.add(beniHatirlaKutusu);
            merkezKart.add(Box.createVerticalStrut(12));
        } else {
            merkezKart.add(Box.createVerticalStrut(4));
        }

        merkezKart.add(olusturBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(geriBtn);

        getRootPane().setDefaultButton(olusturBtn);
        kartYenile();
    }

    // =========================================================================
    // canlı şifre kural kontrol paneli (5 bağımsız kural)
    // =========================================================================
    private static class SifreKuralPaneli extends JPanel {
        private final JLabel uzunlukLbl;
        private final JLabel buyukHarfLbl;
        private final JLabel kucukHarfLbl;
        private final JLabel rakamLbl;
        private final JLabel sembolLbl;

        public SifreKuralPaneli() {
            setLayout(new GridLayout(3, 2, 10, 3));
            setBackground(BG_KART);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(700, 62));

            uzunlukLbl = kuralEtiketi("En az 6 karakter", false);
            buyukHarfLbl = kuralEtiketi("1 büyük harf (A-Z)", false);
            kucukHarfLbl = kuralEtiketi("1 küçük harf (a-z)", false);
            rakamLbl = kuralEtiketi("1 rakam (0-9)", false);
            sembolLbl = kuralEtiketi("1 özel sembol (#, !, @)", false);

            add(uzunlukLbl);
            add(buyukHarfLbl);
            add(kucukHarfLbl);
            add(rakamLbl);
            add(sembolLbl);
        }

        private JLabel kuralEtiketi(String metin, boolean saglandi) {
            JLabel lbl = new JLabel((saglandi ? "[+] " : "[•] ") + metin);
            lbl.setFont(new Font(FONT_ANA, saglandi ? Font.BOLD : Font.PLAIN, 11));
            lbl.setForeground(saglandi ? YESIL : YAZI_IKINCIL);
            return lbl;
        }

        private void satirGuncelle(JLabel lbl, String metin, boolean saglandi) {
            lbl.setText((saglandi ? "[+] " : "[•] ") + metin);
            lbl.setFont(new Font(FONT_ANA, saglandi ? Font.BOLD : Font.PLAIN, 11));
            lbl.setForeground(saglandi ? YESIL : YAZI_IKINCIL);
        }

        public void guncelle(String sifre) {
            boolean uzunluk = sifre.length() >= 6;
            boolean buyuk = sifre.matches(".*[A-ZÇĞİÖŞÜ].*");
            boolean kucuk = sifre.matches(".*[a-zçğıöşü].*");
            boolean rakam = sifre.matches(".*[0-9].*");
            boolean sembol = sifre.matches(".*[^a-zA-Z0-9çğıöşüÇĞİÖŞÜ\\s].*");

            satirGuncelle(uzunlukLbl, "En az 6 karakter", uzunluk);
            satirGuncelle(buyukHarfLbl, "1 büyük harf (A-Z)", buyuk);
            satirGuncelle(kucukHarfLbl, "1 küçük harf (a-z)", kucuk);
            satirGuncelle(rakamLbl, "1 rakam (0-9)", rakam);
            satirGuncelle(sembolLbl, "1 özel sembol (#, !, @)", sembol);
        }

        public static boolean tumKurallarTamamMi(String sifre) {
            if (sifre == null || sifre.length() < 6) return false;
            boolean buyuk = sifre.matches(".*[A-ZÇĞİÖŞÜ].*");
            boolean kucuk = sifre.matches(".*[a-zçğıöşü].*");
            boolean rakam = sifre.matches(".*[0-9].*");
            boolean sembol = sifre.matches(".*[^a-zA-Z0-9çğıöşüÇĞİÖŞÜ\\s].*");
            return buyuk && kucuk && rakam && sembol;
        }
    }

    // =========================================================================
    // 3. admin yönetim paneli (silme onayı + kullanıcı içerik istatistikleri)
    // =========================================================================
    public void adminPaneliniCiz(Hesap aktifAdmin) {
        merkezKart.removeAll();

        JLabel ustBaslik = new JLabel("Yönetici Paneli (" + aktifAdmin.ad + " " + aktifAdmin.soyad + ")");
        ustBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 20));
        ustBaslik.setForeground(KEHRIBAR);
        ustBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Ad", "Soyad", "Kimlik", "Yetki", "Toplam Yapım", "Tamamlanan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Hesap h : hesaplar.values()) {
            int[] istatistik = kullaniciIstatistikGetir(h.kimlik);
            model.addRow(new Object[]{
                    h.ad,
                    h.soyad,
                    h.kimlik,
                    h.admin ? "Admin" : "Kullanıcı",
                    istatistik[0],
                    istatistik[1]
            });
        }

        JTable tablo = new JTable(model);
        tablo.setBackground(BG_GIRIS);
        tablo.setForeground(YAZI_ANA);
        tablo.setRowHeight(28);
        tablo.setSelectionBackground(KEHRIBAR);
        tablo.setSelectionForeground(BG_TUVAL);
        tablo.setFont(new Font(FONT_ANA, Font.PLAIN, 13));
        tablo.getTableHeader().setBackground(BG_TUVAL);
        tablo.getTableHeader().setForeground(YAZI_IKINCIL);
        tablo.getTableHeader().setFont(new Font(FONT_ANA, Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(tablo);
        scroll.setPreferredSize(new Dimension(640, 210));
        scroll.setMaximumSize(new Dimension(700, 210));
        scroll.setBorder(new LineBorder(KENARLIK));
        scroll.getViewport().setBackground(BG_GIRIS);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        Buton koleksiyonAcBtn = new Buton("Kendi Koleksiyonumu Aç", KEHRIBAR, BG_TUVAL);
        koleksiyonAcBtn.addActionListener(e -> anaArayuzuBaslat(aktifAdmin));

        Buton yeniAdminBtn = new Buton("Yeni Admin Hesabı Ekle", MAVI, Color.WHITE);
        yeniAdminBtn.addActionListener(e -> kayitEkraniniCiz(true, aktifAdmin));

        Buton yeniKullaniciBtn = new Buton("Yeni Kullanıcı Hesabı Ekle", BG_GIRIS, YAZI_ANA);
        yeniKullaniciBtn.addActionListener(e -> kayitEkraniniCiz(false, aktifAdmin));

        Buton silBtn = new Buton("Seçili Hesabı Sil", KIRMIZI, Color.WHITE);
        silBtn.addActionListener(e -> {
            int satir = tablo.getSelectedRow();
            if (satir == -1) {
                uyariVer("Silmek için tablodan bir hesap seçin.");
                return;
            }
            String secilenAd = model.getValueAt(satir, 0) + " " + model.getValueAt(satir, 1);
            String secilenKimlik = model.getValueAt(satir, 2).toString();
            boolean kendiHesabiMi = secilenKimlik.equals(aktifAdmin.kimlik);

            String mesaj = kendiHesabiMi
                    ? "Kendi yönetici hesabınızı (\"" + secilenAd + "\") silmek istediğinize emin misiniz?\nSilindiğinde oturumunuz kapanacak ve giriş ekranına döneceksiniz."
                    : "\"" + secilenAd + "\" (" + secilenKimlik + ") hesabını silmek istediğinize emin misiniz?\nBu işlem geri alınamaz.";

            int onay = JOptionPane.showConfirmDialog(
                    this,
                    mesaj,
                    "Hesap Silme Onayı",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (onay != JOptionPane.YES_OPTION) return;

            hesaplar.remove(secilenKimlik);
            hesaplariKaydet();
            model.removeRow(satir);

            if (kendiHesabiMi) {
                oturumuTemizle();
                adminModu = false;
                girisEkraniniCiz();
            }
        });

        Buton cikisBtn = new Buton("Oturumu Kapat", BG_GIRIS, YAZI_IKINCIL);
        cikisBtn.addActionListener(e -> {
            oturumuTemizle();
            adminModu = false;
            girisEkraniniCiz();
        });

        merkezKart.add(ustBaslik);
        merkezKart.add(Box.createVerticalStrut(14));
        merkezKart.add(scroll);
        merkezKart.add(Box.createVerticalStrut(16));
        merkezKart.add(koleksiyonAcBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(yeniAdminBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(yeniKullaniciBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(silBtn);
        merkezKart.add(Box.createVerticalStrut(8));
        merkezKart.add(cikisBtn);

        kartYenile();
    }

    private int[] kullaniciIstatistikGetir(String kimlik) {
        String dosyaAdi = DosyaYoneticisi.dosyaAdiOlustur(kimlik);
        File dosya = new File(dosyaAdi);
        if (!dosya.exists()) return new int[]{0, 0};

        int toplam = 0;
        int tamamlanan = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                String[] p = satir.split(";", -1);
                if (p.length >= 10) {
                    toplam++;
                    String durum = "FILM".equals(p[0]) ? p[8] : p[9];
                    if ("TAMAMLANDI".equals(durum)) {
                        tamamlanan++;
                    }
                }
            }
        } catch (IOException ignored) {}
        return new int[]{toplam, tamamlanan};
    }

    private void anaArayuzuBaslat(Hesap hesap) {
        AnaArayuz anaEkran = new AnaArayuz(hesap);
        anaEkran.setVisible(true);
        dispose();
    }

    // =========================================================================
    // beni hatırla (oturum yönetimi) ve dosya okuma / yazma
    // =========================================================================
    public static void oturumuKaydet(String kimlik, boolean adminPanelindeMi) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(OTURUM_DOSYASI), StandardCharsets.UTF_8))) {
            pw.println(kimlik + ";" + adminPanelindeMi);
        } catch (IOException ignored) {}
    }

    public static void oturumuTemizle() {
        File f = new File(OTURUM_DOSYASI);
        if (f.exists()) {
            f.delete();
        }
    }

    private void hesaplariKaydet() {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(KULLANICI_DOSYASI), StandardCharsets.UTF_8))) {
            for (Hesap h : hesaplar.values()) {
                pw.println(h.ad + ";" + h.soyad + ";" + h.kimlik + ";" + h.sifre + ";" + h.admin);
            }
        } catch (IOException e) {
            uyariVer("Hesaplar kaydedilemedi: " + e.getMessage());
        }
    }

    private void hesaplariYukle() {
        File dosya = new File(KULLANICI_DOSYASI);
        if (!dosya.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                String[] p = satir.split(";", -1);
                if (p.length >= 5) {
                    hesaplar.put(p[2], new Hesap(p[0], p[1], p[2], p[3], Boolean.parseBoolean(p[4])));
                }
            }
        } catch (IOException ignored) {}
    }

    // =========================================================================
    // göz ikonlu özel şifre kutusu bileşeni
    // =========================================================================
    private static class GozluSifreKutusu extends JPanel {
        private final JPasswordField sifreAlani;
        private final char varsayilanMaske;
        private boolean gorunurMu = false;

        public GozluSifreKutusu() {
            setLayout(new BorderLayout(4, 0));
            setPreferredSize(new Dimension(340, 38));
            setMaximumSize(new Dimension(700, 38));
            setBackground(BG_GIRIS);
            setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(0, 10, 0, 6)));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            sifreAlani = new JPasswordField();
            sifreAlani.setBackground(BG_GIRIS);
            sifreAlani.setForeground(YAZI_ANA);
            sifreAlani.setCaretColor(KEHRIBAR);
            sifreAlani.setFont(new Font(FONT_ANA, Font.PLAIN, 14));
            sifreAlani.setBorder(new EmptyBorder(6, 0, 6, 4));
            this.varsayilanMaske = sifreAlani.getEchoChar();

            GozButonu gozBtn = new GozButonu();
            add(sifreAlani, BorderLayout.CENTER);
            add(gozBtn, BorderLayout.EAST);
        }

        public void onMetinDegisimi(Runnable aksiyon) {
            sifreAlani.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { aksiyon.run(); }
                @Override public void removeUpdate(DocumentEvent e) { aksiyon.run(); }
                @Override public void changedUpdate(DocumentEvent e) { aksiyon.run(); }
            });
        }

        public String getSifre() {
            return new String(sifreAlani.getPassword());
        }

        public void temizle() {
            sifreAlani.setText("");
        }

        private class GozButonu extends JComponent {
            private boolean hover = false;

            public GozButonu() {
                setPreferredSize(new Dimension(30, 34));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setToolTipText("Şifreyi göster / gizle");

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        gorunurMu = !gorunurMu;
                        sifreAlani.setEchoChar(gorunurMu ? (char) 0 : varsayilanMaske);
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color cizgiRengi = gorunurMu ? KEHRIBAR : (hover ? YAZI_ANA : YAZI_IKINCIL);
                g2.setColor(cizgiRengi);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                double cx = getWidth() / 2.0;
                double cy = getHeight() / 2.0;
                double rx = 9.0;
                double ry = 5.2;

                Path2D gozCevresi = new Path2D.Double();
                gozCevresi.moveTo(cx - rx, cy);
                gozCevresi.quadTo(cx, cy - ry * 1.9, cx + rx, cy);
                gozCevresi.quadTo(cx, cy + ry * 1.9, cx - rx, cy);
                g2.draw(gozCevresi);

                g2.fill(new Ellipse2D.Double(cx - 2.6, cy - 2.6, 5.2, 5.2));

                if (!gorunurMu) {
                    g2.setColor(BG_GIRIS);
                    g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(cx - 8, cy + 7, cx + 8, cy - 7));

                    g2.setColor(cizgiRengi);
                    g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(cx - 8, cy + 7, cx + 8, cy - 7));
                }

                g2.dispose();
            }
        }
    }

    // =========================================================================
    // görsel yardımcı bileşenler
    // =========================================================================
    private JLabel etiket(String metin) {
        JLabel l = new JLabel(metin);
        l.setForeground(YAZI_IKINCIL);
        l.setFont(new Font(FONT_ANA, Font.BOLD, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField kutuOlustur() {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(340, 38));
        tf.setMaximumSize(new Dimension(700, 38));
        tf.setBackground(BG_GIRIS);
        tf.setForeground(YAZI_ANA);
        tf.setCaretColor(KEHRIBAR);
        tf.setFont(new Font(FONT_ANA, Font.PLAIN, 14));
        tf.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(6, 10, 6, 10)));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private void uyariVer(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Bilgi", JOptionPane.WARNING_MESSAGE);
    }

    private void kartYenile() {
        merkezKart.revalidate();
        merkezKart.repaint();
    }

    private static class Buton extends JButton {
        private final Color normalRenk;
        private final Color hoverRenk;

        public Buton(String metin, Color arkaPlan, Color yaziRengi) {
            super(metin);
            this.normalRenk = arkaPlan;
            this.hoverRenk = arkaPlan.brighter();

            setForeground(yaziRengi);
            setFont(new Font(FONT_ANA, Font.BOLD, 13));
            setPreferredSize(new Dimension(340, 38));
            setMaximumSize(new Dimension(700, 38));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { setBackground(hoverRenk); repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { setBackground(normalRenk); repaint(); }
            });
            setBackground(normalRenk);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            AnaArayuz.turkceArayuzMetinleriniAyarla();

            GirisArayuzu pencere = new GirisArayuzu();

            File oturumDosyasi = new File(OTURUM_DOSYASI);
            if (oturumDosyasi.exists()) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        new FileInputStream(oturumDosyasi), StandardCharsets.UTF_8))) {
                    String satir = br.readLine();
                    if (satir != null && !satir.trim().isEmpty()) {
                        String[] parcalar = satir.split(";", -1);
                        Hesap kayitliHesap = pencere.hesaplar.get(parcalar[0]);
                        boolean adminEkrani = parcalar.length > 1 && Boolean.parseBoolean(parcalar[1]);

                        if (kayitliHesap != null) {
                            if (kayitliHesap.admin && adminEkrani) {
                                pencere.adminPaneliniCiz(kayitliHesap);
                                pencere.setVisible(true);
                            } else {
                                pencere.anaArayuzuBaslat(kayitliHesap);
                            }
                            return;
                        }
                    }
                } catch (IOException ignored) {}
            }

            pencere.setVisible(true);
        });
    }
}