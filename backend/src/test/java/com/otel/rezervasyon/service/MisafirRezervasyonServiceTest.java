package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.RezervasyonCreateRequest;
import com.otel.rezervasyon.dto.RezervasyonResponse;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.Oda;
import com.otel.rezervasyon.entity.OdaTipi;
import com.otel.rezervasyon.entity.Rezervasyon;
import com.otel.rezervasyon.entity.SezonFiyati;
import com.otel.rezervasyon.entity.enums.KullaniciRol;
import com.otel.rezervasyon.entity.enums.OdaDurum;
import com.otel.rezervasyon.entity.enums.RezervasyonDurum;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.repository.OdaRepository;
import com.otel.rezervasyon.repository.RezervasyonRepository;
import com.otel.rezervasyon.repository.SezonFiyatiRepository;
import com.otel.rezervasyon.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MisafirRezervasyonServiceTest {

    @Mock
    private RezervasyonRepository rezervasyonRepository;

    @Mock
    private OdaRepository odaRepository;

    @Mock
    private MisafirRepository misafirRepository;

    @Mock
    private SezonFiyatiRepository sezonFiyatiRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private MailService mailService;

    @InjectMocks
    private MisafirRezervasyonService service;

    @Test
    void shouldThrowWhenBosOdaSearchDateRangeIsInvalid() {
        LocalDate giris = LocalDate.of(2027, 4, 15);
        LocalDate cikisSame = LocalDate.of(2027, 4, 15);
        LocalDate cikisBefore = LocalDate.of(2027, 4, 14);

        assertThrows(BusinessRuleException.class, () -> service.bosOdalariAra(giris, cikisSame, null));
        assertThrows(BusinessRuleException.class, () -> service.bosOdalariAra(giris, cikisBefore, 1));
        assertThrows(BusinessRuleException.class, () -> service.bosOdalariAra(null, cikisBefore, null));
        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void shouldThrowWhenReservationDateRangeIsInvalid() {
        CustomUserDetails user = guestUser(1);
        RezervasyonCreateRequest request = new RezervasyonCreateRequest();
        request.setOdaId(1);
        request.setGirisTarihi(LocalDate.of(2027, 5, 10));
        request.setCikisTarihi(LocalDate.of(2027, 5, 10));
        request.setKisiSayisi(2);

        assertThrows(BusinessRuleException.class, () -> service.rezervasyonOlustur(user, request));
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowWhenUserHasNoMisafirId() {
        CustomUserDetails staffUser = new CustomUserDetails(
                1,
                "resepsiyon1",
                "hash",
                KullaniciRol.RESEPSIYON,
                null,
                2,
                true
        );
        RezervasyonCreateRequest request = new RezervasyonCreateRequest();
        request.setOdaId(1);
        request.setGirisTarihi(LocalDate.of(2027, 5, 10));
        request.setCikisTarihi(LocalDate.of(2027, 5, 12));
        request.setKisiSayisi(1);

        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> service.rezervasyonOlustur(staffUser, request)
        );
        assertEquals("Misafir hesabi ile giris yapilmalidir.", ex.getMessage());
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowWhenGuestCountExceedsRoomCapacity() {
        CustomUserDetails user = guestUser(1);
        Misafir misafir = buildMisafir(1, "Zeynep", "Kaya");
        OdaTipi standart = buildOdaTipi(1, "Standart", 2, new BigDecimal("2200.00"));
        Oda oda = buildOda(1, "101", standart, OdaDurum.BOS);

        RezervasyonCreateRequest request = new RezervasyonCreateRequest();
        request.setOdaId(1);
        request.setGirisTarihi(LocalDate.of(2027, 5, 10));
        request.setCikisTarihi(LocalDate.of(2027, 5, 12));
        request.setKisiSayisi(3);

        when(misafirRepository.findById(1)).thenReturn(Optional.of(misafir));
        when(odaRepository.findById(1)).thenReturn(Optional.of(oda));

        assertThrows(BusinessRuleException.class, () -> service.rezervasyonOlustur(user, request));
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowWhenRoomIsInMaintenance() {
        CustomUserDetails user = guestUser(1);
        Misafir misafir = buildMisafir(1, "Zeynep", "Kaya");
        OdaTipi suit = buildOdaTipi(4, "Suit", 4, new BigDecimal("5800.00"));
        Oda oda = buildOda(24, "406", suit, OdaDurum.BAKIMDA);

        RezervasyonCreateRequest request = new RezervasyonCreateRequest();
        request.setOdaId(24);
        request.setGirisTarihi(LocalDate.of(2027, 5, 10));
        request.setCikisTarihi(LocalDate.of(2027, 5, 12));
        request.setKisiSayisi(2);

        when(misafirRepository.findById(1)).thenReturn(Optional.of(misafir));
        when(odaRepository.findById(24)).thenReturn(Optional.of(oda));

        assertThrows(BusinessRuleException.class, () -> service.rezervasyonOlustur(user, request));
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldCreateReservationWithMixedSeasonalAndBaseRates() {
        CustomUserDetails user = guestUser(1);
        Misafir misafir = buildMisafir(1, "Zeynep", "Kaya");
        OdaTipi standart = buildOdaTipi(1, "Standart", 2, new BigDecimal("2200.00"));
        Oda oda = buildOda(1, "101", standart, OdaDurum.BOS);

        SezonFiyati yilbasi = new SezonFiyati();
        yilbasi.setId(9);
        yilbasi.setOdaTipi(standart);
        yilbasi.setSezonAdi("Yilbasi Ozel Donemi");
        yilbasi.setBaslangicTarihi(LocalDate.of(2026, 12, 25));
        yilbasi.setBitisTarihi(LocalDate.of(2027, 1, 10));
        yilbasi.setGecelikFiyat(new BigDecimal("3200.00"));

        // 2027-01-10 (sezon: 3200) + 2027-01-11 (temel: 2200) = 5400.00
        RezervasyonCreateRequest request = new RezervasyonCreateRequest();
        request.setOdaId(1);
        request.setGirisTarihi(LocalDate.of(2027, 1, 10));
        request.setCikisTarihi(LocalDate.of(2027, 1, 12));
        request.setKisiSayisi(2);

        when(misafirRepository.findById(1)).thenReturn(Optional.of(misafir));
        when(odaRepository.findById(1)).thenReturn(Optional.of(oda));
        when(sezonFiyatiRepository.findByOdaTipiIdOrderByBaslangicTarihiAsc(1))
                .thenReturn(List.of(yilbasi));
        when(rezervasyonRepository.saveAndFlush(any(Rezervasyon.class))).thenAnswer(invocation -> {
            Rezervasyon saved = invocation.getArgument(0);
            saved.setId(101);
            return saved;
        });

        RezervasyonResponse response = service.rezervasyonOlustur(user, request);

        assertNotNull(response);
        assertEquals(101, response.getId());
        assertEquals(RezervasyonDurum.ONAYLI, response.getDurum());
        assertEquals(new BigDecimal("5400.00"), response.getToplamTahminiTutar());
        assertEquals("Zeynep Kaya", response.getMisafirAdSoyad());
        assertEquals("101", response.getOdaNo());
        verify(rezervasyonRepository).saveAndFlush(any(Rezervasyon.class));
        verify(mailService).rezervasyonOnayGonder(
                "zeynep.kaya@mail.local",
                "Zeynep Kaya",
                "101",
                LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 12),
                new BigDecimal("5400.00")
        );
    }

    @Test
    void shouldThrowWhenCancellingAnotherGuestsReservation() {
        CustomUserDetails user = guestUser(1);
        Misafir baskaMisafir = buildMisafir(2, "Ahmet", "Yilmaz");
        OdaTipi standart = buildOdaTipi(1, "Standart", 2, new BigDecimal("2200.00"));
        Oda oda = buildOda(1, "101", standart, OdaDurum.BOS);

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setId(55);
        rezervasyon.setMisafir(baskaMisafir);
        rezervasyon.setOda(oda);
        rezervasyon.setDurum(RezervasyonDurum.ONAYLI);

        when(rezervasyonRepository.findById(55)).thenReturn(Optional.of(rezervasyon));

        assertThrows(BusinessRuleException.class, () -> service.rezervasyonIptalEt(user, 55));
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldThrowWhenCancellingCompletedReservation() {
        CustomUserDetails user = guestUser(1);
        Misafir misafir = buildMisafir(1, "Zeynep", "Kaya");
        OdaTipi standart = buildOdaTipi(1, "Standart", 2, new BigDecimal("2200.00"));
        Oda oda = buildOda(1, "101", standart, OdaDurum.BOS);

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setId(66);
        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        rezervasyon.setDurum(RezervasyonDurum.TAMAMLANDI);

        when(rezervasyonRepository.findById(66)).thenReturn(Optional.of(rezervasyon));

        assertThrows(BusinessRuleException.class, () -> service.rezervasyonIptalEt(user, 66));
        verify(rezervasyonRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldCancelOwnActiveReservation() {
        CustomUserDetails user = guestUser(1);
        Misafir misafir = buildMisafir(1, "Zeynep", "Kaya");
        OdaTipi standart = buildOdaTipi(1, "Standart", 2, new BigDecimal("2200.00"));
        Oda oda = buildOda(1, "101", standart, OdaDurum.BOS);

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setId(77);
        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        rezervasyon.setGirisTarihi(LocalDate.of(2027, 6, 10));
        rezervasyon.setCikisTarihi(LocalDate.of(2027, 6, 12));
        rezervasyon.setKisiSayisi(2);
        rezervasyon.setDurum(RezervasyonDurum.ONAYLI);
        rezervasyon.setToplamTahminiTutar(new BigDecimal("4400.00"));

        when(rezervasyonRepository.findById(77)).thenReturn(Optional.of(rezervasyon));
        when(rezervasyonRepository.saveAndFlush(any(Rezervasyon.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RezervasyonResponse response = service.rezervasyonIptalEt(user, 77);

        assertEquals(RezervasyonDurum.IPTAL, response.getDurum());
        verify(rezervasyonRepository).saveAndFlush(rezervasyon);
    }

    private CustomUserDetails guestUser(Integer misafirId) {
        return new CustomUserDetails(
                5,
                "zeynep.kaya",
                "hash",
                KullaniciRol.MISAFIR,
                misafirId,
                null,
                true
        );
    }

    private Misafir buildMisafir(Integer id, String ad, String soyad) {
        Misafir misafir = new Misafir();
        misafir.setId(id);
        misafir.setAd(ad);
        misafir.setSoyad(soyad);
        misafir.setEposta("zeynep.kaya@mail.local");
        return misafir;
    }

    private OdaTipi buildOdaTipi(Integer id, String tipAdi, int kapasite, BigDecimal temelFiyat) {
        OdaTipi odaTipi = new OdaTipi();
        odaTipi.setId(id);
        odaTipi.setTipAdi(tipAdi);
        odaTipi.setKapasite(kapasite);
        odaTipi.setTemelFiyat(temelFiyat);
        return odaTipi;
    }

    private Oda buildOda(Integer id, String odaNo, OdaTipi odaTipi, OdaDurum durum) {
        Oda oda = new Oda();
        oda.setId(id);
        oda.setOdaNo(odaNo);
        oda.setKat(1);
        oda.setOdaTipi(odaTipi);
        oda.setDurum(durum);
        return oda;
    }
}
