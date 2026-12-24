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
import com.otel.rezervasyon.entity.enums.PersonelGorev;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.exception.ResourceNotFoundException;
import com.otel.rezervasyon.repository.EkHizmetRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.OdaTipiRepository;
import com.otel.rezervasyon.repository.PersonelRepository;
import com.otel.rezervasyon.repository.SezonFiyatiRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class YoneticiServiceTest {

    @Mock
    private OdaTipiRepository odaTipiRepository;

    @Mock
    private OdaRepository odaRepository;

    @Mock
    private SezonFiyatiRepository sezonFiyatiRepository;

    @Mock
    private PersonelRepository personelRepository;

    @Mock
    private EkHizmetRepository ekHizmetRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private YoneticiService service;

    @Test
    void shouldCreateAndListOdaTipiWithTrimmedName() {
        OdaTipiDto request = new OdaTipiDto();
        request.setTipAdi("  Kral Dairesi  ");
        request.setKapasite(4);
        request.setAciklama("Panoramik manzara");
        request.setTemelFiyat(new BigDecimal("6500.00"));

        when(odaTipiRepository.saveAndFlush(any(OdaTipi.class))).thenAnswer(invocation -> {
            OdaTipi saved = invocation.getArgument(0);
            saved.setId(5);
            return saved;
        });

        OdaTipiDto created = service.odaTipiOlustur(request);
        assertEquals(5, created.getId());
        assertEquals("Kral Dairesi", created.getTipAdi());
        assertEquals(4, created.getKapasite());
        assertEquals(new BigDecimal("6500.00"), created.getTemelFiyat());

        OdaTipi existing = buildOdaTipi(1, "Standart", 2, "2200.00");
        when(odaTipiRepository.findAll(Sort.by("id").ascending())).thenReturn(List.of(existing));

        List<OdaTipiDto> list = service.odaTipleriniListele();
        assertEquals(1, list.size());
        assertEquals("Standart", list.get(0).getTipAdi());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingOrDeletingMissingOdaTipi() {
        OdaTipiDto request = new OdaTipiDto();
        request.setTipAdi("Deluxe");
        request.setKapasite(3);
        request.setTemelFiyat(new BigDecimal("3500.00"));

        when(odaTipiRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.odaTipiGuncelle(99, request));
        assertThrows(ResourceNotFoundException.class, () -> service.odaTipiSil(99));
        verify(odaTipiRepository, never()).saveAndFlush(any());
        verify(odaTipiRepository, never()).delete(any());
    }

    @Test
    void shouldCreateOdaWithDefaultStatusBosWhenDurumIsNull() {
        OdaTipi odaTipi = buildOdaTipi(2, "Deluxe", 3, "3500.00");
        OdaDto request = new OdaDto();
        request.setOdaNo("  501  ");
        request.setKat(5);
        request.setOdaTipiId(2);
        request.setDurum(null);

        when(odaTipiRepository.findById(2)).thenReturn(Optional.of(odaTipi));
        when(odaRepository.saveAndFlush(any(Oda.class))).thenAnswer(invocation -> {
            Oda saved = invocation.getArgument(0);
            saved.setId(25);
            return saved;
        });

        OdaDto response = service.odaOlustur(request);

        assertEquals(25, response.getId());
        assertEquals("501", response.getOdaNo());
        assertEquals(5, response.getKat());
        assertEquals(2, response.getOdaTipiId());
        assertEquals("Deluxe", response.getTipAdi());
        assertEquals(3, response.getKapasite());
        assertEquals(new BigDecimal("3500.00"), response.getTemelFiyat());
        assertEquals(OdaDurum.BOS, response.getDurum());
    }

    @Test
    void shouldUpdateAndDeleteOdaSuccessfully() {
        OdaTipi tip = buildOdaTipi(1, "Standart", 2, "2200.00");
        Oda existing = new Oda();
        existing.setId(10);
        existing.setOdaNo("101");
        existing.setKat(1);
        existing.setOdaTipi(tip);
        existing.setDurum(OdaDurum.BOS);

        OdaDto updateRequest = new OdaDto();
        updateRequest.setOdaNo(" 101A ");
        updateRequest.setKat(1);
        updateRequest.setOdaTipiId(1);
        updateRequest.setDurum(OdaDurum.BAKIMDA);

        when(odaRepository.findById(10)).thenReturn(Optional.of(existing));
        when(odaTipiRepository.findById(1)).thenReturn(Optional.of(tip));
        when(odaRepository.saveAndFlush(existing)).thenReturn(existing);

        OdaDto updated = service.odaGuncelle(10, updateRequest);
        assertEquals("101A", updated.getOdaNo());
        assertEquals(OdaDurum.BAKIMDA, updated.getDurum());

        service.odaSil(10);
        verify(odaRepository).delete(existing);
        verify(odaRepository).flush();
    }

    @Test
    void shouldRejectSezonFiyatiWhenEndDateIsBeforeStartDate() {
        SezonFiyatiDto request = new SezonFiyatiDto();
        request.setOdaTipiId(1);
        request.setSezonAdi("Yaz Sezonu");
        request.setBaslangicTarihi(LocalDate.of(2026, 8, 31));
        request.setBitisTarihi(LocalDate.of(2026, 8, 1));
        request.setGecelikFiyat(new BigDecimal("4200.00"));

        assertThrows(BusinessRuleException.class, () -> service.sezonFiyatiOlustur(request));
        assertThrows(BusinessRuleException.class, () -> service.sezonFiyatiGuncelle(1, request));
        verify(sezonFiyatiRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldCreateSezonFiyatiSuccessfully() {
        OdaTipi tip = buildOdaTipi(1, "Standart", 2, "2200.00");
        SezonFiyatiDto request = new SezonFiyatiDto();
        request.setOdaTipiId(1);
        request.setSezonAdi("  Yuksek Sezon  ");
        request.setBaslangicTarihi(LocalDate.of(2026, 6, 1));
        request.setBitisTarihi(LocalDate.of(2026, 8, 31));
        request.setGecelikFiyat(new BigDecimal("3900.00"));

        when(odaTipiRepository.findById(1)).thenReturn(Optional.of(tip));
        when(sezonFiyatiRepository.saveAndFlush(any(SezonFiyati.class))).thenAnswer(invocation -> {
            SezonFiyati saved = invocation.getArgument(0);
            saved.setId(12);
            return saved;
        });

        SezonFiyatiDto response = service.sezonFiyatiOlustur(request);

        assertEquals(12, response.getId());
        assertEquals(1, response.getOdaTipiId());
        assertEquals("Standart", response.getTipAdi());
        assertEquals("Yuksek Sezon", response.getSezonAdi());
        assertEquals(new BigDecimal("3900.00"), response.getGecelikFiyat());
    }

    @Test
    void shouldCreatePersonelWithDefaultAktifTrueAndTrimmedFields() {
        PersonelDto request = new PersonelDto();
        request.setAd("  Ali  ");
        request.setSoyad("  Yildiz  ");
        request.setGorev(PersonelGorev.RESEPSIYON);
        request.setTelefon(" 05321112233 ");
        request.setEposta(" ali.yildiz@otel.local ");
        request.setIseGirisTarihi(LocalDate.of(2026, 1, 15));
        request.setAktif(null);

        when(personelRepository.saveAndFlush(any(Personel.class))).thenAnswer(invocation -> {
            Personel saved = invocation.getArgument(0);
            saved.setId(9);
            return saved;
        });

        PersonelDto response = service.personelOlustur(request);

        assertEquals(9, response.getId());
        assertEquals("Ali", response.getAd());
        assertEquals("Yildiz", response.getSoyad());
        assertEquals(PersonelGorev.RESEPSIYON, response.getGorev());
        assertEquals("05321112233", response.getTelefon());
        assertEquals("ali.yildiz@otel.local", response.getEposta());
        assertTrue(response.getAktif());
    }

    @Test
    void shouldUpdateAndDeleteEkHizmet() {
        EkHizmet existing = new EkHizmet();
        existing.setId(3);
        existing.setHizmetAdi("Otopark");
        existing.setBirimFiyat(new BigDecimal("200.00"));
        existing.setAktif(true);

        EkHizmetDto updateRequest = new EkHizmetDto();
        updateRequest.setHizmetAdi("  VIP Vale Otopark  ");
        updateRequest.setBirimFiyat(new BigDecimal("300.00"));
        updateRequest.setAciklama("Kapali otopark");
        updateRequest.setAktif(false);

        when(ekHizmetRepository.findById(3)).thenReturn(Optional.of(existing));
        when(ekHizmetRepository.saveAndFlush(existing)).thenReturn(existing);

        EkHizmetDto updated = service.ekHizmetGuncelle(3, updateRequest);
        assertEquals("VIP Vale Otopark", updated.getHizmetAdi());
        assertEquals(new BigDecimal("300.00"), updated.getBirimFiyat());
        assertEquals(Boolean.FALSE, updated.getAktif());

        service.ekHizmetSil(3);
        verify(ekHizmetRepository).delete(existing);
        verify(ekHizmetRepository).flush();

        when(ekHizmetRepository.findById(404)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.ekHizmetSil(404));
    }

    @Test
    void shouldRejectInvalidYearOrMonthForAylikRapor() {
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(null, 12));
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(1999, 12));
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(2101, 12));
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(2026, null));
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(2026, 0));
        assertThrows(BusinessRuleException.class, () -> service.aylikRaporGetir(2026, 13));
        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldReturnAylikRaporFromStoredProcedure() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);
        when(rs.getInt("yil")).thenReturn(2026);
        when(rs.getInt("ay")).thenReturn(12);
        when(rs.getInt("toplam_oda_sayisi")).thenReturn(24);
        when(rs.getInt("ay_gun_sayisi")).thenReturn(31);
        when(rs.getInt("kapasite_oda_gece")).thenReturn(744);
        when(rs.getInt("dolu_oda_gece")).thenReturn(186);
        when(rs.getBigDecimal("doluluk_orani_yuzde")).thenReturn(new BigDecimal("25.00"));
        when(rs.getInt("toplam_rezervasyon_sayisi")).thenReturn(54);
        when(rs.getBigDecimal("toplam_gelir")).thenReturn(new BigDecimal("412500.00"));

        when(jdbcTemplate.query(
                eq("CALL sp_aylik_doluluk_gelir_raporu(?, ?)"),
                any(PreparedStatementSetter.class),
                any(RowMapper.class)
        )).thenAnswer(invocation -> {
            PreparedStatementSetter setter = invocation.getArgument(1);
            RowMapper<AylikRaporResponse> mapper = invocation.getArgument(2);
            setter.setValues(ps);
            return List.of(mapper.mapRow(rs, 0));
        });

        AylikRaporResponse response = service.aylikRaporGetir(2026, 12);

        verify(ps).setInt(1, 2026);
        verify(ps).setInt(2, 12);
        assertNotNull(response);
        assertEquals(2026, response.getYil());
        assertEquals(12, response.getAy());
        assertEquals(24, response.getToplamOdaSayisi());
        assertEquals(31, response.getAyGunSayisi());
        assertEquals(744, response.getKapasiteOdaGece());
        assertEquals(186, response.getDoluOdaGece());
        assertEquals(new BigDecimal("25.00"), response.getDolulukOraniYuzde());
        assertEquals(54, response.getToplamRezervasyonSayisi());
        assertEquals(new BigDecimal("412500.00"), response.getToplamGelir());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldThrowNotFoundWhenAylikRaporReturnsEmptyResult() {
        when(jdbcTemplate.query(
                eq("CALL sp_aylik_doluluk_gelir_raporu(?, ?)"),
                any(PreparedStatementSetter.class),
                any(RowMapper.class)
        )).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> service.aylikRaporGetir(2026, 12));
    }

    private OdaTipi buildOdaTipi(Integer id, String tipAdi, int kapasite, String temelFiyat) {
        OdaTipi tip = new OdaTipi();
        tip.setId(id);
        tip.setTipAdi(tipAdi);
        tip.setKapasite(kapasite);
        tip.setTemelFiyat(new BigDecimal(temelFiyat));
        return tip;
    }
}
