import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.DoubleConsumer;

public class AnaArayuz extends JFrame {
    // düzenli ve gözü yormayan koyu tema paleti
    private static final Color BG_TUVAL = new Color(17, 18, 21);         // #111215
    private static final Color BG_SIDEBAR = new Color(23, 25, 30);       // #17191E
    private static final Color BG_KART = new Color(29, 32, 38);          // #1D2026
    private static final Color BG_KART_HOVER = new Color(38, 42, 50);    // #262A32
    private static final Color BG_GIRIS = new Color(40, 44, 52);         // #282C34
    private static final Color KENARLIK = new Color(48, 53, 63);         // #30353F

    private static final Color YAZI_ANA = new Color(245, 245, 247);      // #F5F5F7
    private static final Color YAZI_IKINCIL = new Color(152, 160, 174);  // #98A0AE

    private static final Color KEHRIBAR = new Color(245, 176, 65);       // #F5B041
    private static final Color YILDIZ_BOS = new Color(65, 72, 85);       // #414855
    private static final Color YESIL = new Color(46, 204, 113);          // #2ECC71
    private static final Color MAVI = new Color(66, 133, 244);           // #4285F4
    private static final Color TURUNCU = new Color(217, 119, 6);         // #D97706
    private static final Color KIRMIZI = new Color(224, 108, 117);       // #E06C75
    private static final Color FAVORI_KIRMIZI = new Color(224, 108, 117);

    private static final String FONT_ANA = "Segoe UI";
    private static final String ARAMA_IPUCU = "Ad, tür veya yönetmen ara...";

    // kullanıcı bilgisi ve dosya yolu
    private final GirisArayuzu.Hesap aktifHesap;
    private final String aktifKullaniciAdi;
    private final String kullaniciDosyaAdi;

    // veri yapıları
    private final DoublyLinkedList arsiv = new DoublyLinkedList();
    private final IzlemePlaniKuyrugu izlemeKuyrugu = new IzlemePlaniKuyrugu();
    private final Map<Integer, YiginTest> yiginHaritasi = new HashMap<>();
    private final Map<Integer, List<String>> islemGecmisi = new HashMap<>();
    private final Random rastgeleSecici = new Random();

    private int siradakiId = 1;
    private Icerik seciliIcerik = null;
    private String aktifSekme = "TUMU";
    private Icerik[] sonListelenenDizi = new Icerik[0];

    // ana yerleşim bileşenleri
    private JPanel vitrinGridPanel;
    private JScrollPane vitrinScroll;
    private JLabel bolumBaslikEtiketi;
    private JLabel bolumAltEtiketi;
    private JLabel durumCubugu;
    private JLabel solIstatistikEtiketi;
    private final List<NavButon> navButonlari = new ArrayList<>();

    // arama ve sıralama
    private JTextField aramaAlani;
    private JComboBox<String> filtreKriterKutusu;
    private JComboBox<String> siralamaKutusu;

    // sağ detay çekmecesi bileşenleri
    private JLabel detayAfisEtiketi;
    private ModernButon afisSecBtn;
    private ModernButon afisKaldirBtn;
    private JLabel detayBaslikEtiketi;
    private JLabel detayMetaEtiketi;
    private JLabel detayDurumEtiketi;
    private JProgressBar detayIlerlemeBari;
    private YildizPaneli yildizPaneli;
    private ModernButon detayFavBtn;
    private ModernButon detayKuyrukBtn;
    private ModernButon detayIlerletBtn;
    private ModernButon geriAlBtn;

    // bölüm seyir grafiği
    private BolumGrafikPaneli bolumGrafikPaneli;

    // sezon + bölüm seçicileri ve not bileşenleri
    private JComboBox<String> sezonNotSecici;
    private JComboBox<String> bolumNotSecici;
    private JComboBox<String> bolumPuanSecici;
    private CardLayout notKartLayout;
    private JPanel notIcerikKartlari;
    private JTextArea yorumAlani;
    private JLabel okunanNotEtiketi;
    private ModernButon notAksiyonBtn;
    private boolean notDuzenlemeModu = true;
    private boolean secicilerGuncelleniyor = false;

    static {
        turkceArayuzMetinleriniAyarla();
    }

    public static void turkceArayuzMetinleriniAyarla() {
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "İptal");
        UIManager.put("OptionPane.titleText", "Bilgi");

        UIManager.put("FileChooser.openButtonText", "Aç");
        UIManager.put("FileChooser.cancelButtonText", "İptal");
        UIManager.put("FileChooser.saveButtonText", "Kaydet");
        UIManager.put("FileChooser.lookInLabelText", "Konum:");
        UIManager.put("FileChooser.fileNameLabelText", "Dosya Adı:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Dosya Türü:");
        UIManager.put("FileChooser.upFolderToolTipText", "Üst Klasör");
        UIManager.put("FileChooser.homeFolderToolTipText", "Ana Klasör");
        UIManager.put("FileChooser.newFolderToolTipText", "Yeni Klasör");
        UIManager.put("FileChooser.listViewButtonToolTipText", "Liste");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "Ayrıntılar");
    }

    public AnaArayuz() {
        this(null);
    }

    public AnaArayuz(GirisArayuzu.Hesap aktifKullanici) {
        turkceArayuzMetinleriniAyarla();
        this.aktifHesap = aktifKullanici;

        if (aktifKullanici != null) {
            this.aktifKullaniciAdi = aktifKullanici.ad + " " + aktifKullanici.soyad;
            this.kullaniciDosyaAdi = DosyaYoneticisi.dosyaAdiOlustur(aktifKullanici.kimlik);
            setTitle("Dizi ve Film Koleksiyonu - " + this.aktifKullaniciAdi);
        } else {
            this.aktifKullaniciAdi = "Misafir";
            this.kullaniciDosyaAdi = "arsiv_verileri.txt";
            setTitle("Dizi ve Film Koleksiyonu");
        }

        setSize(1390, 825);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_TUVAL);
        setLayout(new BorderLayout(0, 0));

        this.siradakiId = DosyaYoneticisi.yukle(kullaniciDosyaAdi, arsiv, izlemeKuyrugu, yiginHaritasi);

        add(solMenuOlustur(), BorderLayout.WEST);
        add(ortaVitrinAlaniOlustur(), BorderLayout.CENTER);
        add(sagDetayCekmecesiOlustur(), BorderLayout.EAST);

        vitriniYenile();
        if (arsiv.getBoyut() > 0) {
            icerikSec(arsiv.diziyeCevir()[0]);
        } else {
            icerikSec(null);
        }
    }

    private void arsiveEkleVeYiginKur(Icerik icerik) {
        arsiv.ekle(icerik);
        yiginHaritasi.put(icerik.getId(), new YiginTest(icerik));
    }

    private void yiginaIslemKaydet(Icerik icerik, String aciklama) {
        if (icerik == null) return;
        yiginHaritasi.computeIfAbsent(icerik.getId(), k -> new YiginTest(icerik)).durumuKaydet();
        islemGecmisi.computeIfAbsent(icerik.getId(), k -> new ArrayList<>()).add(aciklama);
    }

    private void geriAlIpucuGuncelle() {
        if (geriAlBtn == null) return;
        if (seciliIcerik == null) {
            geriAlBtn.setToolTipText(null);
            return;
        }
        List<String> gecmis = islemGecmisi.get(seciliIcerik.getId());
        if (gecmis != null && !gecmis.isEmpty()) {
            String sonIslem = gecmis.get(gecmis.size() - 1);
            geriAlBtn.setToolTipText("Geri alınacak son işlem (" + gecmis.size() + " adım): " + sonIslem);
        } else {
            geriAlBtn.setToolTipText("Bu yapım için geri alınacak kayıtlı adım yok");
        }
    }

    private void degisiklikleriKaydet() {
        DosyaYoneticisi.kaydet(kullaniciDosyaAdi, arsiv, izlemeKuyrugu);
        istatistikleriGuncelle();
    }

    // 1. sol dikey navigasyon şeridi
    private JPanel solMenuOlustur() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, KENARLIK),
                new EmptyBorder(18, 14, 14, 14)
        ));

        ModernButon yeniEkleBtn = new ModernButon("+ Yeni Yapım Ekle", KEHRIBAR, new Color(17, 18, 21));
        yeniEkleBtn.setFont(new Font(FONT_ANA, Font.BOLD, 13));
        yeniEkleBtn.setPreferredSize(new Dimension(0, 40));
        yeniEkleBtn.addActionListener(e -> yeniIcerikPenceresiAc());

        JPanel menuListesi = new JPanel();
        menuListesi.setLayout(new BoxLayout(menuListesi, BoxLayout.Y_AXIS));
        menuListesi.setBackground(BG_SIDEBAR);
        menuListesi.setBorder(new EmptyBorder(10, 0, 0, 0));

        menuListesi.add(kategoriBasligi("Koleksiyon"));
        menuListesi.add(navButonuEkle("Tüm Koleksiyon", "TUMU", true));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Favorilerim", "FAVORI", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("İzleme Sırası (Queue)", "KUYRUK", false));

        menuListesi.add(Box.createVerticalStrut(12));
        menuListesi.add(kategoriBasligi("İzleme Durumu"));
        menuListesi.add(navButonuEkle("İzlenecekler", "IZLENECEK", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("İzleniyor", "IZLENIYOR", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Tamamlananlar", "TAMAMLANDI", false));

        menuListesi.add(Box.createVerticalStrut(12));
        menuListesi.add(kategoriBasligi("Türler"));
        menuListesi.add(navButonuEkle("Filmler", "FILM", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Diziler", "DIZI", false));

        JPanel altBlok = new JPanel();
        altBlok.setLayout(new BoxLayout(altBlok, BoxLayout.Y_AXIS));
        altBlok.setBackground(BG_SIDEBAR);

        JPanel ozetKart = new JPanel(new BorderLayout());
        ozetKart.setBackground(BG_KART);
        ozetKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        ozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK, 1),
                new EmptyBorder(9, 12, 9, 12)
        ));

        solIstatistikEtiketi = new JLabel();
        solIstatistikEtiketi.setForeground(YAZI_ANA);
        solIstatistikEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        ozetKart.add(solIstatistikEtiketi, BorderLayout.CENTER);

        altBlok.add(ozetKart);
        altBlok.add(Box.createVerticalStrut(8));

        if (aktifHesap != null && aktifHesap.admin) {
            ModernButon adminPanelBtn = new ModernButon("Yönetici Paneli", MAVI, Color.WHITE);
            adminPanelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            adminPanelBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            adminPanelBtn.addActionListener(e -> {
                try {
                    GirisArayuzu panelPenceresi = new GirisArayuzu();
                    panelPenceresi.adminPaneliniCiz(aktifHesap);
                    panelPenceresi.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Yönetici paneli açılamadı: " + ex.getMessage());
                }
            });
            altBlok.add(adminPanelBtn);
            altBlok.add(Box.createVerticalStrut(6));
        }

        ModernButon cikisBtn = new ModernButon("Oturumu Kapat", BG_GIRIS, YAZI_IKINCIL);
        cikisBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cikisBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        cikisBtn.addActionListener(e -> {
            try {
                GirisArayuzu.oturumuTemizle();
                new GirisArayuzu().setVisible(true);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Giriş ekranına dönülemedi: " + ex.getMessage());
            }
        });
        altBlok.add(cikisBtn);

        if (aktifHesap != null) {
            altBlok.add(Box.createVerticalStrut(6));
            ModernButon hesabimiSilBtn = new ModernButon("Hesabımı Sil", BG_GIRIS, KIRMIZI);
            hesabimiSilBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            hesabimiSilBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            hesabimiSilBtn.addActionListener(e -> aktifHesabiSil());
            altBlok.add(hesabimiSilBtn);
        }

        JPanel ustVeOrta = new JPanel(new BorderLayout());
        ustVeOrta.setBackground(BG_SIDEBAR);
        ustVeOrta.add(yeniEkleBtn, BorderLayout.NORTH);
        ustVeOrta.add(menuListesi, BorderLayout.CENTER);

        sidebar.add(ustVeOrta, BorderLayout.CENTER);
        sidebar.add(altBlok, BorderLayout.SOUTH);

        istatistikleriGuncelle();
        return sidebar;
    }

    private void aktifHesabiSil() {
        if (aktifHesap == null) return;

        int onay = JOptionPane.showConfirmDialog(
                this,
                "\"" + aktifHesap.ad + " " + aktifHesap.soyad + "\" (" + aktifHesap.kimlik + ") hesabınızı kalıcı olarak silmek istediğinize emin misiniz?\nBu işlem geri alınamaz.",
                "Hesap Silme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (onay != JOptionPane.YES_OPTION) return;

        try {
            GirisArayuzu girisPenceresi = new GirisArayuzu();
            boolean silindi = girisPenceresi.hesabiSilVeOturumuKapat(aktifHesap.kimlik);
            if (silindi) {
                JOptionPane.showMessageDialog(this, "Hesabınız silindi ve oturum kapatıldı.");
                girisPenceresi.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Hesap kaydı bulunamadı.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hesap silinirken hata oluştu: " + ex.getMessage());
        }
    }

    private JLabel kategoriBasligi(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setForeground(YAZI_IKINCIL);
        lbl.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        lbl.setBorder(new EmptyBorder(0, 10, 6, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private NavButon navButonuEkle(String metin, String sekmeKodu, boolean seciliBaslasin) {
        NavButon btn = new NavButon(metin, sekmeKodu, seciliBaslasin);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.addActionListener(e -> {
            aktifSekme = sekmeKodu;
            for (NavButon nb : navButonlari) {
                nb.setAktif(nb == btn);
            }
            vitriniYenile();
        });
        navButonlari.add(btn);
        return btn;
    }

    // 2. orta poster galerisi alanı
    private JPanel ortaVitrinAlaniOlustur() {
        JPanel orta = new JPanel(new BorderLayout(0, 14));
        orta.setBackground(BG_TUVAL);
        orta.setBorder(new EmptyBorder(18, 22, 14, 22));

        JPanel ustKapsayici = new JPanel();
        ustKapsayici.setLayout(new BoxLayout(ustKapsayici, BoxLayout.Y_AXIS));
        ustKapsayici.setBackground(BG_TUVAL);

        JPanel baslikSatiri = new JPanel(new BorderLayout(10, 0));
        baslikSatiri.setBackground(BG_TUVAL);
        baslikSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel solMetinler = new JPanel(new GridLayout(2, 1, 0, 2));
        solMetinler.setBackground(BG_TUVAL);

        bolumBaslikEtiketi = new JLabel("Tüm Koleksiyon");
        bolumBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 22));
        bolumBaslikEtiketi.setForeground(YAZI_ANA);

        bolumAltEtiketi = new JLabel("Çift yönlü bağlı listedeki tüm yapımlar");
        bolumAltEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        bolumAltEtiketi.setForeground(YAZI_IKINCIL);

        solMetinler.add(bolumBaslikEtiketi);
        solMetinler.add(bolumAltEtiketi);

        ModernButon neIzlesemBtn = new ModernButon("Ne İzlesem?", BG_GIRIS, KEHRIBAR);
        neIzlesemBtn.setToolTipText("Tamamlanmamış yapımlar arasından rastgele bir öneri seçer");
        neIzlesemBtn.addActionListener(e -> rastgeleOneriSec());

        JPanel sagOneriKutu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        sagOneriKutu.setBackground(BG_TUVAL);
        sagOneriKutu.add(neIzlesemBtn);

        baslikSatiri.add(solMetinler, BorderLayout.CENTER);
        baslikSatiri.add(sagOneriKutu, BorderLayout.EAST);

        JPanel kontrolSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kontrolSatiri.setBackground(BG_TUVAL);
        kontrolSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        filtreKriterKutusu = koyuComboBoxOlustur(new String[]{
                "Ara: Tümü",
                "Ada Göre",
                "Türe Göre",
                "Yönetmene Göre"
        });
        filtreKriterKutusu.addActionListener(e -> vitriniYenile());

        aramaAlani = aramaKutusuOlustur();

        siralamaKutusu = koyuComboBoxOlustur(new String[]{
                "Sıralama: Varsayılan",
                "Ada Göre (A-Z)",
                "Puana Göre (Yüksek-Düşük)",
                "Süre (Artan)",
                "Süre (Azalan)",
                "İlerleme (Azalan)"
        });
        siralamaKutusu.addActionListener(e -> vitriniYenile());

        ModernButon temizleBtn = new ModernButon("Temizle", BG_GIRIS, YAZI_IKINCIL);
        temizleBtn.addActionListener(e -> {
            aramaAlani.setText(ARAMA_IPUCU);
            aramaAlani.setForeground(YAZI_IKINCIL);
            filtreKriterKutusu.setSelectedIndex(0);
            siralamaKutusu.setSelectedIndex(0);
            vitriniYenile();
            bilgiVer("Filtre temizlendi, tüm yapımlar gösteriliyor.");
        });

        ModernButon binaryBtn = new ModernButon("Tam Ad (Binary)", BG_GIRIS, YAZI_ANA);
        binaryBtn.addActionListener(e -> ikiliAramaYap());

        kontrolSatiri.add(filtreKriterKutusu);
        kontrolSatiri.add(aramaAlani);
        kontrolSatiri.add(siralamaKutusu);
        kontrolSatiri.add(temizleBtn);
        kontrolSatiri.add(binaryBtn);

        ustKapsayici.add(baslikSatiri);
        ustKapsayici.add(Box.createVerticalStrut(10));
        ustKapsayici.add(kontrolSatiri);

        vitrinGridPanel = new JPanel(new GridLayout(0, 3, 16, 16));
        vitrinGridPanel.setBackground(BG_TUVAL);

        JPanel gridSarmalayici = new JPanel(new BorderLayout());
        gridSarmalayici.setBackground(BG_TUVAL);
        gridSarmalayici.add(vitrinGridPanel, BorderLayout.NORTH);

        vitrinScroll = new JScrollPane(gridSarmalayici);
        vitrinScroll.setBorder(null);
        vitrinScroll.getViewport().setBackground(BG_TUVAL);
        vitrinScroll.getVerticalScrollBar().setUnitIncrement(16);

        durumCubugu = new JLabel("Aktif Profil: " + aktifKullaniciAdi + "  |  Veriler " + kullaniciDosyaAdi + " dosyasına kaydedilir.");
        durumCubugu.setForeground(YAZI_IKINCIL);
        durumCubugu.setFont(new Font(FONT_ANA, Font.PLAIN, 12));

        orta.add(ustKapsayici, BorderLayout.NORTH);
        orta.add(vitrinScroll, BorderLayout.CENTER);
        orta.add(durumCubugu, BorderLayout.SOUTH);
        return orta;
    }

    private void rastgeleOneriSec() {
        if (sonListelenenDizi == null || sonListelenenDizi.length == 0) {
            JOptionPane.showMessageDialog(this, "Öneri yapılabilecek yapım bulunamadı. Önce koleksiyona yapım ekleyin veya filtreyi temizleyin.");
            return;
        }

        List<Icerik> izlenmemisHavuz = new ArrayList<>();
        for (Icerik i : sonListelenenDizi) {
            if (i.getDurum() != IzlemeDurumu.TAMAMLANDI) {
                izlenmemisHavuz.add(i);
            }
        }

        boolean sadeceTamamlanmamisMi = !izlenmemisHavuz.isEmpty();
        Icerik[] havuz = sadeceTamamlanmamisMi
                ? izlenmemisHavuz.toArray(new Icerik[0])
                : sonListelenenDizi;

        Icerik secilen;
        if (havuz.length == 1) {
            secilen = havuz[0];
        } else {
            do {
                secilen = havuz[rastgeleSecici.nextInt(havuz.length)];
            } while (seciliIcerik != null && secilen.getId() == seciliIcerik.getId());
        }

        icerikSec(secilen);
        if (sadeceTamamlanmamisMi) {
            bilgiVer("Öneri (İzlenmemiş): \"" + secilen.getAd() + "\" (" + secilen.getTur() + ") senin için seçildi.");
        } else {
            bilgiVer("Listedeki tüm yapımlar tamamlanmış; arşivden \"" + secilen.getAd() + "\" seçildi.");
        }
    }

    private JTextField aramaKutusuOlustur() {
        JTextField tf = new JTextField(ARAMA_IPUCU, 15);
        tf.setPreferredSize(new Dimension(185, 34));
        tf.setBackground(BG_GIRIS);
        tf.setForeground(YAZI_IKINCIL);
        tf.setCaretColor(KEHRIBAR);
        tf.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        tf.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(5, 10, 5, 10)));

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (ARAMA_IPUCU.equals(tf.getText())) {
                    tf.setText("");
                    tf.setForeground(YAZI_ANA);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().trim().isEmpty()) {
                    tf.setText(ARAMA_IPUCU);
                    tf.setForeground(YAZI_IKINCIL);
                }
            }
        });

        tf.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { vitriniYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { vitriniYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { vitriniYenile(); }
        });

        return tf;
    }

    private String aktifAramaMetniniGetir() {
        if (aramaAlani == null) return "";
        String metin = aramaAlani.getText().trim();
        if (metin.isEmpty() || ARAMA_IPUCU.equals(metin)) return "";
        return metin;
    }

    // 3. sağ detay çekmecesi
    private JPanel sagDetayCekmecesiOlustur() {
        JPanel cekmece = new JPanel(new BorderLayout(0, 12));
        cekmece.setPreferredSize(new Dimension(375, 0));
        cekmece.setBackground(BG_SIDEBAR);
        cekmece.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, KENARLIK),
                new EmptyBorder(18, 16, 16, 16)
        ));

        JPanel ustBilgi = new JPanel(new BorderLayout(12, 0));
        ustBilgi.setBackground(BG_SIDEBAR);

        JPanel afisKutu = new JPanel(new BorderLayout(0, 6));
        afisKutu.setBackground(BG_SIDEBAR);

        detayAfisEtiketi = new JLabel("", SwingConstants.CENTER);
        detayAfisEtiketi.setPreferredSize(new Dimension(105, 152));
        detayAfisEtiketi.setBorder(new LineBorder(KENARLIK, 1));
        detayAfisEtiketi.setOpaque(true);
        detayAfisEtiketi.setBackground(BG_TUVAL);

        JPanel afisButonSatiri = new JPanel(new GridLayout(1, 0, 4, 0));
        afisButonSatiri.setBackground(BG_SIDEBAR);

        afisSecBtn = new ModernButon("Afiş Ekle", BG_GIRIS, YAZI_ANA);
        afisSecBtn.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        afisSecBtn.setBorder(new EmptyBorder(6, 6, 6, 6));
        afisSecBtn.addActionListener(e -> afisSecVeYukle());

        afisKaldirBtn = new ModernButon("Kaldır", KIRMIZI, Color.WHITE);
        afisKaldirBtn.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        afisKaldirBtn.setBorder(new EmptyBorder(6, 6, 6, 6));
        afisKaldirBtn.setVisible(false);
        afisKaldirBtn.addActionListener(e -> afisKaldir());

        afisButonSatiri.add(afisSecBtn);
        afisButonSatiri.add(afisKaldirBtn);

        afisKutu.add(detayAfisEtiketi, BorderLayout.CENTER);
        afisKutu.add(afisButonSatiri, BorderLayout.SOUTH);

        JPanel metinBilgi = new JPanel();
        metinBilgi.setLayout(new BoxLayout(metinBilgi, BoxLayout.Y_AXIS));
        metinBilgi.setBackground(BG_SIDEBAR);

        detayBaslikEtiketi = new JLabel("Seçim Yok");
        detayBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 17));
        detayBaslikEtiketi.setForeground(YAZI_ANA);

        detayMetaEtiketi = new JLabel("<html>Koleksiyondan bir karta tıklayın</html>");
        detayMetaEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        detayMetaEtiketi.setForeground(YAZI_IKINCIL);

        detayDurumEtiketi = new JLabel("");
        detayDurumEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        detayDurumEtiketi.setForeground(KEHRIBAR);

        detayIlerlemeBari = new JProgressBar(0, 100);
        detayIlerlemeBari.setPreferredSize(new Dimension(150, 6));
        detayIlerlemeBari.setMaximumSize(new Dimension(175, 6));
        detayIlerlemeBari.setBackground(BG_GIRIS);
        detayIlerlemeBari.setForeground(KEHRIBAR);
        detayIlerlemeBari.setBorderPainted(false);

        JLabel puanEtiket = new JLabel("Genel Puan (Sol: Yarım, Sağ: Tam)");
        puanEtiket.setFont(new Font(FONT_ANA, Font.PLAIN, 10));
        puanEtiket.setForeground(YAZI_IKINCIL);

        yildizPaneli = new YildizPaneli(20, secilenYildiz -> {
            if (seciliIcerik == null) return;
            double eskiYildiz = seciliIcerik.getPuan() / 2.0;
            double yeniPuan = secilenYildiz * 2.0;
            yiginaIslemKaydet(seciliIcerik, "Puan (" + eskiYildiz + " -> " + secilenYildiz + " yıldız)");
            seciliIcerik.setPuan(yeniPuan);
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            String yildizStr = (secilenYildiz % 1 == 0) ? String.valueOf((int) secilenYildiz) : String.valueOf(secilenYildiz);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" için " + yildizStr + " yıldız (" + yeniPuan + "/10) verildi.");
        });
        yildizPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);

        metinBilgi.add(detayBaslikEtiketi);
        metinBilgi.add(Box.createVerticalStrut(4));
        metinBilgi.add(detayMetaEtiketi);
        metinBilgi.add(Box.createVerticalStrut(8));
        metinBilgi.add(detayDurumEtiketi);
        metinBilgi.add(Box.createVerticalStrut(5));
        metinBilgi.add(detayIlerlemeBari);
        metinBilgi.add(Box.createVerticalStrut(10));
        metinBilgi.add(puanEtiket);
        metinBilgi.add(Box.createVerticalStrut(3));
        metinBilgi.add(yildizPaneli);

        ustBilgi.add(afisKutu, BorderLayout.WEST);
        ustBilgi.add(metinBilgi, BorderLayout.CENTER);

        JPanel aksiyonGrid = new JPanel(new GridLayout(3, 2, 8, 8));
        aksiyonGrid.setBackground(BG_SIDEBAR);

        detayIlerletBtn = new ModernButon("İlerlet", YESIL, new Color(17, 18, 21));
        detayFavBtn = new ModernButon("Favoriye Ekle", FAVORI_KIRMIZI, Color.WHITE);
        detayKuyrukBtn = new ModernButon("Sıraya Al", MAVI, Color.WHITE);
        ModernButon duzenleBtn = new ModernButon("Düzenle", BG_GIRIS, YAZI_ANA);
        geriAlBtn = new ModernButon("Geri Al", TURUNCU, Color.WHITE);
        ModernButon puanSifirlaBtn = new ModernButon("Puanı Sıfırla", BG_GIRIS, YAZI_IKINCIL);

        detayIlerletBtn.addActionListener(e -> seciliIcerigiIlerlet());
        detayFavBtn.addActionListener(e -> seciliIcerigiFavorile());
        detayKuyrukBtn.addActionListener(e -> seciliKuyrukDurumuDegistir());
        duzenleBtn.addActionListener(e -> seciliIcerigiDuzenle());
        geriAlBtn.addActionListener(e -> seciliIcerigiGeriAl());
        puanSifirlaBtn.addActionListener(e -> {
            if (seciliIcerik == null) return;
            yiginaIslemKaydet(seciliIcerik, "Puan sıfırlandı");
            seciliIcerik.setPuan(0.0);
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" puanı sıfırlandı.");
        });

        aksiyonGrid.add(detayIlerletBtn);
        aksiyonGrid.add(detayFavBtn);
        aksiyonGrid.add(detayKuyrukBtn);
        aksiyonGrid.add(duzenleBtn);
        aksiyonGrid.add(geriAlBtn);
        aksiyonGrid.add(puanSifirlaBtn);

        // bölüm bazlı seyir grafiği (sparkline)
        bolumGrafikPaneli = new BolumGrafikPaneli();
        bolumGrafikPaneli.setVisible(false);

        JPanel gunlukKapsayici = new JPanel(new BorderLayout(0, 6));
        gunlukKapsayici.setBackground(BG_SIDEBAR);
        gunlukKapsayici.setBorder(new EmptyBorder(2, 0, 0, 0));

        JPanel notUstBar = new JPanel(new BorderLayout(4, 0));
        notUstBar.setBackground(BG_SIDEBAR);

        JLabel gunlukBaslik = new JLabel("İzleme Notu");
        gunlukBaslik.setForeground(YAZI_IKINCIL);
        gunlukBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 11));

        JPanel bolumSeciciler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        bolumSeciciler.setBackground(BG_SIDEBAR);

        sezonNotSecici = koyuComboBoxOlustur(new String[]{"Genel"});
        sezonNotSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        sezonNotSecici.setVisible(false);
        sezonNotSecici.addActionListener(e -> sezonSecimiDegisti());

        bolumNotSecici = koyuComboBoxOlustur(new String[]{"B1"});
        bolumNotSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        bolumNotSecici.setVisible(false);
        bolumNotSecici.addActionListener(e -> seciliBolumNotunuYukle());

        bolumPuanSecici = koyuComboBoxOlustur(new String[]{
                "Puan",
                "1 Yıldız",
                "2 Yıldız",
                "3 Yıldız",
                "4 Yıldız",
                "5 Yıldız"
        });
        bolumPuanSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        bolumPuanSecici.setVisible(false);
        bolumPuanSecici.addActionListener(e -> seciliBolumePuanVer());

        bolumSeciciler.add(sezonNotSecici);
        bolumSeciciler.add(bolumNotSecici);
        bolumSeciciler.add(bolumPuanSecici);

        notUstBar.add(gunlukBaslik, BorderLayout.WEST);
        notUstBar.add(bolumSeciciler, BorderLayout.EAST);

        yorumAlani = new JTextArea(3, 20);
        yorumAlani.setLineWrap(true);
        yorumAlani.setWrapStyleWord(true);
        yorumAlani.setBackground(BG_TUVAL);
        yorumAlani.setForeground(YAZI_ANA);
        yorumAlani.setCaretColor(KEHRIBAR);
        yorumAlani.setFont(new Font(FONT_ANA, Font.PLAIN, 12));

        JScrollPane yazmaScroll = new JScrollPane(yorumAlani);
        yazmaScroll.setBackground(BG_TUVAL);
        yazmaScroll.getViewport().setBackground(BG_TUVAL);
        yazmaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        yazmaScroll.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(6, 8, 6, 8)));

        JPanel okumaKarti = new JPanel(new BorderLayout());
        okumaKarti.setBackground(BG_KART);
        okumaKarti.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(8, 10, 8, 10)));

        okunanNotEtiketi = new JLabel();
        okunanNotEtiketi.setForeground(YAZI_ANA);
        okunanNotEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        okunanNotEtiketi.setVerticalAlignment(SwingConstants.TOP);

        JScrollPane okumaScroll = new JScrollPane(okunanNotEtiketi);
        okumaScroll.setBorder(null);
        okumaScroll.getViewport().setBackground(BG_KART);
        okumaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        okumaKarti.add(okumaScroll, BorderLayout.CENTER);

        notKartLayout = new CardLayout();
        notIcerikKartlari = new JPanel(notKartLayout);
        notIcerikKartlari.setPreferredSize(new Dimension(0, 92));
        notIcerikKartlari.add(yazmaScroll, "YAZMA");
        notIcerikKartlari.add(okumaKarti, "OKUMA");

        notAksiyonBtn = new ModernButon("Notu Kaydet", BG_GIRIS, KEHRIBAR);
        notAksiyonBtn.addActionListener(e -> notButonunaTiklandi());

        gunlukKapsayici.add(notUstBar, BorderLayout.NORTH);
        gunlukKapsayici.add(notIcerikKartlari, BorderLayout.CENTER);
        gunlukKapsayici.add(notAksiyonBtn, BorderLayout.SOUTH);

        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));
        ustBlok.setBackground(BG_SIDEBAR);

        ustBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksiyonGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        bolumGrafikPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);
        gunlukKapsayici.setAlignmentX(Component.LEFT_ALIGNMENT);

        ustBlok.add(ustBilgi);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(aksiyonGrid);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(bolumGrafikPaneli);
        ustBlok.add(Box.createVerticalStrut(10));
        ustBlok.add(gunlukKapsayici);

        ModernButon silBtn = new ModernButon("Arşivden Sil", KIRMIZI, Color.WHITE);
        silBtn.addActionListener(e -> seciliIcerigiSil());

        cekmece.add(ustBlok, BorderLayout.NORTH);
        cekmece.add(silBtn, BorderLayout.SOUTH);
        return cekmece;
    }

    private void sezonSecimiDegisti() {
        if (secicilerGuncelleniyor || !(seciliIcerik instanceof Dizi)) return;
        Dizi d = (Dizi) seciliIcerik;
        int sezonIndeks = sezonNotSecici.getSelectedIndex();

        secicilerGuncelleniyor = true;
        if (sezonIndeks <= 0) {
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
        } else {
            int bolumAdet = d.getSezonBolumSayisi(sezonIndeks);
            DefaultComboBoxModel<String> bolumModel = new DefaultComboBoxModel<>();
            for (int b = 1; b <= bolumAdet; b++) {
                String isaret = !d.getSezonBolumNotu(sezonIndeks, b).isEmpty() ? " *" : "";
                bolumModel.addElement("B" + b + isaret);
            }
            bolumNotSecici.setModel(bolumModel);
            bolumNotSecici.setSelectedIndex(0);
            bolumNotSecici.setVisible(true);
            bolumPuanSecici.setVisible(true);
        }
        secicilerGuncelleniyor = false;

        seciliBolumNotunuYukle();
    }

    private void seciliBolumePuanVer() {
        if (secicilerGuncelleniyor) return;
        if (!(seciliIcerik instanceof Dizi)) return;
        int sezonNo = sezonNotSecici.getSelectedIndex();
        if (sezonNo <= 0 || !bolumNotSecici.isVisible()) return;

        int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
        Dizi dizi = (Dizi) seciliIcerik;
        int secim = bolumPuanSecici.getSelectedIndex();
        dizi.setSezonBolumPuani(sezonNo, bolumNo, secim);

        degisiklikleriKaydet();
        bolumGrafikPaneli.setDizi(dizi);
        bolumGrafikPaneli.repaint();
        bilgiVer(String.format("S%02dB%02d bölüm puanı güncellendi.", sezonNo, bolumNo));
    }

    private static ImageIcon afisIkonuHazirla(File dosya, boolean detayCekmecesiMi) {
        try {
            BufferedImage img = ImageIO.read(dosya);
            if (img == null) return null;

            int w = img.getWidth();
            int h = img.getHeight();
            boolean yatayMi = w > h;

            int hedefGenislik;
            int hedefYukseklik;

            if (detayCekmecesiMi) {
                if (yatayMi) {
                    hedefGenislik = 148;
                    hedefYukseklik = 96;
                } else {
                    hedefGenislik = 105;
                    hedefYukseklik = 152;
                }
            } else {
                if (yatayMi) {
                    hedefGenislik = 128;
                    hedefYukseklik = 84;
                } else {
                    hedefGenislik = 88;
                    hedefYukseklik = 128;
                }
            }

            double oran = Math.min((double) hedefGenislik / w, (double) hedefYukseklik / h);
            int yeniW = Math.max(1, (int) Math.round(w * oran));
            int yeniH = Math.max(1, (int) Math.round(h * oran));

            Image olcekli = img.getScaledInstance(yeniW, yeniH, Image.SCALE_SMOOTH);
            return new ImageIcon(olcekli);
        } catch (IOException e) {
            return null;
        }
    }

    private static boolean gorselYatayMi(File dosya) {
        try {
            BufferedImage img = ImageIO.read(dosya);
            return img != null && img.getWidth() > img.getHeight();
        } catch (IOException e) {
            return false;
        }
    }

    private void notButonunaTiklandi() {
        if (seciliIcerik == null) return;

        if (notDuzenlemeModu) {
            String yazilan = yorumAlani.getText().trim();
            int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;

            if (sezonIndeks <= 0) {
                seciliIcerik.setYorum(yazilan);
            } else if (seciliIcerik instanceof Dizi) {
                int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
                ((Dizi) seciliIcerik).setSezonBolumNotu(sezonIndeks, bolumNo, yazilan);
            }
            degisiklikleriKaydet();

            if (yazilan.isEmpty()) {
                notModunuAyarla(true, "");
            } else {
                notModunuAyarla(false, yazilan);
            }
            bilgiVer("\"" + seciliIcerik.getAd() + "\" notu kaydedildi.");
        } else {
            String mevcutMetin = mevcutSeciliNotuGetir();
            notModunuAyarla(true, mevcutMetin);
            yorumAlani.requestFocusInWindow();
        }
    }

    private String mevcutSeciliNotuGetir() {
        if (seciliIcerik == null) return "";
        int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;
        if (sezonIndeks <= 0) {
            String y = seciliIcerik.getYorum();
            return (y == null || y.trim().equals("-") || y.trim().equals(".")) ? "" : y.trim();
        } else if (seciliIcerik instanceof Dizi) {
            int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
            return ((Dizi) seciliIcerik).getSezonBolumNotu(sezonIndeks, bolumNo);
        }
        return "";
    }

    private void seciliBolumNotunuYukle() {
        if (secicilerGuncelleniyor) return;
        int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;

        if (seciliIcerik instanceof Dizi && sezonIndeks > 0 && bolumNotSecici.isVisible()) {
            int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
            bolumPuanSecici.setVisible(true);
            secicilerGuncelleniyor = true;
            double puan = ((Dizi) seciliIcerik).getSezonBolumPuani(sezonIndeks, bolumNo);
            bolumPuanSecici.setSelectedIndex((int) Math.round(puan));
            secicilerGuncelleniyor = false;
        } else {
            bolumPuanSecici.setVisible(false);
        }

        String metin = mevcutSeciliNotuGetir();
        if (metin.isEmpty()) {
            notModunuAyarla(true, "");
        } else {
            notModunuAyarla(false, metin);
        }
    }

    private void notModunuAyarla(boolean duzenlemeAcik, String metin) {
        this.notDuzenlemeModu = duzenlemeAcik;
        if (duzenlemeAcik) {
            yorumAlani.setText(metin);
            notKartLayout.show(notIcerikKartlari, "YAZMA");
            notAksiyonBtn.setText("Notu Kaydet");
            notAksiyonBtn.setRenkler(BG_GIRIS, KEHRIBAR);
        } else {
            String htmlMetin = "<html><body style='width:235px;'>" + metin.replace("\n", "<br>") + "</body></html>";
            okunanNotEtiketi.setText(htmlMetin);
            notKartLayout.show(notIcerikKartlari, "OKUMA");
            notAksiyonBtn.setText("Notu Düzenle");
            notAksiyonBtn.setRenkler(BG_GIRIS, YAZI_ANA);
        }
    }

    private void vitriniYenile() {
        if (vitrinGridPanel == null) return;
        Icerik[] liste = arsiv.diziyeCevir();
        Locale tr = Locale.of("tr", "TR");
        String aranan = aktifAramaMetniniGetir().toLowerCase(tr);
        int kriterIndeks = filtreKriterKutusu != null ? filtreKriterKutusu.getSelectedIndex() : 0;

        List<Icerik> suzulmus = new ArrayList<>();
        for (Icerik i : liste) {
            if (!aranan.isEmpty()) {
                boolean adEslesir = i.getAd().toLowerCase(tr).contains(aranan);
                boolean turEslesir = i.getTur().toLowerCase(tr).contains(aranan);
                boolean yonetmenEslesir = (i instanceof Film)
                        && ((Film) i).getYonetmen().toLowerCase(tr).contains(aranan);

                if (kriterIndeks == 1 && !adEslesir) continue;
                else if (kriterIndeks == 2 && !turEslesir) continue;
                else if (kriterIndeks == 3 && !yonetmenEslesir) continue;
                else if (kriterIndeks == 0 && !adEslesir && !turEslesir && !yonetmenEslesir) continue;
            }

            if ("FAVORI".equals(aktifSekme) && !i.isFavoriMi()) continue;
            if ("KUYRUK".equals(aktifSekme) && !izlemeKuyrugu.planda(i.getId())) continue;
            if ("IZLENECEK".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.IZLENECEK) continue;
            if ("IZLENIYOR".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.IZLENIYOR) continue;
            if ("TAMAMLANDI".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.TAMAMLANDI) continue;
            if ("FILM".equals(aktifSekme) && !(i instanceof Film)) continue;
            if ("DIZI".equals(aktifSekme) && !(i instanceof Dizi)) continue;
            suzulmus.add(i);
        }
        Icerik[] sonDizi = suzulmus.toArray(new Icerik[0]);

        int siralaSecim = siralamaKutusu != null ? siralamaKutusu.getSelectedIndex() : 0;
        if (siralaSecim == 1) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.AD, true);
        } else if (siralaSecim == 2) {
            Arrays.sort(sonDizi, (a, b) -> Double.compare(b.getPuan(), a.getPuan()));
        } else if (siralaSecim == 3) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, true);
        } else if (siralaSecim == 4) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, false);
        } else if (siralaSecim == 5) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.TAMAMLANMA, false);
        }

        this.sonListelenenDizi = sonDizi;

        switch (aktifSekme) {
            case "FAVORI":
                bolumBaslikEtiketi.setText("Favorilerim");
                bolumAltEtiketi.setText("Favori olarak işaretlediğin yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "KUYRUK":
                bolumBaslikEtiketi.setText("İzleme Sırası (Queue - FIFO)");
                bolumAltEtiketi.setText("İzlenip tamamlanan yapımlar bu sıradan otomatik düşer (" + sonDizi.length + " kayıt)");
                break;
            case "IZLENECEK":
                bolumBaslikEtiketi.setText("İzlenecekler");
                bolumAltEtiketi.setText("Henüz başlanmamış yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "IZLENIYOR":
                bolumBaslikEtiketi.setText("İzleniyor");
                bolumAltEtiketi.setText("Devam etmekte olan diziler ve yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "TAMAMLANDI":
                bolumBaslikEtiketi.setText("Tamamlananlar");
                bolumAltEtiketi.setText("İzlenip bitirilen tüm yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "FILM":
                bolumBaslikEtiketi.setText("Filmler");
                bolumAltEtiketi.setText("Koleksiyondaki sinema filmleri (" + sonDizi.length + " kayıt)");
                break;
            case "DIZI":
                bolumBaslikEtiketi.setText("Diziler");
                bolumAltEtiketi.setText("Sezon ve bölüm bazlı takip edilen diziler (" + sonDizi.length + " kayıt)");
                break;
            default:
                bolumBaslikEtiketi.setText("Tüm Koleksiyon");
                if (arsiv.getBoyut() == 0) {
                    bolumAltEtiketi.setText("Koleksiyonun şu an boş. Sol üstteki '+ Yeni Yapım Ekle' butonuna basarak başlayabilirsin.");
                } else {
                    bolumAltEtiketi.setText("Çift yönlü bağlı listedeki tüm yapımlar (" + sonDizi.length + " kayıt)");
                }
                break;
        }

        vitrinGridPanel.removeAll();
        int kuyrukSira = 1;
        for (Icerik icerik : sonDizi) {
            int siraNo = "KUYRUK".equals(aktifSekme) ? kuyrukSira++ : -1;
            vitrinGridPanel.add(posterKartiOlustur(icerik, siraNo));
        }

        vitrinGridPanel.revalidate();
        vitrinGridPanel.repaint();
    }

    private JPanel posterKartiOlustur(Icerik icerik, int kuyrukSiraNo) {
        boolean seciliMi = (seciliIcerik != null && seciliIcerik.getId() == icerik.getId());
        boolean filmMi = icerik instanceof Film;

        JPanel kart = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(seciliMi ? KEHRIBAR : KENARLIK);
                g2.setStroke(new BasicStroke(seciliMi ? 2f : 1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        kart.setOpaque(false);
        kart.setBackground(seciliMi ? BG_KART_HOVER : BG_KART);
        kart.setBorder(new EmptyBorder(12, 12, 12, 12));
        kart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        kart.setPreferredSize(new Dimension(0, 154));

        JLabel miniPoster = new JLabel("", SwingConstants.CENTER);
        miniPoster.setOpaque(true);
        miniPoster.setBackground(BG_TUVAL);
        miniPoster.setBorder(new LineBorder(KENARLIK, 1));

        String afisYol = icerik.getAfisYolu();
        File afisDosyasi = (afisYol != null && !afisYol.isEmpty()) ? new File(afisYol) : null;

        if (afisDosyasi != null && afisDosyasi.exists()) {
            boolean yatay = gorselYatayMi(afisDosyasi);
            miniPoster.setPreferredSize(yatay ? new Dimension(128, 84) : new Dimension(88, 128));
            ImageIcon ikon = afisIkonuHazirla(afisDosyasi, false);
            miniPoster.setIcon(ikon);
        } else {
            miniPoster.setPreferredSize(new Dimension(88, 128));
            Color[] kapakRenkleri = {
                    new Color(46, 52, 64),
                    new Color(38, 52, 62),
                    new Color(58, 48, 38),
                    new Color(40, 56, 48),
                    new Color(56, 40, 46)
            };
            miniPoster.setBackground(kapakRenkleri[icerik.getId() % kapakRenkleri.length]);
            miniPoster.setForeground(YAZI_ANA);
            miniPoster.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            String kisaAd = icerik.getAd().length() > 14 ? icerik.getAd().substring(0, 13) + "..." : icerik.getAd();
            miniPoster.setText("<html><center><span style='font-size:9px;color:#98A0AE;'>" + (filmMi ? "Film" : "Dizi") + "</span><br><br>" + kisaAd + "</center></html>");
        }

        JPanel posterSarmalayici = new JPanel(new GridBagLayout());
        posterSarmalayici.setOpaque(false);
        posterSarmalayici.add(miniPoster);

        JPanel icerikBilgi = new JPanel();
        icerikBilgi.setLayout(new BoxLayout(icerikBilgi, BoxLayout.Y_AXIS));
        icerikBilgi.setOpaque(false);

        JPanel ustRozetSatiri = new JPanel(new BorderLayout());
        ustRozetSatiri.setOpaque(false);
        ustRozetSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        ustRozetSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JPanel solTipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        solTipPanel.setOpaque(false);

        if (kuyrukSiraNo > 0) {
            JLabel siraLbl = new JLabel("#" + kuyrukSiraNo + " Sırada");
            siraLbl.setForeground(MAVI);
            siraLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
            solTipPanel.add(siraLbl);
        }

        JLabel tipLbl = new JLabel(filmMi ? "Film" : ((Dizi) icerik).getSezonSayisi() + " Sezon Dizi");
        tipLbl.setForeground(YAZI_IKINCIL);
        tipLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        solTipPanel.add(tipLbl);

        ustRozetSatiri.add(solTipPanel, BorderLayout.WEST);
        if (icerik.isFavoriMi()) {
            ustRozetSatiri.add(new KalpIkonu(14, FAVORI_KIRMIZI), BorderLayout.EAST);
        }

        JLabel adLbl = new JLabel(icerik.getAd());
        adLbl.setForeground(YAZI_ANA);
        adLbl.setFont(new Font(FONT_ANA, Font.BOLD, 15));
        adLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        String altSatirMetni;
        if (filmMi) {
            altSatirMetni = ((Film) icerik).getYonetmen();
        } else {
            Dizi d = (Dizi) icerik;
            altSatirMetni = d.mevcutSezonBolumEtiketi() + " (" + d.getIzlenenBolum() + "/" + d.getToplamBolum() + ")";
        }
        String sureBilgisi = icerik.toplamSure() > 0 ? " - " + icerik.toplamSure() + " dk" : "";
        JLabel altLbl = new JLabel(altSatirMetni + sureBilgisi);
        altLbl.setForeground(YAZI_IKINCIL);
        altLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        altLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel altRozet = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        altRozet.setOpaque(false);
        altRozet.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (icerik.getPuan() > 0) {
            double yildizDegeri = Math.round(icerik.getPuan()) / 2.0;
            altRozet.add(new MiniYildizSeridi(yildizDegeri, 12));
        }

        JLabel durumLbl = new JLabel();
        durumLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        if (icerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            durumLbl.setForeground(YESIL);
            durumLbl.setText("Tamamlandı");
        } else if (icerik.getDurum() == IzlemeDurumu.IZLENIYOR) {
            durumLbl.setForeground(KEHRIBAR);
            durumLbl.setText("İzleniyor");
        } else {
            durumLbl.setForeground(YAZI_IKINCIL);
            durumLbl.setText("İzlenecek");
        }
        altRozet.add(durumLbl);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) icerik.tamamlanmaOrani());
        bar.setPreferredSize(new Dimension(120, 5));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        bar.setBackground(BG_GIRIS);
        bar.setForeground(icerik.getDurum() == IzlemeDurumu.TAMAMLANDI ? YESIL : KEHRIBAR);
        bar.setBorderPainted(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        icerikBilgi.add(ustRozetSatiri);
        icerikBilgi.add(Box.createVerticalStrut(4));
        icerikBilgi.add(adLbl);
        icerikBilgi.add(Box.createVerticalStrut(3));
        icerikBilgi.add(altLbl);
        icerikBilgi.add(Box.createVerticalGlue());
        icerikBilgi.add(altRozet);
        icerikBilgi.add(Box.createVerticalStrut(6));
        icerikBilgi.add(bar);

        kart.add(posterSarmalayici, BorderLayout.WEST);
        kart.add(icerikBilgi, BorderLayout.CENTER);

        kart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!seciliMi) {
                    kart.setBackground(BG_KART_HOVER);
                    kart.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!seciliMi) {
                    kart.setBackground(BG_KART);
                    kart.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                icerikSec(icerik);
            }
        });

        return kart;
    }

    private void icerikSec(Icerik icerik) {
        this.seciliIcerik = icerik;
        vitriniYenile();
        geriAlIpucuGuncelle();

        if (icerik == null) {
            detayBaslikEtiketi.setText("Seçim Yok");
            detayMetaEtiketi.setText("<html>Koleksiyondan bir karta tıklayın</html>");
            detayDurumEtiketi.setText("");
            detayIlerlemeBari.setValue(0);
            yildizPaneli.setYildizDegeri(0.0);
            detayAfisEtiketi.setPreferredSize(new Dimension(105, 152));
            detayAfisEtiketi.setIcon(null);
            detayAfisEtiketi.setForeground(YAZI_IKINCIL);
            detayAfisEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
            detayAfisEtiketi.setText("<html><center>Afiş<br>Yok</center></html>");
            afisSecBtn.setText("Afiş Ekle");
            afisKaldirBtn.setVisible(false);
            bolumGrafikPaneli.setVisible(false);
            sezonNotSecici.setVisible(false);
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
            notModunuAyarla(true, "");
            return;
        }

        detayBaslikEtiketi.setText(icerik.getAd());
        boolean filmMi = icerik instanceof Film;
        String sureSatiri = icerik.toplamSure() > 0 ? "<br>Süre: " + icerik.toplamSure() + " dk" : "";
        String favSatiri = icerik.isFavoriMi() ? "<br><span style='color:#E06C75;'>Favorilerde</span>" : "";

        String detay;
        if (filmMi) {
            detay = "<html>Tür: " + icerik.getTur() + "<br>Yönetmen: " + ((Film) icerik).getYonetmen() + sureSatiri + favSatiri + "</html>";
        } else {
            Dizi d = (Dizi) icerik;
            detay = "<html>Tür: " + d.getTur()
                    + "<br>Sezon Bölümleri: " + d.sezonBolumleriMetni()
                    + "<br>İlerleme: " + d.mevcutSezonBolumEtiketi() + " (" + d.getIzlenenBolum() + "/" + d.getToplamBolum() + ")"
                    + sureSatiri + favSatiri + "</html>";
        }
        detayMetaEtiketi.setText(detay);

        String durumMetin = icerik.getDurum() == IzlemeDurumu.TAMAMLANDI ? "Tamamlandı"
                : (icerik.getDurum() == IzlemeDurumu.IZLENIYOR ? "İzleniyor" : "İzlenecek");
        double yildizDegeri = icerik.getPuan() > 0 ? Math.round(icerik.getPuan()) / 2.0 : 0.0;
        String yildizYazi = (yildizDegeri % 1 == 0) ? String.valueOf((int) yildizDegeri) : String.valueOf(yildizDegeri);
        String puanMetin = yildizDegeri > 0 ? "  -  " + yildizYazi + " Yıldız" : "";
        detayDurumEtiketi.setText(durumMetin + puanMetin);
        detayIlerlemeBari.setValue((int) icerik.tamamlanmaOrani());

        yildizPaneli.setYildizDegeri(yildizDegeri);

        if (!filmMi) {
            Dizi d = (Dizi) icerik;
            secicilerGuncelleniyor = true;
            DefaultComboBoxModel<String> sezonModel = new DefaultComboBoxModel<>();
            sezonModel.addElement("Genel");
            for (int s = 1; s <= d.getSezonSayisi(); s++) {
                String notIsareti = d.sezondaNotVarMi(s) ? " *" : "";
                sezonModel.addElement("S" + s + notIsareti);
            }
            sezonNotSecici.setModel(sezonModel);
            sezonNotSecici.setSelectedIndex(0);
            sezonNotSecici.setVisible(true);
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
            secicilerGuncelleniyor = false;

            bolumGrafikPaneli.setDizi(d);
            bolumGrafikPaneli.setVisible(true);
        } else {
            sezonNotSecici.setVisible(false);
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
            bolumGrafikPaneli.setVisible(false);
        }

        seciliBolumNotunuYukle();

        if (icerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            detayIlerletBtn.setText("Tekrar İzle");
        } else {
            detayIlerletBtn.setText(filmMi ? "İzlendi Yap" : "+1 Bölüm");
        }

        detayFavBtn.setText(icerik.isFavoriMi() ? "Favoriden Çıkar" : "Favoriye Ekle");
        detayKuyrukBtn.setText(izlemeKuyrugu.planda(icerik.getId()) ? "Sıradan Çıkar" : "Sıraya Al");

        String yol = icerik.getAfisYolu();
        File afisDosyasi = (yol != null && !yol.isEmpty()) ? new File(yol) : null;
        if (afisDosyasi != null && afisDosyasi.exists()) {
            boolean yatay = gorselYatayMi(afisDosyasi);
            detayAfisEtiketi.setPreferredSize(yatay ? new Dimension(148, 96) : new Dimension(105, 152));
            detayAfisEtiketi.setText("");
            detayAfisEtiketi.setIcon(afisIkonuHazirla(afisDosyasi, true));
            afisSecBtn.setText("Değiştir");
            afisKaldirBtn.setVisible(true);
        } else {
            detayAfisEtiketi.setPreferredSize(new Dimension(105, 152));
            detayAfisEtiketi.setIcon(null);
            detayAfisEtiketi.setForeground(YAZI_IKINCIL);
            detayAfisEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
            detayAfisEtiketi.setText("<html><center>Afiş<br>Yok</center></html>");
            afisSecBtn.setText("Afiş Ekle");
            afisKaldirBtn.setVisible(false);
        }
        detayAfisEtiketi.revalidate();
        detayAfisEtiketi.repaint();
    }

    private int sezonScrollYuksekligiHesapla(int sezonSayisi) {
        return Math.min(160, Math.max(38, sezonSayisi * 34 + 6));
    }

    private JPanel sezonKutulariniOlustur(int adet, int[] mevcutDegerler, List<JTextField> ciktiAlanlari) {
        JPanel listePaneli = new JPanel();
        listePaneli.setLayout(new BoxLayout(listePaneli, BoxLayout.Y_AXIS));
        ciktiAlanlari.clear();

        int guvenliAdet = Math.max(1, Math.min(200, adet));
        for (int i = 0; i < guvenliAdet; i++) {
            int varsayilan = (mevcutDegerler != null && i < mevcutDegerler.length) ? mevcutDegerler[i] : 10;
            JTextField tf = new JTextField(String.valueOf(varsayilan), 8);
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel lbl = new JLabel((i + 1) + ". Sezon Bölüm Sayısı:");
            lbl.setPreferredSize(new Dimension(165, 24));
            row.add(lbl, BorderLayout.WEST);
            row.add(tf, BorderLayout.CENTER);
            listePaneli.add(row);
            ciktiAlanlari.add(tf);
        }
        return listePaneli;
    }

    // yeni yapım ekleme
    private void yeniIcerikPenceresiAc() {
        JComboBox<String> tipSec = new JComboBox<>(new String[]{"Film", "Dizi"});
        JTextField adIn = new JTextField(16);
        JTextField turIn = new JTextField(16);
        JTextField sureIn = new JTextField(16);
        JTextField yonetmenIn = new JTextField(16);
        JTextField sezonSayisiIn = new JTextField("1", 16);
        JCheckBox favIn = new JCheckBox("Favorilere Ekle");

        List<JTextField> sezonBolumAlanlari = new ArrayList<>();
        JPanel sezonAlanlariKapsayici = new JPanel(new BorderLayout());
        JScrollPane sezonScroll = new JScrollPane(sezonAlanlariKapsayici);
        sezonScroll.setPreferredSize(new Dimension(350, sezonScrollYuksekligiHesapla(1)));
        sezonScroll.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setPreferredSize(new Dimension(165, 26));
            p.add(lbl, BorderLayout.WEST);
            p.add(bilesen, BorderLayout.CENTER);
            return p;
        };

        JPanel tipSatiri = satirYap.apply("İçerik Tipi:", tipSec);
        JPanel adSatiri = satirYap.apply("Ad:", adIn);
        JPanel turSatiri = satirYap.apply("Tür:", turIn);
        JPanel sureSatiri = satirYap.apply("Film Süresi (dk):", sureIn);
        JPanel yonetmenSatiri = satirYap.apply("Yönetmen:", yonetmenIn);
        JPanel sezonSayisiSatiri = satirYap.apply("Sezon Sayısı:", sezonSayisiIn);
        JPanel favSatiri = satirYap.apply("Favori:", favIn);

        sezonSayisiSatiri.setVisible(false);
        sezonScroll.setVisible(false);

        Runnable sezonKutulariniYenile = () -> {
            int[] eskiDegerler = new int[sezonBolumAlanlari.size()];
            for (int i = 0; i < sezonBolumAlanlari.size(); i++) {
                try {
                    eskiDegerler[i] = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                } catch (NumberFormatException ignored) {
                    eskiDegerler[i] = 10;
                }
            }
            int yeniAdet;
            try {
                yeniAdet = Integer.parseInt(sezonSayisiIn.getText().trim());
                if (yeniAdet < 1 || yeniAdet > 200) yeniAdet = 1;
            } catch (NumberFormatException ex) {
                yeniAdet = 1;
            }
            sezonAlanlariKapsayici.removeAll();
            sezonAlanlariKapsayici.add(sezonKutulariniOlustur(yeniAdet, eskiDegerler, sezonBolumAlanlari), BorderLayout.CENTER);
            sezonScroll.setPreferredSize(new Dimension(350, sezonScrollYuksekligiHesapla(yeniAdet)));
            sezonAlanlariKapsayici.revalidate();
            sezonAlanlariKapsayici.repaint();
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null) {
                pencere.pack();
            }
        };

        sezonKutulariniYenile.run();

        sezonSayisiIn.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
            @Override public void removeUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
            @Override public void changedUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
        });

        form.add(tipSatiri);
        form.add(adSatiri);
        form.add(turSatiri);
        form.add(sureSatiri);
        form.add(yonetmenSatiri);
        form.add(sezonSayisiSatiri);
        form.add(sezonScroll);
        form.add(favSatiri);

        tipSec.addActionListener(e -> {
            boolean filmMi = "Film".equals(tipSec.getSelectedItem());
            sureSatiri.setVisible(filmMi);
            yonetmenSatiri.setVisible(filmMi);
            sezonSayisiSatiri.setVisible(!filmMi);
            sezonScroll.setVisible(!filmMi);
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null) {
                pencere.pack();
            }
        });

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(this, form, "Yeni Yapım Ekle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) return;

            boolean filmMi = "Film".equals(tipSec.getSelectedItem());
            String ad = adIn.getText().trim();
            String tur = turIn.getText().trim();

            if (ad.isEmpty() || tur.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen Ad ve Tür alanlarını doldurun.", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                continue;
            }

            boolean ayniKayitVarMi = false;
            for (Icerik mevcut : arsiv.diziyeCevir()) {
                if (mevcut.getAd().trim().equalsIgnoreCase(ad)) {
                    ayniKayitVarMi = true;
                    break;
                }
            }
            if (ayniKayitVarMi) {
                JOptionPane.showMessageDialog(
                        this,
                        "\"" + ad + "\" zaten koleksiyonunuzda kayıtlı; aynı yapımı ikinci kez ekleyemezsiniz.",
                        "Zaten Mevcut",
                        JOptionPane.WARNING_MESSAGE
                );
                adIn.requestFocusInWindow();
                continue;
            }

            Icerik yeni;
            if (filmMi) {
                String yonetmen = yonetmenIn.getText().trim();
                if (yonetmen.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Lütfen Yönetmen alanını doldurun.", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                    yonetmenIn.requestFocusInWindow();
                    continue;
                }
                int sure;
                try {
                    sure = Integer.parseInt(sureIn.getText().trim());
                    if (sure < 1 || sure > 10000) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Film süresi 1 ile 10.000 dakika arasında bir tam sayı olmalıdır (örneğin: 120).", "Geçersiz Süre", JOptionPane.WARNING_MESSAGE);
                    sureIn.requestFocusInWindow();
                    continue;
                }
                yeni = new Film(siradakiId++, ad, tur, sure, yonetmen);
            } else {
                int sezonSayisi;
                try {
                    sezonSayisi = Integer.parseInt(sezonSayisiIn.getText().trim());
                    if (sezonSayisi < 1 || sezonSayisi > 200 || sezonBolumAlanlari.size() != sezonSayisi) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Sezon sayısı 1 ile 200 arasında bir tam sayı olmalıdır.", "Geçersiz Sezon Sayısı", JOptionPane.WARNING_MESSAGE);
                    sezonSayisiIn.requestFocusInWindow();
                    continue;
                }

                int[] sezonBolumleri = new int[sezonSayisi];
                boolean hataliSezonBolumu = false;
                for (int i = 0; i < sezonSayisi; i++) {
                    try {
                        int b = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        if (b < 1 || b > 1000) {
                            hataliSezonBolumu = true;
                            break;
                        }
                        sezonBolumleri[i] = b;
                    } catch (NumberFormatException ex) {
                        hataliSezonBolumu = true;
                        break;
                    }
                }
                if (hataliSezonBolumu) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Her sezonun bölüm sayısı 1 ile 1000 arasında bir tam sayı olmalıdır.",
                            "Geçersiz Bölüm Sayısı",
                            JOptionPane.WARNING_MESSAGE
                    );
                    continue;
                }
                yeni = new Dizi(siradakiId++, ad, tur, 0, sezonBolumleri);
            }

            yeni.setPuan(0.0);
            yeni.setFavoriMi(favIn.isSelected());
            arsiveEkleVeYiginKur(yeni);
            degisiklikleriKaydet();

            icerikSec(yeni);
            bilgiVer("\"" + yeni.getAd() + "\" koleksiyonuna eklendi.");
            break;
        }
    }

    // düzenleme penceresi
    private void seciliIcerigiDuzenle() {
        if (seciliIcerik == null) return;
        boolean filmMi = seciliIcerik instanceof Film;

        JTextField adInput = new JTextField(seciliIcerik.getAd(), 16);
        JTextField turInput = new JTextField(seciliIcerik.getTur(), 16);
        JTextField sureInput = new JTextField(String.valueOf(seciliIcerik.getSure()), 16);
        JCheckBox favInput = new JCheckBox("Favori", seciliIcerik.isFavoriMi());

        JTextField yonetmenInput = new JTextField(filmMi ? ((Film) seciliIcerik).getYonetmen() : "", 16);
        Dizi mevcutDizi = !filmMi ? (Dizi) seciliIcerik : null;
        JTextField sezonSayisiInput = new JTextField(mevcutDizi != null ? String.valueOf(mevcutDizi.getSezonSayisi()) : "1", 16);
        JTextField izlenenBolumInput = new JTextField(mevcutDizi != null ? String.valueOf(mevcutDizi.getIzlenenBolum()) : "0", 16);

        int[] baslangicBolumleri = mevcutDizi != null ? mevcutDizi.getSezonBolumSayilariDizisi() : new int[]{1};
        List<JTextField> sezonBolumAlanlari = new ArrayList<>();
        JPanel sezonAlanlariKapsayici = new JPanel(new BorderLayout());
        JScrollPane sezonScroll = new JScrollPane(sezonAlanlariKapsayici);
        sezonScroll.setPreferredSize(new Dimension(350, sezonScrollYuksekligiHesapla(baslangicBolumleri.length)));
        sezonScroll.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setPreferredSize(new Dimension(165, 26));
            p.add(lbl, BorderLayout.WEST);
            p.add(bilesen, BorderLayout.CENTER);
            return p;
        };

        form.add(satirYap.apply("Ad:", adInput));
        form.add(satirYap.apply("Tür:", turInput));

        if (filmMi) {
            form.add(satirYap.apply("Film Süresi (dk):", sureInput));
            form.add(satirYap.apply("Yönetmen:", yonetmenInput));
        } else {
            form.add(satirYap.apply("Sezon Sayısı:", sezonSayisiInput));
            form.add(sezonScroll);
            form.add(satirYap.apply("Toplam İzlenen Bölüm:", izlenenBolumInput));

            sezonAlanlariKapsayici.add(sezonKutulariniOlustur(baslangicBolumleri.length, baslangicBolumleri, sezonBolumAlanlari), BorderLayout.CENTER);

            sezonSayisiInput.getDocument().addDocumentListener(new DocumentListener() {
                private void guncelle() {
                    int[] eskiDegerler = new int[sezonBolumAlanlari.size()];
                    for (int i = 0; i < sezonBolumAlanlari.size(); i++) {
                        try {
                            eskiDegerler[i] = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        } catch (NumberFormatException ignored) {
                            eskiDegerler[i] = 10;
                        }
                    }
                    int yeniAdet;
                    try {
                        yeniAdet = Integer.parseInt(sezonSayisiInput.getText().trim());
                        if (yeniAdet < 1 || yeniAdet > 200) yeniAdet = 1;
                    } catch (NumberFormatException ex) {
                        yeniAdet = 1;
                    }
                    sezonAlanlariKapsayici.removeAll();
                    sezonAlanlariKapsayici.add(sezonKutulariniOlustur(yeniAdet, eskiDegerler, sezonBolumAlanlari), BorderLayout.CENTER);
                    sezonScroll.setPreferredSize(new Dimension(350, sezonScrollYuksekligiHesapla(yeniAdet)));
                    sezonAlanlariKapsayici.revalidate();
                    sezonAlanlariKapsayici.repaint();
                    Window pencere = SwingUtilities.getWindowAncestor(form);
                    if (pencere != null) {
                        pencere.pack();
                    }
                }

                @Override public void insertUpdate(DocumentEvent e) { guncelle(); }
                @Override public void removeUpdate(DocumentEvent e) { guncelle(); }
                @Override public void changedUpdate(DocumentEvent e) { guncelle(); }
            });
        }
        form.add(satirYap.apply("Favori:", favInput));

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(this, form, "Düzenle: " + seciliIcerik.getAd(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) return;

            try {
                String yeniAd = adInput.getText().trim();
                String yeniTur = turInput.getText().trim();
                if (yeniAd.isEmpty() || yeniTur.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ad ve Tür alanları boş bırakılamaz.", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                    continue;
                }

                int yeniSure = seciliIcerik.getSure();
                if (filmMi) {
                    yeniSure = Integer.parseInt(sureInput.getText().trim());
                    if (yeniSure < 1 || yeniSure > 10000) {
                        JOptionPane.showMessageDialog(this, "Film süresi 1 ile 10.000 dakika arasında olmalıdır.", "Geçersiz Süre", JOptionPane.WARNING_MESSAGE);
                        sureInput.requestFocusInWindow();
                        continue;
                    }
                    if (yonetmenInput.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Yönetmen alanı boş bırakılamaz.", "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
                        yonetmenInput.requestFocusInWindow();
                        continue;
                    }
                    yiginaIslemKaydet(seciliIcerik, "Düzenleme öncesi (" + seciliIcerik.getAd() + ")");
                } else {
                    int yeniSezonSayisi = Integer.parseInt(sezonSayisiInput.getText().trim());
                    if (yeniSezonSayisi < 1 || yeniSezonSayisi > 200 || sezonBolumAlanlari.size() != yeniSezonSayisi) {
                        JOptionPane.showMessageDialog(this, "Sezon sayısı 1 ile 200 arasında bir tam sayı olmalıdır.", "Geçersiz Sezon Sayısı", JOptionPane.WARNING_MESSAGE);
                        continue;
                    }

                    int[] yeniSezonBolumleri = new int[yeniSezonSayisi];
                    int yeniToplam = 0;
                    for (int i = 0; i < yeniSezonSayisi; i++) {
                        int b = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        if (b < 1 || b > 1000) {
                            throw new NumberFormatException();
                        }
                        yeniSezonBolumleri[i] = b;
                        yeniToplam += b;
                    }

                    int yeniIzlenen = Integer.parseInt(izlenenBolumInput.getText().trim());
                    if (yeniIzlenen < 0 || yeniIzlenen > yeniToplam) {
                        JOptionPane.showMessageDialog(
                                this,
                                "İzlenen bölüm sayısı 0 ile " + yeniToplam + " arasında olmalıdır.",
                                "Geçersiz Bölüm Sayısı",
                                JOptionPane.WARNING_MESSAGE
                        );
                        continue;
                    }
                    yiginaIslemKaydet(seciliIcerik, "Düzenleme öncesi (" + seciliIcerik.getAd() + ")");
                    mevcutDizi.sezonBolumleriAyarla(yeniSezonBolumleri, yeniIzlenen);
                }

                seciliIcerik.durumuGeriYukle(yeniAd, yeniTur, yeniSure, seciliIcerik.isIzlendiMi(), seciliIcerik.getPuan(), seciliIcerik.getDurum());
                seciliIcerik.setFavoriMi(favInput.isSelected());

                if (filmMi) {
                    ((Film) seciliIcerik).setYonetmen(yonetmenInput.getText().trim());
                }

                if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
                    izlemeKuyrugu.plandanSil(seciliIcerik.getId());
                }

                degisiklikleriKaydet();
                icerikSec(seciliIcerik);
                bilgiVer("\"" + seciliIcerik.getAd() + "\" güncellendi.");
                break;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Süre, sezon ve bölüm alanlarına 1-1000 arası geçerli tam sayılar girin.", "Geçersiz Sayı", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void seciliIcerigiIlerlet() {
        if (seciliIcerik == null) return;

        if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            yiginaIslemKaydet(seciliIcerik, "Tekrar izlemeye alındı (TAMAMLANDI -> IZLENECEK)");
            seciliIcerik.setDurum(IzlemeDurumu.IZLENECEK);
            seciliIcerik.setIzlendiMi(false);
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" tekrar izlenmek üzere listeye döndürüldü.");
            return;
        }

        if (seciliIcerik instanceof Film) {
            Film f = (Film) seciliIcerik;
            yiginaIslemKaydet(seciliIcerik, f.isIzlendiMi() ? "İzlendi -> İzlenmedi" : "İzlenmedi -> İzlendi");
            f.izlendiIsaretle(!f.isIzlendiMi());
        } else if (seciliIcerik instanceof Dizi) {
            Dizi d = (Dizi) seciliIcerik;
            String oncekiEtiket = d.mevcutSezonBolumEtiketi();
            d.bolumIlerlet();
            yiginaIslemKaydet(seciliIcerik, "Bölüm ilerletme (" + oncekiEtiket + " -> " + d.mevcutSezonBolumEtiketi() + ")");
        }

        boolean siradanDustu = false;
        if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
            izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            siradanDustu = true;
        }

        degisiklikleriKaydet();
        icerikSec(seciliIcerik);

        if (siradanDustu) {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" tamamlandı ve izleme sırasından otomatik çıkarıldı.");
        } else {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" ilerlemesi güncellendi.");
        }
    }

    private void seciliIcerigiFavorile() {
        if (seciliIcerik == null) return;
        seciliIcerik.setFavoriMi(!seciliIcerik.isFavoriMi());
        degisiklikleriKaydet();
        icerikSec(seciliIcerik);
        bilgiVer(seciliIcerik.isFavoriMi() ? "Favorilere eklendi." : "Favorilerden çıkarıldı.");
    }

    private void seciliKuyrukDurumuDegistir() {
        if (seciliIcerik == null) return;
        if (izlemeKuyrugu.planda(seciliIcerik.getId())) {
            izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            bilgiVer("\"" + seciliIcerik.getAd() + "\" izleme sırasından çıkarıldı.");
        } else {
            izlemeKuyrugu.sirayaEkle(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" izleme sırasına (Queue) eklendi.");
        }
        degisiklikleriKaydet();
        icerikSec(seciliIcerik);
    }

    private void seciliIcerigiGeriAl() {
        if (seciliIcerik == null) return;
        YiginTest yigin = yiginHaritasi.get(seciliIcerik.getId());
        if (yigin != null && yigin.geriAl()) {
            List<String> gecmis = islemGecmisi.get(seciliIcerik.getId());
            String geriAlinanAciklama = (gecmis != null && !gecmis.isEmpty())
                    ? gecmis.remove(gecmis.size() - 1)
                    : "Son işlem";
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("Yığından (Stack) geri alındı: " + geriAlinanAciklama);
        } else {
            JOptionPane.showMessageDialog(this, "Bu yapım için yığında geri alınacak işlem yok.");
        }
    }

    private void seciliIcerigiSil() {
        if (seciliIcerik == null) return;
        String silinenAd = seciliIcerik.getAd();

        int onay = JOptionPane.showConfirmDialog(
                this,
                "\"" + silinenAd + "\" yapımını arşivden silmek istediğinize emin misiniz?\nVarsa tüm puan ve bölüm notları da silinecektir.",
                "Silme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (onay != JOptionPane.YES_OPTION) return;

        yerelAfisDosyasiniSil(seciliIcerik.getAfisYolu());
        int id = seciliIcerik.getId();
        arsiv.sil(id);
        izlemeKuyrugu.plandanSil(id);
        yiginHaritasi.remove(id);
        islemGecmisi.remove(id);
        degisiklikleriKaydet();

        Icerik[] kalanlar = arsiv.diziyeCevir();
        icerikSec(kalanlar.length > 0 ? kalanlar[0] : null);
        bilgiVer("\"" + silinenAd + "\" arşivden silindi.");
    }

    private void yerelAfisDosyasiniSil(String yol) {
        if (yol != null && yol.startsWith("afisler/")) {
            try {
                Files.deleteIfExists(Paths.get(yol));
            } catch (IOException ignored) {}
        }
    }

    private void afisSecVeYukle() {
        if (seciliIcerik == null) return;
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Afiş Görseli Seç");
        secici.setFileFilter(new FileNameExtensionFilter("Görsel Dosyaları (JPG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File kaynakDosya = secici.getSelectedFile();
            String eskiYol = seciliIcerik.getAfisYolu();
            try {
                Path afisKlasoru = Paths.get("afisler");
                if (!Files.exists(afisKlasoru)) {
                    Files.createDirectories(afisKlasoru);
                }
                String dosyaAdi = kaynakDosya.getName();
                int nokta = dosyaAdi.lastIndexOf('.');
                String uzanti = nokta >= 0 ? dosyaAdi.substring(nokta) : ".jpg";
                String yeniAd = seciliIcerik.getId() + "_" + System.currentTimeMillis() + uzanti;
                Path hedefYol = afisKlasoru.resolve(yeniAd);

                Files.copy(kaynakDosya.toPath(), hedefYol, StandardCopyOption.REPLACE_EXISTING);
                seciliIcerik.setAfisYolu("afisler/" + yeniAd);
                yerelAfisDosyasiniSil(eskiYol);
            } catch (IOException ex) {
                seciliIcerik.setAfisYolu(kaynakDosya.getAbsolutePath());
            }

            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("Afiş görseli güncellendi.");
        }
    }

    private void afisKaldir() {
        if (seciliIcerik == null) return;
        int onay = JOptionPane.showConfirmDialog(
                this,
                "\"" + seciliIcerik.getAd() + "\" yapımının afiş görselini kaldırmak istediğinize emin misiniz?",
                "Afiş Kaldırma Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (onay != JOptionPane.YES_OPTION) return;

        yerelAfisDosyasiniSil(seciliIcerik.getAfisYolu());
        seciliIcerik.setAfisYolu("");
        degisiklikleriKaydet();
        icerikSec(seciliIcerik);
        bilgiVer("Afiş görseli kaldırıldı.");
    }

    private void ikiliAramaYap() {
        String aranan = aktifAramaMetniniGetir();
        if (aranan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Binary Search için arama kutusuna tam yapım adını yazın.");
            aramaAlani.requestFocusInWindow();
            return;
        }
        Icerik[] sirali = IcerikSiralayici.sirala(arsiv.diziyeCevir(), SiralamaKriteri.AD, true);
        int indeks = IcerikSorgulayici.adaGoreIkiliArama(sirali, aranan);
        if (indeks != -1) {
            icerikSec(sirali[indeks]);
            bilgiVer("Binary Search ile bulundu (indeks: " + indeks + ").");
        } else {
            JOptionPane.showMessageDialog(this, "\"" + aranan + "\" bulunamadı.");
        }
    }

    private void istatistikleriGuncelle() {
        Icerik[] hepsi = arsiv.diziyeCevir();
        int fav = 0, biten = 0, devam = 0;
        for (Icerik i : hepsi) {
            if (i.isFavoriMi()) fav++;
            if (i.getDurum() == IzlemeDurumu.TAMAMLANDI) biten++;
            else if (i.getDurum() == IzlemeDurumu.IZLENIYOR) devam++;
        }
        if (solIstatistikEtiketi != null) {
            solIstatistikEtiketi.setText("<html>"
                    + "<span style='color:#98A0AE;font-size:11px;font-weight:bold;'>" + aktifKullaniciAdi + "</span><br><br>"
                    + "Toplam Yapım: <b>" + hepsi.length + "</b><br>"
                    + "İzleniyor: <b style='color:#F5B041;'>" + devam + "</b><br>"
                    + "Tamamlanan: <b style='color:#2ECC71;'>" + biten + "</b><br>"
                    + "Favoriler: <b style='color:#E06C75;'>" + fav + "</b>"
                    + "</html>");
        }
    }

    private void bilgiVer(String mesaj) {
        if (durumCubugu != null) durumCubugu.setText(mesaj);
    }

    // =========================================================================
    // bölüm bazlı mini seyir grafiği (düşük / orta / yüksek renk grupları)
    // =========================================================================
    private static class BolumGrafikPaneli extends JPanel {
        private static final Color DUSUK_MERCAN = new Color(224, 108, 117);
        private static final Color ORTA_ADACAYI = new Color(120, 185, 145);
        private static final Color YUKSEK_KEHRIBAR = new Color(245, 176, 65);

        private Dizi dizi;

        public BolumGrafikPaneli() {
            setPreferredSize(new Dimension(0, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setBackground(BG_KART);
            setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(4, 8, 4, 8)));
        }

        public void setDizi(Dizi dizi) {
            this.dizi = dizi;
            repaint();
        }

        private Color puanGrubuRengi(double puan) {
            if (puan >= 4.5) return YUKSEK_KEHRIBAR; // 5 yıldız: yüksek
            if (puan >= 2.5) return ORTA_ADACAYI;   // 3-4 yıldız: orta
            return DUSUK_MERCAN;                    // 1-2 yıldız: düşük
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (dizi == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(YAZI_IKINCIL);
            g2.setFont(new Font(FONT_ANA, Font.BOLD, 10));
            double ort = dizi.ortalamaBolumPuani();
            String baslik = ort > 0
                    ? String.format(Locale.US, "Bölüm Seyir Grafiği (Ort: %.1f/5)", ort)
                    : "Bölüm Seyir Grafiği (Sezon ve bölüm seçip puan verin)";
            g2.drawString(baslik, 8, 13);

            int toplam = Math.min(dizi.getToplamBolum(), 40);
            int alanX = 8;
            int alanY = 18;
            int alanW = getWidth() - 16;
            int alanH = getHeight() - 22;

            if (toplam > 0 && alanW > 0) {
                int aralik = 2;
                int cubukW = Math.max(3, (alanW - (toplam - 1) * aralik) / toplam);
                for (int b = 1; b <= toplam; b++) {
                    double puan = dizi.getBolumPuani(b);
                    int x = alanX + (b - 1) * (cubukW + aralik);
                    if (x + cubukW > alanX + alanW) break;

                    if (puan > 0) {
                        int h = Math.max(4, (int) Math.round((puan / 5.0) * alanH));
                        g2.setColor(puanGrubuRengi(puan));
                        g2.fillRoundRect(x, alanY + (alanH - h), cubukW, h, 3, 3);
                    } else {
                        g2.setColor(BG_GIRIS);
                        g2.fillRoundRect(x, alanY + alanH - 3, cubukW, 3, 2, 2);
                    }
                }
            }
            g2.dispose();
        }
    }

    // =========================================================================
    // özel vektör çizimli ikonlar
    // =========================================================================
    private static Shape yildizSekliOlustur(double cx, double cy, double disYaricap, double icYaricap) {
        Path2D yol = new Path2D.Double();
        double aci = -Math.PI / 2;
        double adim = Math.PI / 5;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? disYaricap : icYaricap;
            double x = cx + Math.cos(aci) * r;
            double y = cy + Math.sin(aci) * r;
            if (i == 0) yol.moveTo(x, y);
            else yol.lineTo(x, y);
            aci += adim;
        }
        yol.closePath();
        return yol;
    }

    private static void tekYildizCiz(Graphics2D g2, double cx, double cy, double r, double doluluk) {
        Shape yildiz = yildizSekliOlustur(cx, cy, r, r * 0.42);
        if (doluluk >= 1.0) {
            g2.setColor(KEHRIBAR);
            g2.fill(yildiz);
        } else if (doluluk <= 0.0) {
            g2.setColor(YILDIZ_BOS);
            g2.fill(yildiz);
        } else {
            g2.setColor(YILDIZ_BOS);
            g2.fill(yildiz);
            Shape eskiKlip = g2.getClip();
            g2.clip(new Rectangle2D.Double(cx - r - 1, cy - r - 1, r + 1, 2 * r + 2));
            g2.setColor(KEHRIBAR);
            g2.fill(yildiz);
            g2.setClip(eskiKlip);
        }
    }

    private static class KalpIkonu extends JComponent {
        private final int boyut;
        private final Color renk;

        public KalpIkonu(int boyut, Color renk) {
            this.boyut = boyut;
            this.renk = renk;
            setPreferredSize(new Dimension(boyut + 2, boyut + 2));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(renk);

            double w = boyut;
            double h = boyut;
            Path2D kalp = new Path2D.Double();
            kalp.moveTo(w / 2.0, h * 0.88);
            kalp.curveTo(w * 0.1, h * 0.62, 0, h * 0.25, w * 0.27, h * 0.14);
            kalp.curveTo(w * 0.42, h * 0.08, w * 0.5, h * 0.22, w / 2.0, h * 0.30);
            kalp.curveTo(w * 0.5, h * 0.22, w * 0.58, h * 0.08, w * 0.73, h * 0.14);
            kalp.curveTo(w, h * 0.25, w * 0.9, h * 0.62, w / 2.0, h * 0.88);
            kalp.closePath();

            g2.fill(kalp);
            g2.dispose();
        }
    }

    private static class MiniYildizSeridi extends JComponent {
        private final double yildizDegeri;
        private final int boyut;

        public MiniYildizSeridi(double yildizDegeri, int boyut) {
            this.yildizDegeri = yildizDegeri;
            this.boyut = boyut;
            int cizilecekAdet = (int) Math.ceil(yildizDegeri);
            setPreferredSize(new Dimension(cizilecekAdet * (boyut + 2), boyut + 2));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double r = boyut / 2.0;
            int adet = (int) Math.ceil(yildizDegeri);

            for (int i = 0; i < adet; i++) {
                double cx = i * (boyut + 2) + r;
                double cy = r + 1;
                double doluluk = (yildizDegeri - i >= 1.0) ? 1.0 : 0.5;
                tekYildizCiz(g2, cx, cy, r, doluluk);
            }
            g2.dispose();
        }
    }

    private static class YildizPaneli extends JComponent {
        private double yildizDegeri = 0.0;
        private double hoverDegeri = 0.0;
        private final int boyut;
        private final DoubleConsumer tiklamaOlayi;

        public YildizPaneli(int boyut, DoubleConsumer tiklamaOlayi) {
            this.boyut = boyut;
            this.tiklamaOlayi = tiklamaOlayi;
            setPreferredSize(new Dimension(5 * (boyut + 5), boyut + 4));
            setMaximumSize(new Dimension(5 * (boyut + 5), boyut + 4));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setOpaque(false);

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    hoverDegeri = koordinattanYildizHesapla(e.getX());
                    repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoverDegeri = 0.0;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    double secilen = koordinattanYildizHesapla(e.getX());
                    setYildizDegeri(secilen);
                    tiklamaOlayi.accept(secilen);
                }
            });
        }

        private double koordinattanYildizHesapla(int mouseX) {
            int adim = boyut + 5;
            int yildizIndeks = mouseX / adim;
            if (yildizIndeks < 0) return 0.5;
            if (yildizIndeks >= 5) return 5.0;

            int yildizIciX = mouseX % adim;
            boolean solYariMi = yildizIciX < (boyut / 2);
            double sonuc = yildizIndeks + (solYariMi ? 0.5 : 1.0);
            return Math.max(0.5, Math.min(5.0, sonuc));
        }

        public void setYildizDegeri(double deger) {
            this.yildizDegeri = deger;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double gosterilecek = hoverDegeri > 0 ? hoverDegeri : yildizDegeri;
            double r = boyut / 2.0;

            for (int i = 0; i < 5; i++) {
                double cx = i * (boyut + 5) + r;
                double cy = r + 2;
                double fark = gosterilecek - i;
                double doluluk = (fark >= 1.0) ? 1.0 : (fark >= 0.5 ? 0.5 : 0.0);
                tekYildizCiz(g2, cx, cy, r, doluluk);
            }
            g2.dispose();
        }
    }

    // yardımcı özel bileşenler
    private JComboBox<String> koyuComboBoxOlustur(String[] ogeler) {
        JComboBox<String> cb = new JComboBox<>(ogeler);
        cb.setBackground(BG_GIRIS);
        cb.setForeground(YAZI_ANA);
        cb.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        return cb;
    }

    private static class NavButon extends JButton {
        private boolean aktif;

        public NavButon(String metin, String kod, boolean aktif) {
            super(metin);
            this.aktif = aktif;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font(FONT_ANA, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 12, 7, 12));
            guncelleRenk();
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            guncelleRenk();
            repaint();
        }

        private void guncelleRenk() {
            setForeground(aktif ? KEHRIBAR : YAZI_IKINCIL);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (aktif) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_KART_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static class ModernButon extends JButton {
        private Color normalRenk;
        private Color hoverRenk;

        public ModernButon(String metin, Color arkaPlan, Color yaziRengi) {
            super(metin);
            setRenkler(arkaPlan, yaziRengi);
            setFont(new Font(FONT_ANA, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { setBackground(hoverRenk); repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { setBackground(normalRenk); repaint(); }
            });
        }

        public void setRenkler(Color arkaPlan, Color yaziRengi) {
            this.normalRenk = arkaPlan;
            this.hoverRenk = arkaPlan.brighter();
            setForeground(yaziRengi);
            setBackground(normalRenk);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            turkceArayuzMetinleriniAyarla();
            new AnaArayuz().setVisible(true);
        });
    }
}