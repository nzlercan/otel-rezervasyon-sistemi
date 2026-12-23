package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.CheckInRequest;
import com.otel.rezervasyon.dto.CheckOutRequest;
import com.otel.rezervasyon.dto.CheckOutResponse;
import com.otel.rezervasyon.dto.GunlukGirisCikisDto;
import com.otel.rezervasyon.dto.KonaklamaHizmetEkleRequest;
import com.otel.rezervasyon.dto.KonaklamaHizmetResponse;
import com.otel.rezervasyon.dto.KonaklamaResponse;
import com.otel.rezervasyon.dto.OdaDurumTemizlikDto;
import com.otel.rezervasyon.dto.TemizlikKaydiCreateRequest;
import com.otel.rezervasyon.dto.TemizlikKaydiResponse;
import com.otel.rezervasyon.entity.EkHizmet;
import com.otel.rezervasyon.entity.Konaklama;
import com.otel.rezervasyon.entity.KonaklamaHizmeti;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.Odeme;
import com.otel.rezervasyon.entity.Personel;
import com.otel.rezervasyon.entity.Rezervasyon;
import com.otel.rezervasyon.entity.TemizlikKaydi;
import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.entity.enums.RezervasyonDurum;
import com.otel.rezervasyon.entity.enums.TemizlikDurum;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.exception.ResourceNotFoundException;
import com.otel.rezervasyon.repository.EkHizmetRepository;
import com.otel.rezervasyon.repository.KonaklamaHizmetiRepository;
import com.otel.rezervasyon.repository.KonaklamaRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.OdemeRepository;
import com.otel.rezervasyon.repository.PersonelRepository;
import com.otel.rezervasyon.repository.RezervasyonRepository;
import com.otel.rezervasyon.repository.TemizlikKaydiRepository;
import com.otel.rezervasyon.security.CustomUserDetails;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Resepsiyon operasyonlarini (gunluk view sorgulari, check-in, ek hizmet, temizlik ve atomik check-out) yonetir.
 */
@Service
public class ResepsiyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    private final OdemeRepository odemeRepository;
    private final OdaRepository odaRepository;
    private final PersonelRepository personelRepository;
    private final TemizlikKaydiRepository temizlikKaydiRepository;
    private final JdbcTemplate jdbcTemplate;
    private final MailService mailService;

    public ResepsiyonService(
            RezervasyonRepository rezervasyonRepository,
            KonaklamaRepository konaklamaRepository,
            EkHizmetRepository ekHizmetRepository,
            KonaklamaHizmetiRepository konaklamaHizmetiRepository,
            OdemeRepository odemeRepository,
            OdaRepository odaRepository,
            PersonelRepository personelRepository,
            TemizlikKaydiRepository temizlikKaydiRepository,
            JdbcTemplate jdbcTemplate,
            MailService mailService
    ) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.konaklamaHizmetiRepository = konaklamaHizmetiRepository;
        this.odemeRepository = odemeRepository;
        this.odaRepository = odaRepository;
        this.personelRepository = personelRepository;
        this.temizlikKaydiRepository = temizlikKaydiRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.mailService = mailService;
    }

    /**
     * vw_gunluk_giris_cikis gorunumunden bugunun beklenen giris ve cikis kayitlarini getirir.
     */
    @Transactional(readOnly = true)
    public List<GunlukGirisCikisDto> gunlukGirisCikisListele() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_gunluk_giris_cikis",
                (rs, rowNum) -> {
                    GunlukGirisCikisDto dto = new GunlukGirisCikisDto();
                    dto.setRezervasyonId(rs.getInt("rezervasyon_id"));
                    dto.setIslemTipi(rs.getString("islem_tipi"));
                    dto.setGirisTarihi(toLocalDate(rs.getDate("giris_tarihi")));
                    dto.setCikisTarihi(toLocalDate(rs.getDate("cikis_tarihi")));
                    dto.setKisiSayisi(rs.getInt("kisi_sayisi"));
                    dto.setRezervasyonDurumu(rs.getString("rezervasyon_durumu"));
                    dto.setMisafirId(rs.getInt("misafir_id"));
                    dto.setMisafirAdSoyad(rs.getString("misafir_ad_soyad"));
                    dto.setTelefon(rs.getString("telefon"));
                    dto.setEposta(rs.getString("eposta"));
                    dto.setOdaId(rs.getInt("oda_id"));
                    dto.setOdaNo(rs.getString("oda_no"));
                    dto.setKat(rs.getInt("kat"));
                    dto.setTipAdi(rs.getString("tip_adi"));
                    dto.setOdaDurumu(rs.getString("oda_durumu"));
                    dto.setKonaklamaId(rs.getObject("konaklama_id", Integer.class));
                    dto.setGercekGirisZamani(toLocalDateTime(rs.getTimestamp("gercek_giris_zamani")));
                    dto.setGercekCikisZamani(toLocalDateTime(rs.getTimestamp("gercek_cikis_zamani")));
                    return dto;
                }
        );
    }

    /**
     * vw_oda_durum_temizlik gorunumunden tum odalarin anlik durumunu ve son temizlik bilgisini getirir.
     */
    @Transactional(readOnly = true)
    public List<OdaDurumTemizlikDto> odaDurumlariListele() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_oda_durum_temizlik",
                (rs, rowNum) -> {
                    OdaDurumTemizlikDto dto = new OdaDurumTemizlikDto();
                    dto.setOdaId(rs.getInt("oda_id"));
                    dto.setOdaNo(rs.getString("oda_no"));
                    dto.setKat(rs.getInt("kat"));
                    dto.setTipAdi(rs.getString("tip_adi"));
                    dto.setKapasite(rs.getInt("kapasite"));
                    dto.setTemelFiyat(rs.getBigDecimal("temel_fiyat"));
                    dto.setOdaDurumu(rs.getString("oda_durumu"));
                    dto.setSonTemizlikTarihi(toLocalDateTime(rs.getTimestamp("son_temizlik_tarihi")));
                    dto.setSonTemizlikDurumu(rs.getString("son_temizlik_durumu"));
                    dto.setSonTemizleyenPersonel(rs.getString("son_temizleyen_personel"));
                    dto.setSonTemizlikNotu(rs.getString("son_temizlik_notu"));
                    return dto;
                }
        );
    }

    /**
     * ONAYLI bir rezervasyon icin konaklama kaydi acarak check-in islemini gerceklestirir.
     * Kayit eklendiginde veritabani tetikleyicisi ilgili odanin durumunu DOLU yapar.
     */
    @Transactional
    public KonaklamaResponse checkInYap(CustomUserDetails currentUser, CheckInRequest request) {
        Integer personelId = requirePersonelId(currentUser);

        Rezervasyon rezervasyon = rezervasyonRepository.findById(request.getRezervasyonId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Rezervasyon bulunamadi: " + request.getRezervasyonId()
                ));

        if (rezervasyon.getDurum() != RezervasyonDurum.ONAYLI) {
            throw new BusinessRuleException(
                    "Yalnizca ONAYLI durumdaki rezervasyonlar icin check-in yapilabilir."
            );
        }

        Oda oda = rezervasyon.getOda();
        if (oda.getDurum() == OdaDurum.BAKIMDA) {
            throw new BusinessRuleException("Bakimda olan bir odaya check-in yapilamaz.");
        }

        if (konaklamaRepository.findByRezervasyonId(rezervasyon.getId()).isPresent()) {
            throw new BusinessRuleException("Bu rezervasyon icin daha once check-in yapilmistir.");
        }

        Personel personel = personelRepository.findById(personelId)
                .orElseThrow(() -> new ResourceNotFoundException("Personel kaydi bulunamadi: " + personelId));

        Konaklama konaklama = new Konaklama();
        konaklama.setRezervasyon(rezervasyon);
        konaklama.setGercekGirisZamani(LocalDateTime.now());
        konaklama.setGercekCikisZamani(null);
        konaklama.setPersonel(personel);
        konaklama.setNotlar(request.getNotlar() != null ? request.getNotlar().trim() : null);

        Konaklama kaydedilen = konaklamaRepository.saveAndFlush(konaklama);
        return toKonaklamaResponse(kaydedilen);
    }

    /**
     * Aktif konaklamaya ek hizmet ekler ve islem anindaki katalog birim fiyatini dondurur.
     */
    @Transactional
    public KonaklamaHizmetResponse ekHizmetEkle(
            Integer konaklamaId,
            KonaklamaHizmetEkleRequest request
    ) {
        Konaklama konaklama = konaklamaRepository.findById(konaklamaId)
                .orElseThrow(() -> new ResourceNotFoundException("Konaklama kaydi bulunamadi: " + konaklamaId));

        if (konaklama.getGercekCikisZamani() != null) {
            throw new BusinessRuleException("Cikisi tamamlanmis konaklamaya ek hizmet eklenemez.");
        }

        EkHizmet ekHizmet = ekHizmetRepository.findById(request.getEkHizmetId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ek hizmet bulunamadi: " + request.getEkHizmetId()
                ));

        if (!Boolean.TRUE.equals(ekHizmet.getAktif())) {
            throw new BusinessRuleException("Pasif durumdaki bir ek hizmet konaklamaya eklenemez.");
        }

        if (request.getAdet() == null || request.getAdet() < 1) {
            throw new BusinessRuleException("Ek hizmet adedi en az 1 olmalidir.");
        }

        KonaklamaHizmeti kayit = new KonaklamaHizmeti();
        kayit.setKonaklama(konaklama);
        kayit.setEkHizmet(ekHizmet);
        kayit.setAdet(request.getAdet());
        kayit.setBirimFiyatAnlik(ekHizmet.getBirimFiyat());
        kayit.setTarih(LocalDateTime.now());

        KonaklamaHizmeti kaydedilen = konaklamaHizmetiRepository.saveAndFlush(kayit);

        KonaklamaHizmetResponse response = new KonaklamaHizmetResponse();
        response.setId(kaydedilen.getId());
        response.setKonaklamaId(konaklama.getId());
        response.setEkHizmetId(ekHizmet.getId());
        response.setHizmetAdi(ekHizmet.getHizmetAdi());
        response.setAdet(kaydedilen.getAdet());
        response.setBirimFiyatAnlik(kaydedilen.getBirimFiyatAnlik());
        response.setSatirToplami(
                kaydedilen.getBirimFiyatAnlik().multiply(BigDecimal.valueOf(kaydedilen.getAdet()))
        );
        response.setTarih(kaydedilen.getTarih());
        return response;
    }

    /**
     * Oda temizlik kaydi olusturur; temizlik TAMAMLANDI ise ve aktif konaklama yoksa odayi BOS durumuna alir.
     */
    @Transactional
    public TemizlikKaydiResponse temizlikKaydiOlustur(TemizlikKaydiCreateRequest request) {
        Oda oda = odaRepository.findById(request.getOdaId())
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadi: " + request.getOdaId()));

        Personel personel = personelRepository.findById(request.getPersonelId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Personel bulunamadi: " + request.getPersonelId()
                ));

        if (!Boolean.TRUE.equals(personel.getAktif())) {
            throw new BusinessRuleException("Pasif personel icin temizlik kaydi olusturulamaz.");
        }

        TemizlikDurum durum = request.getDurum() != null ? request.getDurum() : TemizlikDurum.TAMAMLANDI;

        TemizlikKaydi temizlikKaydi = new TemizlikKaydi();
        temizlikKaydi.setOda(oda);
        temizlikKaydi.setPersonel(personel);
        temizlikKaydi.setTemizlikTarihi(LocalDateTime.now());
        temizlikKaydi.setDurum(durum);
        temizlikKaydi.setNotlar(request.getNotlar() != null ? request.getNotlar().trim() : null);

        TemizlikKaydi kaydedilen = temizlikKaydiRepository.saveAndFlush(temizlikKaydi);

        if (durum == TemizlikDurum.TAMAMLANDI
                && !konaklamaRepository.existsByRezervasyonOdaIdAndGercekCikisZamaniIsNull(oda.getId())) {
            oda.setDurum(OdaDurum.BOS);
            odaRepository.saveAndFlush(oda);
        }

        TemizlikKaydiResponse response = new TemizlikKaydiResponse();
        response.setId(kaydedilen.getId());
        response.setOdaId(oda.getId());
        response.setOdaNo(oda.getOdaNo());
        response.setOdaDurumu(oda.getDurum());
        response.setPersonelId(personel.getId());
        response.setPersonelAdSoyad(personel.getAd() + " " + personel.getSoyad());
        response.setTemizlikTarihi(kaydedilen.getTemizlikTarihi());
        response.setDurum(kaydedilen.getDurum());
        response.setNotlar(kaydedilen.getNotlar());
        return response;
    }

    /**
     * sp_konaklama_tutar_hesapla ile toplam faturayi hesaplar, tek atomik transaction icinde
     * cikis zamanini ve odeme kaydini yazar; ardindan guvenli sekilde e-posta bilgilendirmesi gonderir.
     */
    @Transactional
    public CheckOutResponse checkOutYap(Integer konaklamaId, CheckOutRequest request) {
        Konaklama konaklama = konaklamaRepository.findById(konaklamaId)
                .orElseThrow(() -> new ResourceNotFoundException("Konaklama kaydi bulunamadi: " + konaklamaId));

        if (konaklama.getGercekCikisZamani() != null) {
            throw new BusinessRuleException("Bu konaklama icin check-out islemi daha once tamamlanmistir.");
        }

        KonaklamaTutarOzeti tutarOzeti = hesaplaKonaklamaTutari(konaklamaId);
        LocalDateTime cikisZamani = LocalDateTime.now();

        konaklama.setGercekCikisZamani(cikisZamani);
        konaklamaRepository.saveAndFlush(konaklama);

        BigDecimal odenenTutar = request.getTutar() != null
                ? request.getTutar()
                : tutarOzeti.toplamTutar();

        if (odenenTutar == null || odenenTutar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Odeme tutari sifirdan buyuk olmalidir.");
        }
        if (request.getTutar() != null && request.getTutar().compareTo(tutarOzeti.toplamTutar()) < 0) {
            throw new BusinessRuleException(
                    "Odenen tutar toplam fatura tutarindan (" + tutarOzeti.toplamTutar() + " TL) az olamaz."
            );
        }

        Odeme odeme = new Odeme();
        odeme.setKonaklama(konaklama);
        odeme.setTutar(odenenTutar);
        odeme.setOdemeTuru(request.getOdemeTuru());
        odeme.setOdemeTarihi(cikisZamani);
        odeme.setAciklama(
                request.getAciklama() != null && !request.getAciklama().isBlank()
                        ? request.getAciklama().trim()
                        : "Check-out tahsilati"
        );
        odemeRepository.saveAndFlush(odeme);

        Rezervasyon rezervasyon = konaklama.getRezervasyon();
        Misafir misafir = rezervasyon.getMisafir();
        Oda oda = rezervasyon.getOda();

        CheckOutResponse response = new CheckOutResponse();
        response.setKonaklamaId(konaklama.getId());
        response.setRezervasyonId(rezervasyon.getId());
        response.setOdaNo(oda.getOdaNo());
        response.setGeceSayisi(tutarOzeti.geceSayisi());
        response.setOdaTutari(tutarOzeti.odaTutari());
        response.setEkHizmetTutari(tutarOzeti.ekHizmetTutari());
        response.setToplamTutar(tutarOzeti.toplamTutar());
        response.setOdenenTutar(odenenTutar);
        response.setOdemeTuru(request.getOdemeTuru());
        response.setCikisZamani(cikisZamani);

        boolean mailGonderildi = mailService.checkOutBilgilendirmeGonder(
                misafir.getEposta(),
                misafir.getAd() + " " + misafir.getSoyad(),
                response
        );
        response.setMailGonderildi(mailGonderildi);
        return response;
    }

    private KonaklamaTutarOzeti hesaplaKonaklamaTutari(Integer konaklamaId) {
        List<KonaklamaTutarOzeti> sonuclar = jdbcTemplate.query(
                "CALL sp_konaklama_tutar_hesapla(?)",
                (PreparedStatementSetter) ps -> ps.setInt(1, konaklamaId),
                (RowMapper<KonaklamaTutarOzeti>) (rs, rowNum) -> new KonaklamaTutarOzeti(
                        rs.getInt("gece_sayisi"),
                        rs.getBigDecimal("oda_tutari"),
                        rs.getBigDecimal("ek_hizmet_tutari"),
                        rs.getBigDecimal("toplam_tutar")
                )
        );
        if (sonuclar == null || sonuclar.isEmpty()) {
            throw new ResourceNotFoundException("Konaklama fatura ozeti hesaplanamadi: " + konaklamaId);
        }
        return sonuclar.get(0);
    }

    private Integer requirePersonelId(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getPersonelId() == null) {
            throw new BusinessRuleException("Personel hesabi ile giris yapilmalidir.");
        }
        return currentUser.getPersonelId();
    }

    private KonaklamaResponse toKonaklamaResponse(Konaklama konaklama) {
        Rezervasyon rezervasyon = konaklama.getRezervasyon();
        Misafir misafir = rezervasyon.getMisafir();
        Oda oda = rezervasyon.getOda();
        Personel personel = konaklama.getPersonel();

        KonaklamaResponse response = new KonaklamaResponse();
        response.setId(konaklama.getId());
        response.setRezervasyonId(rezervasyon.getId());
        response.setMisafirId(misafir.getId());
        response.setMisafirAdSoyad(misafir.getAd() + " " + misafir.getSoyad());
        response.setOdaId(oda.getId());
        response.setOdaNo(oda.getOdaNo());
        response.setPersonelId(personel.getId());
        response.setPersonelAdSoyad(personel.getAd() + " " + personel.getSoyad());
        response.setGercekGirisZamani(konaklama.getGercekGirisZamani());
        response.setGercekCikisZamani(konaklama.getGercekCikisZamani());
        response.setNotlar(konaklama.getNotlar());
        return response;
    }

    private LocalDate toLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    private record KonaklamaTutarOzeti(
            int geceSayisi,
            BigDecimal odaTutari,
            BigDecimal ekHizmetTutari,
            BigDecimal toplamTutar
    ) {
    }
}
