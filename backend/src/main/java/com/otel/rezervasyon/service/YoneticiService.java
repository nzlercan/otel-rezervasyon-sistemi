package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.AylikRaporResponse;
import com.otel.rezervasyon.dto.EkHizmetDto;
import com.otel.rezervasyon.dto.OdaDto;
import com.otel.rezervasyon.dto.OdaTipiDto;
import com.otel.rezervasyon.dto.PersonelDto;
import com.otel.rezervasyon.dto.SezonFiyatiDto;
import com.otel.rezervasyon.entity.EkHizmet;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.OdaTipi;
import com.otel.rezervasyon.entity.Personel;
import com.otel.rezervasyon.entity.SezonFiyati;
import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.exception.ResourceNotFoundException;
import com.otel.rezervasyon.repository.EkHizmetRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.OdaTipiRepository;
import com.otel.rezervasyon.repository.PersonelRepository;
import com.otel.rezervasyon.repository.SezonFiyatiRepository;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Yonetici rolune ozel oda tipi, oda, sezon fiyati, personel, ek hizmet CRUD
 * islemlerini ve aylik doluluk/gelir raporlamasini yonetir.
 */
@Service
public class YoneticiService {

    private final OdaTipiRepository odaTipiRepository;
    private final OdaRepository odaRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final PersonelRepository personelRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final JdbcTemplate jdbcTemplate;

    public YoneticiService(
            OdaTipiRepository odaTipiRepository,
            OdaRepository odaRepository,
            SezonFiyatiRepository sezonFiyatiRepository,
            PersonelRepository personelRepository,
            EkHizmetRepository ekHizmetRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.odaTipiRepository = odaTipiRepository;
        this.odaRepository = odaRepository;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
        this.personelRepository = personelRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // -------------------------------------------------------------------------
    // Oda Tipleri CRUD
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<OdaTipiDto> odaTipleriniListele() {
        return odaTipiRepository.findAll(Sort.by("id").ascending())
                .stream()
                .map(this::toOdaTipiDto)
                .toList();
    }

    @Transactional
    public OdaTipiDto odaTipiOlustur(OdaTipiDto request) {
        OdaTipi entity = new OdaTipi();
        applyOdaTipi(entity, request);
        return toOdaTipiDto(odaTipiRepository.saveAndFlush(entity));
    }

    @Transactional
    public OdaTipiDto odaTipiGuncelle(Integer id, OdaTipiDto request) {
        OdaTipi entity = findOdaTipi(id);
        applyOdaTipi(entity, request);
        return toOdaTipiDto(odaTipiRepository.saveAndFlush(entity));
    }

    @Transactional
    public void odaTipiSil(Integer id) {
        OdaTipi entity = findOdaTipi(id);
        odaTipiRepository.delete(entity);
        odaTipiRepository.flush();
    }

    // -------------------------------------------------------------------------
    // Odalar CRUD
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<OdaDto> odalariListele() {
        return odaRepository.findAll(Sort.by("odaNo").ascending())
                .stream()
                .map(this::toOdaDto)
                .toList();
    }

    @Transactional
    public OdaDto odaOlustur(OdaDto request) {
        Oda entity = new Oda();
        applyOda(entity, request, findOdaTipi(request.getOdaTipiId()));
        return toOdaDto(odaRepository.saveAndFlush(entity));
    }

    @Transactional
    public OdaDto odaGuncelle(Integer id, OdaDto request) {
        Oda entity = findOda(id);
        applyOda(entity, request, findOdaTipi(request.getOdaTipiId()));
        return toOdaDto(odaRepository.saveAndFlush(entity));
    }

    @Transactional
    public void odaSil(Integer id) {
        Oda entity = findOda(id);
        odaRepository.delete(entity);
        odaRepository.flush();
    }

    // -------------------------------------------------------------------------
    // Sezon Fiyatlari CRUD
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<SezonFiyatiDto> sezonFiyatlariniListele() {
        return sezonFiyatiRepository.findAll(Sort.by("baslangicTarihi").ascending())
                .stream()
                .map(this::toSezonFiyatiDto)
                .toList();
    }

    @Transactional
    public SezonFiyatiDto sezonFiyatiOlustur(SezonFiyatiDto request) {
        validateSezonTarihleri(request);
        SezonFiyati entity = new SezonFiyati();
        applySezonFiyati(entity, request, findOdaTipi(request.getOdaTipiId()));
        return toSezonFiyatiDto(sezonFiyatiRepository.saveAndFlush(entity));
    }

    @Transactional
    public SezonFiyatiDto sezonFiyatiGuncelle(Integer id, SezonFiyatiDto request) {
        validateSezonTarihleri(request);
        SezonFiyati entity = findSezonFiyati(id);
        applySezonFiyati(entity, request, findOdaTipi(request.getOdaTipiId()));
        return toSezonFiyatiDto(sezonFiyatiRepository.saveAndFlush(entity));
    }

    @Transactional
    public void sezonFiyatiSil(Integer id) {
        SezonFiyati entity = findSezonFiyati(id);
        sezonFiyatiRepository.delete(entity);
        sezonFiyatiRepository.flush();
    }

    // -------------------------------------------------------------------------
    // Personel CRUD
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<PersonelDto> personelListele() {
        return personelRepository.findAll(Sort.by("id").ascending())
                .stream()
                .map(this::toPersonelDto)
                .toList();
    }

    @Transactional
    public PersonelDto personelOlustur(PersonelDto request) {
        Personel entity = new Personel();
        applyPersonel(entity, request);
        return toPersonelDto(personelRepository.saveAndFlush(entity));
    }

    @Transactional
    public PersonelDto personelGuncelle(Integer id, PersonelDto request) {
        Personel entity = findPersonel(id);
        applyPersonel(entity, request);
        return toPersonelDto(personelRepository.saveAndFlush(entity));
    }

    @Transactional
    public void personelSil(Integer id) {
        Personel entity = findPersonel(id);
        personelRepository.delete(entity);
        personelRepository.flush();
    }

    // -------------------------------------------------------------------------
    // Ek Hizmetler CRUD
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<EkHizmetDto> ekHizmetleriListele() {
        return ekHizmetRepository.findAll(Sort.by("id").ascending())
                .stream()
                .map(this::toEkHizmetDto)
                .toList();
    }

    @Transactional
    public EkHizmetDto ekHizmetOlustur(EkHizmetDto request) {
        EkHizmet entity = new EkHizmet();
        applyEkHizmet(entity, request);
        return toEkHizmetDto(ekHizmetRepository.saveAndFlush(entity));
    }

    @Transactional
    public EkHizmetDto ekHizmetGuncelle(Integer id, EkHizmetDto request) {
        EkHizmet entity = findEkHizmet(id);
        applyEkHizmet(entity, request);
        return toEkHizmetDto(ekHizmetRepository.saveAndFlush(entity));
    }

    @Transactional
    public void ekHizmetSil(Integer id) {
        EkHizmet entity = findEkHizmet(id);
        ekHizmetRepository.delete(entity);
        ekHizmetRepository.flush();
    }

    // -------------------------------------------------------------------------
    // Aylik Doluluk ve Gelir Raporu (Stored Procedure)
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public AylikRaporResponse aylikRaporGetir(Integer yil, Integer ay) {
        if (yil == null || yil < 2000 || yil > 2100 || ay == null || ay < 1 || ay > 12) {
            throw new BusinessRuleException("Gecersiz yil veya ay parametresi: ay 1 ile 12 arasinda olmalidir.");
        }

        PreparedStatementSetter setter = ps -> {
            ps.setInt(1, yil);
            ps.setInt(2, ay);
        };

        RowMapper<AylikRaporResponse> mapper = (rs, rowNum) -> {
            AylikRaporResponse dto = new AylikRaporResponse();
            dto.setYil(rs.getInt("yil"));
            dto.setAy(rs.getInt("ay"));
            dto.setToplamOdaSayisi(rs.getInt("toplam_oda_sayisi"));
            dto.setAyGunSayisi(rs.getInt("ay_gun_sayisi"));
            dto.setKapasiteOdaGece(rs.getInt("kapasite_oda_gece"));
            dto.setDoluOdaGece(rs.getInt("dolu_oda_gece"));
            dto.setDolulukOraniYuzde(rs.getBigDecimal("doluluk_orani_yuzde"));
            dto.setToplamRezervasyonSayisi(rs.getInt("toplam_rezervasyon_sayisi"));
            dto.setToplamGelir(rs.getBigDecimal("toplam_gelir"));
            return dto;
        };

        List<AylikRaporResponse> sonuclar = jdbcTemplate.query(
                "CALL sp_aylik_doluluk_gelir_raporu(?, ?)",
                setter,
                mapper
        );

        if (sonuclar.isEmpty()) {
            throw new ResourceNotFoundException("Belirtilen donem icin rapor verisi olusturulamadi.");
        }
        return sonuclar.get(0);
    }

    // -------------------------------------------------------------------------
    // Yardimci Arama ve Donusum Metotlari
    // -------------------------------------------------------------------------

    private OdaTipi findOdaTipi(Integer id) {
        return odaTipiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Oda tipi bulunamadi: " + id));
    }

    private Oda findOda(Integer id) {
        return odaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadi: " + id));
    }

    private SezonFiyati findSezonFiyati(Integer id) {
        return sezonFiyatiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sezon fiyati bulunamadi: " + id));
    }

    private Personel findPersonel(Integer id) {
        return personelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Personel bulunamadi: " + id));
    }

    private EkHizmet findEkHizmet(Integer id) {
        return ekHizmetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ek hizmet bulunamadi: " + id));
    }

    private void validateSezonTarihleri(SezonFiyatiDto request) {
        if (request.getBitisTarihi().isBefore(request.getBaslangicTarihi())) {
            throw new BusinessRuleException("Sezon bitis tarihi baslangic tarihinden once olamaz.");
        }
    }

    private void applyOdaTipi(OdaTipi entity, OdaTipiDto dto) {
        entity.setTipAdi(dto.getTipAdi().trim());
        entity.setKapasite(dto.getKapasite());
        entity.setAciklama(dto.getAciklama());
        entity.setTemelFiyat(dto.getTemelFiyat());
    }

    private void applyOda(Oda entity, OdaDto dto, OdaTipi odaTipi) {
        entity.setOdaNo(dto.getOdaNo().trim());
        entity.setKat(dto.getKat());
        entity.setOdaTipi(odaTipi);
        entity.setDurum(dto.getDurum() != null ? dto.getDurum() : OdaDurum.BOS);
    }

    private void applySezonFiyati(SezonFiyati entity, SezonFiyatiDto dto, OdaTipi odaTipi) {
        entity.setOdaTipi(odaTipi);
        entity.setSezonAdi(dto.getSezonAdi().trim());
        entity.setBaslangicTarihi(dto.getBaslangicTarihi());
        entity.setBitisTarihi(dto.getBitisTarihi());
        entity.setGecelikFiyat(dto.getGecelikFiyat());
    }

    private void applyPersonel(Personel entity, PersonelDto dto) {
        entity.setAd(dto.getAd().trim());
        entity.setSoyad(dto.getSoyad().trim());
        entity.setGorev(dto.getGorev());
        entity.setTelefon(dto.getTelefon() != null ? dto.getTelefon().trim() : null);
        entity.setEposta(dto.getEposta().trim());
        entity.setIseGirisTarihi(dto.getIseGirisTarihi());
        entity.setAktif(dto.getAktif() != null ? dto.getAktif() : Boolean.TRUE);
    }

    private void applyEkHizmet(EkHizmet entity, EkHizmetDto dto) {
        entity.setHizmetAdi(dto.getHizmetAdi().trim());
        entity.setBirimFiyat(dto.getBirimFiyat());
        entity.setAciklama(dto.getAciklama());
        entity.setAktif(dto.getAktif() != null ? dto.getAktif() : Boolean.TRUE);
    }

    private OdaTipiDto toOdaTipiDto(OdaTipi entity) {
        OdaTipiDto dto = new OdaTipiDto();
        dto.setId(entity.getId());
        dto.setTipAdi(entity.getTipAdi());
        dto.setKapasite(entity.getKapasite());
        dto.setAciklama(entity.getAciklama());
        dto.setTemelFiyat(entity.getTemelFiyat());
        return dto;
    }

    private OdaDto toOdaDto(Oda entity) {
        OdaTipi odaTipi = entity.getOdaTipi();
        OdaDto dto = new OdaDto();
        dto.setId(entity.getId());
        dto.setOdaNo(entity.getOdaNo());
        dto.setKat(entity.getKat());
        dto.setOdaTipiId(odaTipi.getId());
        dto.setTipAdi(odaTipi.getTipAdi());
        dto.setKapasite(odaTipi.getKapasite());
        dto.setTemelFiyat(odaTipi.getTemelFiyat());
        dto.setDurum(entity.getDurum());
        return dto;
    }

    private SezonFiyatiDto toSezonFiyatiDto(SezonFiyati entity) {
        OdaTipi odaTipi = entity.getOdaTipi();
        SezonFiyatiDto dto = new SezonFiyatiDto();
        dto.setId(entity.getId());
        dto.setOdaTipiId(odaTipi.getId());
        dto.setTipAdi(odaTipi.getTipAdi());
        dto.setSezonAdi(entity.getSezonAdi());
        dto.setBaslangicTarihi(entity.getBaslangicTarihi());
        dto.setBitisTarihi(entity.getBitisTarihi());
        dto.setGecelikFiyat(entity.getGecelikFiyat());
        return dto;
    }

    private PersonelDto toPersonelDto(Personel entity) {
        PersonelDto dto = new PersonelDto();
        dto.setId(entity.getId());
        dto.setAd(entity.getAd());
        dto.setSoyad(entity.getSoyad());
        dto.setGorev(entity.getGorev());
        dto.setTelefon(entity.getTelefon());
        dto.setEposta(entity.getEposta());
        dto.setIseGirisTarihi(entity.getIseGirisTarihi());
        dto.setAktif(entity.getAktif());
        return dto;
    }

    private EkHizmetDto toEkHizmetDto(EkHizmet entity) {
        EkHizmetDto dto = new EkHizmetDto();
        dto.setId(entity.getId());
        dto.setHizmetAdi(entity.getHizmetAdi());
        dto.setBirimFiyat(entity.getBirimFiyat());
        dto.setAciklama(entity.getAciklama());
        dto.setAktif(entity.getAktif());
        return dto;
    }
}
