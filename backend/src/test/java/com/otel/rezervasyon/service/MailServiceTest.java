package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.CheckOutResponse;
import com.otel.rezervasyon.entity.enums.OdemeTuru;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Test
    void shouldSendCheckOutSummaryEmailSuccessfully() {
        MailService mailService = new MailService(mailSender, "noreply@otel.local");
        CheckOutResponse fatura = buildSampleCheckOut();

        boolean sent = mailService.checkOutBilgilendirmeGonder(
                "zeynep.kaya@mail.local",
                "Zeynep Kaya",
                fatura
        );

        assertTrue(sent);
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertEquals("noreply@otel.local", message.getFrom());
        assertNotNull(message.getTo());
        assertEquals("zeynep.kaya@mail.local", message.getTo()[0]);
        assertTrue(message.getSubject().contains("101"));
    }

    @Test
    void shouldReturnFalseWithoutThrowingWhenCheckOutMailFails() {
        MailService mailService = new MailService(mailSender, "noreply@otel.local");
        doThrow(new MailSendException("SMTP baglanti hatasi"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        boolean sent = mailService.checkOutBilgilendirmeGonder(
                "zeynep.kaya@mail.local",
                "Zeynep Kaya",
                buildSampleCheckOut()
        );

        assertFalse(sent);
    }

    @Test
    void shouldReturnFalseWithoutThrowingWhenReservationMailFails() {
        MailService mailService = new MailService(mailSender, "noreply@otel.local");
        doThrow(new MailSendException("SMTP baglanti hatasi"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        boolean sent = mailService.rezervasyonOnayGonder(
                "zeynep.kaya@mail.local",
                "Zeynep Kaya",
                "101",
                LocalDate.of(2027, 3, 10),
                LocalDate.of(2027, 3, 13),
                new BigDecimal("6600.00")
        );

        assertFalse(sent);
    }

    private CheckOutResponse buildSampleCheckOut() {
        CheckOutResponse fatura = new CheckOutResponse();
        fatura.setKonaklamaId(1);
        fatura.setRezervasyonId(10);
        fatura.setOdaNo("101");
        fatura.setGeceSayisi(3);
        fatura.setOdaTutari(new BigDecimal("6600.00"));
        fatura.setEkHizmetTutari(new BigDecimal("350.00"));
        fatura.setToplamTutar(new BigDecimal("6950.00"));
        fatura.setOdenenTutar(new BigDecimal("6950.00"));
        fatura.setOdemeTuru(OdemeTuru.KART);
        return fatura;
    }
}
