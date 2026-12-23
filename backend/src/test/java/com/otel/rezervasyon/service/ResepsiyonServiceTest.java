package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.CheckInRequest;
import com.otel.rezervasyon.dto.CheckOutRequest;
import com.otel.rezervasyon.dto.CheckOutResponse;
import com.otel.rezervasyon.dto.KonaklamaHizmetEkleRequest;
import com.otel.rezervasyon.dto.KonaklamaHizmetResponse;
import com.otel.rezervasyon.dto.KonaklamaResponse;
import com.otel.rezervasyon.dto.TemizlikKaydiCreateRequest;
import com.otel.rezervasyon.dto.TemizlikKaydiResponse;
import com.otel.rezervasyon.entity.EkHizmet;
import com.otel.rezervasyon.entity.Konaklama;
import com.otel.rezervasyon.entity.KonaklamaHizmeti;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.OdaTipi;
import com.otel.rezervasyon.entity.Odeme;
import com.otel.rezervasyon.entity.Personel;
import com.otel.rezervasyon.entity.Rezervasyon;
import com.otel.rezervasyon.entity.TemizlikKaydi;
import com.otel.rezervasyon.entity.enums.KullaniciRol;
import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.entity.enums.OdemeTuru;
import com.otel.rezervasyon.entity.enums.PersonelGorev;
import com.otel.rezervasyon.entity.enums.RezervasyonDurum;
import com.otel.rezervasyon.entity.enums.TemizlikDurum;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.repository.EkHizmetRepository;
import com.otel.rezervasyon.repository.KonaklamaHizmetiRepository;
import com.otel.rezervasyon.repository.KonaklamaRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.OdemeRepository;
import com.otel.rezervasyon.repository.PersonelRepository;
import com.otel.rezervasyon.repository.RezervasyonRepository;
import com.otel.rezervasyon.repository.TemizlikKaydiRepository;
import com.otel.rezervasyon.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
class ResepsiyonServiceTest {

    @Mock
    private RezervasyonRepository rezervasyonRepository;

    @Mock
    private KonaklamaRepository konaklamaRepository;

    @Mock
    private EkHizmetRepository ekHizmetRepository;

    @Mock
    private KonaklamaHizmetiRepository konaklamaHizmetiRepository;

    @Mock
    private OdemeRepository odemeRepository;

    @Mock
    private OdaRepository odaRepository;

    @Mock
    private PersonelRepository personelRepository;

    @Mock
    private TemizlikKaydiRepository temizlikKaydiRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private MailService mailService;

    @InjectMocks
    private ResepsiyonService service;

    @Test
    void shouldRejectCheckInForCancelledOrCompletedReservation() {
        CustomUserDetails staff = receptionUser(2);
        Rezervasyon cancelled = buildRezervasyon(10, RezervasyonDurum.IPTAL, OdaDurum.BOS);
        Rezervasyon completed = buildRezervasyon(11, RezervasyonDurum.TAMAMLANDI, OdaDurum.BOS);

        CheckInRequest req1 = new CheckInRequest();
        req1.setRezervasyonId(10);
        CheckInRequest req2 = new CheckInRequest();
        req2.setRezervasyonId(11);

        when(rezervasyonRepository.findById(10)).thenReturn(Optional.of(cancelled));
        when(rezervasyonRepository.findById(11)).thenReturn(Optional.of(completed));

        assertThrows(BusinessRuleException.class, () -> service.checkInYap(staff, req1));
        assertThrows(BusinessRuleException.class, () -> service.checkInYap(staff, req2));
        verify(konaklamaRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldRejectCheckInWhenKonaklamaAlreadyExists() {
        CustomUserDetails staff = receptionUser(2);
        Rezervasyon rezervasyon = buildRezervasyon(12, RezervasyonDurum.ONAYLI, OdaDurum.BOS);

        CheckInRequest request = new CheckInRequest();
        request.setRezervasyonId(12);

        when(rezervasyonRepository.findById(12)).thenReturn(Optional.of(rezervasyon));
        when(konaklamaRepository.findByRezervasyonId(12)).thenReturn(Optional.of(new Konaklama()));

        assertThrows(BusinessRuleException.class, () -> service.checkInYap(staff, request));
        verify(konaklamaRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldCreateCheckInForApprovedReservation() {
        CustomUserDetails staff = receptionUser(2);
        Rezervasyon rezervasyon = buildRezervasyon(15, RezervasyonDurum.ONAYLI, OdaDurum.BOS);
        Personel personel = buildPersonel(2, "Mehmet", "Demir", PersonelGorev.RESEPSIYON);

        CheckInRequest request = new CheckInRequest();
        request.setRezervasyonId(15);
        request.setNotlar("  Erken giris talebi  ");

        when(rezervasyonRepository.findById(15)).thenReturn(Optional.of(rezervasyon));
        when(konaklamaRepository.findByRezervasyonId(15)).thenReturn(Optional.empty());
        when(personelRepository.findById(2)).thenReturn(Optional.of(personel));
        when(konaklamaRepository.saveAndFlush(any(Konaklama.class))).thenAnswer(invocation -> {
            Konaklama saved = invocation.getArgument(0);
            saved.setId(90);
            return saved;
        });

        KonaklamaResponse response = service.checkInYap(staff, request);

        assertNotNull(response);
        assertEquals(90, response.getId());
        assertEquals(15, response.getRezervasyonId());
        assertEquals("101", response.getOdaNo());
        assertEquals("Erken giris talebi", response.getNotlar());
        verify(konaklamaRepository).saveAndFlush(any(Konaklama.class));
    }

    @Test
    void shouldFreezeCatalogPriceIntoBirimFiyatAnlikWhenAddingExtraService() {
        Konaklama konaklama = buildActiveKonaklama(30, RezervasyonDurum.ONAYLI);
        EkHizmet kahvalti = new EkHizmet();
        kahvalti.setId(1);
        kahvalti.setHizmetAdi("Acik Bufe Kahvalti");
        kahvalti.setBirimFiyat(new BigDecimal("350.00"));
        kahvalti.setAktif(true);

        KonaklamaHizmetEkleRequest request = new KonaklamaHizmetEkleRequest();
        request.setEkHizmetId(1);
        request.setAdet(2);

        when(konaklamaRepository.findById(30)).thenReturn(Optional.of(konaklama));
        when(ekHizmetRepository.findById(1)).thenReturn(Optional.of(kahvalti));
        when(konaklamaHizmetiRepository.saveAndFlush(any(KonaklamaHizmeti.class))).thenAnswer(invocation -> {
            KonaklamaHizmeti saved = invocation.getArgument(0);
            saved.setId(501);
            return saved;
        });

        KonaklamaHizmetResponse response = service.ekHizmetEkle(30, request);

        ArgumentCaptor<KonaklamaHizmeti> captor = ArgumentCaptor.forClass(KonaklamaHizmeti.class);
        verify(konaklamaHizmetiRepository).saveAndFlush(captor.capture());
        assertEquals(new BigDecimal("350.00"), captor.getValue().getBirimFiyatAnlik());
        assertEquals(new BigDecimal("700.00"), response.getSatirToplami());
    }

    @Test
    void shouldSetRoomStatusToBosWhenCleaningCompletedAndNoActiveStay() {
        OdaTipi tip = new OdaTipi();
        tip.setId(1);
        tip.setTipAdi("Standart");

        Oda oda = new Oda();
        oda.setId(21);
        oda.setOdaNo("403");
        oda.setOdaTipi(tip);
        oda.setDurum(OdaDurum.TEMIZLIKTE);

        Personel katGorevlisi = buildPersonel(5, "Fatma", "Yilmaz", PersonelGorev.KAT_GOREVLISI);

        TemizlikKaydiCreateRequest request = new TemizlikKaydiCreateRequest();
        request.setOdaId(21);
        request.setPersonelId(5);
        request.setDurum(TemizlikDurum.TAMAMLANDI);
        request.setNotlar("Oda hazir");

        when(odaRepository.findById(21)).thenReturn(Optional.of(oda));
        when(personelRepository.findById(5)).thenReturn(Optional.of(katGorevlisi));
        when(temizlikKaydiRepository.saveAndFlush(any(TemizlikKaydi.class))).thenAnswer(invocation -> {
            TemizlikKaydi saved = invocation.getArgument(0);
            saved.setId(88);
            return saved;
        });
        when(konaklamaRepository.existsByRezervasyonOdaIdAndGercekCikisZamaniIsNull(21)).thenReturn(false);

        TemizlikKaydiResponse response = service.temizlikKaydiOlustur(request);

        assertEquals(OdaDurum.BOS, oda.getDurum());
        assertEquals(OdaDurum.BOS, response.getOdaDurumu());
        verify(odaRepository).saveAndFlush(oda);
    }

    @Test
    void shouldCompleteCheckOutRecordPaymentAndSendEmail() throws Exception {
        Konaklama konaklama = buildActiveKonaklama(40, RezervasyonDurum.ONAYLI);
        CheckOutRequest request = new CheckOutRequest();
        request.setOdemeTuru(OdemeTuru.KART);
        request.setAciklama("Resepsiyon kart tahsilati");

        when(konaklamaRepository.findById(40)).thenReturn(Optional.of(konaklama));
        stubStoredProcedureResult(3, "6600.00", "700.00", "7300.00");
        when(konaklamaRepository.saveAndFlush(any(Konaklama.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(odemeRepository.saveAndFlush(any(Odeme.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mailService.checkOutBilgilendirmeGonder(eq("zeynep.kaya@mail.local"), eq("Zeynep Kaya"), any()))
                .thenReturn(true);

        CheckOutResponse response = service.checkOutYap(40, request);

        assertNotNull(response);
        assertEquals(40, response.getKonaklamaId());
        assertEquals(3, response.getGeceSayisi());
        assertEquals(new BigDecimal("7300.00"), response.getToplamTutar());
        assertEquals(new BigDecimal("7300.00"), response.getOdenenTutar());
        assertTrue(response.isMailGonderildi());
        assertNotNull(konaklama.getGercekCikisZamani());
        verify(odemeRepository).saveAndFlush(any(Odeme.class));
        verify(mailService).checkOutBilgilendirmeGonder(eq("zeynep.kaya@mail.local"), eq("Zeynep Kaya"), any());
    }

    @Test
    void shouldPropagateExceptionWhenPaymentFailsDuringCheckOutAndNotSendMail() throws Exception {
        Konaklama konaklama = buildActiveKonaklama(41, RezervasyonDurum.ONAYLI);
        CheckOutRequest request = new CheckOutRequest();
        request.setOdemeTuru(OdemeTuru.NAKIT);

        when(konaklamaRepository.findById(41)).thenReturn(Optional.of(konaklama));
        stubStoredProcedureResult(2, "4400.00", "0.00", "4400.00");
        when(konaklamaRepository.saveAndFlush(any(Konaklama.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(odemeRepository.saveAndFlush(any(Odeme.class)))
                .thenThrow(new DataIntegrityViolationException("chk_odeme_tutar ihlali"));

        assertThrows(DataIntegrityViolationException.class, () -> service.checkOutYap(41, request));
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldStillSucceedCheckOutWhenMailServerIsUnavailable() throws Exception {
        Konaklama konaklama = buildActiveKonaklama(42, RezervasyonDurum.ONAYLI);
        CheckOutRequest request = new CheckOutRequest();
        request.setOdemeTuru(OdemeTuru.NAKIT);

        when(konaklamaRepository.findById(42)).thenReturn(Optional.of(konaklama));
        stubStoredProcedureResult(1, "2200.00", "0.00", "2200.00");
        when(konaklamaRepository.saveAndFlush(any(Konaklama.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(odemeRepository.saveAndFlush(any(Odeme.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mailService.checkOutBilgilendirmeGonder(any(), any(), any())).thenReturn(false);

        CheckOutResponse response = service.checkOutYap(42, request);

        assertFalse(response.isMailGonderildi());
        assertEquals(new BigDecimal("2200.00"), response.getOdenenTutar());
    }

    @SuppressWarnings("unchecked")
    private void stubStoredProcedureResult(
            int geceSayisi,
            String odaTutari,
            String ekHizmetTutari,
            String toplamTutar
    ) throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getInt("gece_sayisi")).thenReturn(geceSayisi);
        when(rs.getBigDecimal("oda_tutari")).thenReturn(new BigDecimal(odaTutari));
        when(rs.getBigDecimal("ek_hizmet_tutari")).thenReturn(new BigDecimal(ekHizmetTutari));
        when(rs.getBigDecimal("toplam_tutar")).thenReturn(new BigDecimal(toplamTutar));

        when(jdbcTemplate.query(
                eq("CALL sp_konaklama_tutar_hesapla(?)"),
                any(PreparedStatementSetter.class),
                any(RowMapper.class)
        )).thenAnswer(invocation -> {
            RowMapper<Object> mapper = invocation.getArgument(2);
            return List.of(mapper.mapRow(rs, 0));
        });
    }

    private CustomUserDetails receptionUser(Integer personelId) {
        return new CustomUserDetails(
                2,
                "resepsiyon1",
                "hash",
                KullaniciRol.RESEPSIYON,
                null,
                personelId,
                true
        );
    }

    private Personel buildPersonel(Integer id, String ad, String soyad, PersonelGorev gorev) {
        Personel personel = new Personel();
        personel.setId(id);
        personel.setAd(ad);
        personel.setSoyad(soyad);
        personel.setGorev(gorev);
        personel.setAktif(true);
        return personel;
    }

    private Rezervasyon buildRezervasyon(Integer id, RezervasyonDurum durum, OdaDurum odaDurum) {
        Misafir misafir = new Misafir();
        misafir.setId(1);
        misafir.setAd("Zeynep");
        misafir.setSoyad("Kaya");
        misafir.setEposta("zeynep.kaya@mail.local");

        OdaTipi tip = new OdaTipi();
        tip.setId(1);
        tip.setTipAdi("Standart");

        Oda oda = new Oda();
        oda.setId(1);
        oda.setOdaNo("101");
        oda.setOdaTipi(tip);
        oda.setDurum(odaDurum);

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setId(id);
        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        rezervasyon.setDurum(durum);
        return rezervasyon;
    }

    private Konaklama buildActiveKonaklama(Integer id, RezervasyonDurum rezervasyonDurum) {
        Konaklama konaklama = new Konaklama();
        konaklama.setId(id);
        konaklama.setRezervasyon(buildRezervasyon(id + 100, rezervasyonDurum, OdaDurum.DOLU));
        konaklama.setPersonel(buildPersonel(2, "Mehmet", "Demir", PersonelGorev.RESEPSIYON));
        konaklama.setGercekGirisZamani(LocalDateTime.now().minusDays(2));
        konaklama.setGercekCikisZamani(null);
        return konaklama;
    }
}
