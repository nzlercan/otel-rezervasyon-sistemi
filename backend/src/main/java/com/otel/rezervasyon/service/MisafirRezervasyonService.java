package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.OdaDto;
import com.otel.rezervasyon.dto.RezervasyonCreateRequest;
import com.otel.rezervasyon.dto.RezervasyonResponse;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.OdaTipi;
import com.otel.rezervasyon.entity.Rezervasyon;
import com.otel.rezervasyon.entity.SezonFiyati;
import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.entity.enums.RezervasyonDurum;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.exception.ResourceNotFoundException;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.RezervasyonRepository;
import com.otel.rezervasyon.repository.SezonFiyatiRepository;
import com.otel.rezervasyon.security.CustomUserDetails;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;

/**
 * Misafir rolune yonelik bos oda arama, rezervasyon olusturma, listeleme ve iptal is mantigini yonetir.
 */
@Service
public class MisafirRezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final MisafirRepository misafirRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final JdbcTemplate jdbcTemplate;
    private final MailService mailService;

    public MisafirRezervasyonService(
            RezervasyonRepository rezervasyonRepository,
            OdaRepository odaRepository,
            MisafirRepository misafirRepository,
            SezonFiyatiRepository sezonFiyatiRepository,
            JdbcTemplate jdbcTemplate,
            MailService mailService
    ) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.misafirRepository = misafirRepository;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.mailService = mailService;
    }

    /**
     * Verilen tarih araliginda ve opsiyonel oda tipinde musait odalari sp_bos_odalar sakli yordamiyla arar.
     */
    @Transactional(readOnly = true)
    public List<OdaDto> bosOdalariAra(LocalDate girisTarihi, LocalDate cikisTarihi, Integer odaTipiId) {
        validateTarihAraligi(girisTarihi, cikisTarihi);

        return jdbcTemplate.query(
                "CALL sp_bos_odalar(?, ?, ?)",
                ps -> {
                    ps.setDate(1, Date.valueOf(girisTarihi));
                    ps.setDate(2, Date.valueOf(cikisTarihi));
                    if (odaTipiId == null) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, odaTipiId);
                    }
                },
                (rs, rowNum) -> {
                    OdaDto dto = new OdaDto();
                    dto.setId(rs.getInt("oda_id"));
                    dto.setOdaNo(rs.getString("oda_no"));
                    dto.setKat(rs.getInt("kat"));
                    dto.setOdaTipiId(rs.getInt("oda_tipi_id"));
                    dto.setTipAdi(rs.getString("tip_adi"));
                    dto.setKapasite(rs.getInt("kapasite"));
                    dto.setTemelFiyat(rs.getBigDecimal("temel_fiyat"));
                    dto.setDurum(OdaDurum.valueOf(rs.getString("durum")));
                    return dto;
                }
        );
    }

    /**
     * Oturum acan misafir icin tarih, kapasite ve oda durumu dogrulamalarini yaparak rezervasyon olusturur.
     * Veritabani cakisma tetikleyicisinin (SQLSTATE 45000) aninda yakalanabilmesi icin saveAndFlush kullanir.
     */
    @Transactional
    public RezervasyonResponse rezervasyonOlustur(
            CustomUserDetails currentUser,
            RezervasyonCreateRequest request
    ) {
        Integer misafirId = requireMisafirId(currentUser);
        validateTarihAraligi(request.getGirisTarihi(), request.getCikisTarihi());

        if (request.getKisiSayisi() == null || request.getKisiSayisi() < 1) {
            throw new BusinessRuleException("Kisi sayisi en az 1 olmalidir.");
        }

        Misafir misafir = misafirRepository.findById(misafirId)
                .orElseThrow(() -> new ResourceNotFoundException("Misafir kaydi bulunamadi."));

        Oda oda = odaRepository.findById(request.getOdaId())
                .orElseThrow(() -> new ResourceNotFoundException("Secilen oda bulunamadi."));

        if (oda.getDurum() == OdaDurum.BAKIMDA) {
            throw new BusinessRuleException("Bakimda olan bir oda icin rezervasyon olusturulamaz.");
        }

        OdaTipi odaTipi = oda.getOdaTipi();
        if (request.getKisiSayisi() > odaTipi.getKapasite()) {
            throw new BusinessRuleException(
                    "Kisi sayisi secilen odanin kapasitesini (" + odaTipi.getKapasite() + ") asamaz."
            );
        }

        BigDecimal toplamTahminiTutar = hesaplaToplamTahminiTutar(
                odaTipi,
                request.getGirisTarihi(),
                request.getCikisTarihi()
        );

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        rezervasyon.setGirisTarihi(request.getGirisTarihi());
        rezervasyon.setCikisTarihi(request.getCikisTarihi());
        rezervasyon.setKisiSayisi(request.getKisiSayisi());
        rezervasyon.setDurum(RezervasyonDurum.ONAYLI);
        rezervasyon.setToplamTahminiTutar(toplamTahminiTutar);

        Rezervasyon kaydedilen = rezervasyonRepository.saveAndFlush(rezervasyon);
        if (mailService != null) {
            mailService.rezervasyonOnayGonder(
                    misafir.getEposta(),
                    misafir.getAd() + " " + misafir.getSoyad(),
                    oda.getOdaNo(),
                    kaydedilen.getGirisTarihi(),
                    kaydedilen.getCikisTarihi(),
                    kaydedilen.getToplamTahminiTutar()
            );
        }
        return toRezervasyonResponse(kaydedilen);
    }

    /**
     * Oturum acan misafirin kendi rezervasyonlarini giris tarihine gore azalan sirada listeler.
     */
    @Transactional(readOnly = true)
    public List<RezervasyonResponse> kendiRezervasyonlarim(CustomUserDetails currentUser) {
        Integer misafirId = requireMisafirId(currentUser);
        return rezervasyonRepository.findByMisafirIdOrderByGirisTarihiDesc(misafirId)
                .stream()
                .map(this::toRezervasyonResponse)
                .toList();
    }

    /**
     * Oturum acan misafirin kendisine ait aktif (BEKLEMEDE veya ONAYLI) rezervasyonunu iptal eder.
     */
    @Transactional
    public RezervasyonResponse rezervasyonIptalEt(CustomUserDetails currentUser, Integer rezervasyonId) {
        Integer misafirId = requireMisafirId(currentUser);

        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyon bulunamadi: " + rezervasyonId));

        if (!rezervasyon.getMisafir().getId().equals(misafirId)) {
            throw new BusinessRuleException("Yalnizca kendi rezervasyonunuzu iptal edebilirsiniz.");
        }

        if (rezervasyon.getDurum() == RezervasyonDurum.IPTAL) {
            throw new BusinessRuleException("Bu rezervasyon zaten iptal edilmistir.");
        }

        if (rezervasyon.getDurum() != RezervasyonDurum.BEKLEMEDE
                && rezervasyon.getDurum() != RezervasyonDurum.ONAYLI) {
            throw new BusinessRuleException("Tamamlanmis rezervasyonlar iptal edilemez.");
        }

        rezervasyon.setDurum(RezervasyonDurum.IPTAL);
        Rezervasyon guncellenen = rezervasyonRepository.saveAndFlush(rezervasyon);
        return toRezervasyonResponse(guncellenen);
    }

    private Integer requireMisafirId(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getMisafirId() == null) {
            throw new BusinessRuleException("Misafir hesabi ile giris yapilmalidir.");
        }
        return currentUser.getMisafirId();
    }

    private void validateTarihAraligi(LocalDate girisTarihi, LocalDate cikisTarihi) {
        if (girisTarihi == null || cikisTarihi == null || !cikisTarihi.isAfter(girisTarihi)) {
            throw new BusinessRuleException("Cikis tarihi giris tarihinden sonra olmalidir.");
        }
    }

    private BigDecimal hesaplaToplamTahminiTutar(
            OdaTipi odaTipi,
            LocalDate girisTarihi,
            LocalDate cikisTarihi
    ) {
        List<SezonFiyati> sezonFiyatlari =
                sezonFiyatiRepository.findByOdaTipiIdOrderByBaslangicTarihiAsc(odaTipi.getId());

        BigDecimal toplam = BigDecimal.ZERO;
        for (LocalDate tarih = girisTarihi; tarih.isBefore(cikisTarihi); tarih = tarih.plusDays(1)) {
            BigDecimal geceFiyati = gecelikFiyatiBul(sezonFiyatlari, tarih, odaTipi.getTemelFiyat());
            toplam = toplam.add(geceFiyati);
        }
        return toplam.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal gecelikFiyatiBul(
            List<SezonFiyati> sezonFiyatlari,
            LocalDate tarih,
            BigDecimal temelFiyat
    ) {
        SezonFiyati eslesen = null;
        for (SezonFiyati sf : sezonFiyatlari) {
            boolean aralikta = !tarih.isBefore(sf.getBaslangicTarihi())
                    && !tarih.isAfter(sf.getBitisTarihi());
            if (!aralikta) {
                continue;
            }
            if (eslesen == null) {
                eslesen = sf;
            } else {
                Integer mevcutId = eslesen.getId();
                Integer yeniId = sf.getId();
                if (yeniId != null && (mevcutId == null || yeniId > mevcutId)) {
                    eslesen = sf;
                }
            }
        }
        return eslesen != null ? eslesen.getGecelikFiyat() : temelFiyat;
    }

    private RezervasyonResponse toRezervasyonResponse(Rezervasyon rezervasyon) {
        Misafir misafir = rezervasyon.getMisafir();
        Oda oda = rezervasyon.getOda();
        OdaTipi odaTipi = oda.getOdaTipi();

        RezervasyonResponse response = new RezervasyonResponse();
        response.setId(rezervasyon.getId());
        response.setMisafirId(misafir.getId());
        response.setMisafirAdSoyad(misafir.getAd() + " " + misafir.getSoyad());
        response.setOdaId(oda.getId());
        response.setOdaNo(oda.getOdaNo());
        response.setOdaTipi(odaTipi.getTipAdi());
        response.setGirisTarihi(rezervasyon.getGirisTarihi());
        response.setCikisTarihi(rezervasyon.getCikisTarihi());
        response.setKisiSayisi(rezervasyon.getKisiSayisi());
        response.setDurum(rezervasyon.getDurum());
        response.setToplamTahminiTutar(rezervasyon.getToplamTahminiTutar());
        response.setOlusturmaTarihi(rezervasyon.getOlusturmaTarihi());
        return response;
    }
}
