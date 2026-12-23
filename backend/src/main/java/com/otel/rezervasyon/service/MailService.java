package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.CheckOutResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Rezervasyon onay ve check-out fatura bilgilendirme e-postalarini gonderir.
 * SMTP sunucusu erisilemez oldugunda istisna firlatmaz ve veritabani islemini engellemez.
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from:noreply@otel.local}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public boolean checkOutBilgilendirmeGonder(
            String aliciEposta,
            String misafirAdSoyad,
            CheckOutResponse fatura
    ) {
        if (aliciEposta == null || aliciEposta.isBlank()) {
            return false;
        }

        String konu = "Check-out ve Fatura Ozeti - Oda " + fatura.getOdaNo();
        String icerik = String.format(
                "Sayin %s,%n%n"
                        + "Otelimizdeki konaklamaniz tamamlanmistir. Fatura ozetiniz asagidadir:%n"
                        + "- Oda No: %s%n"
                        + "- Gece Sayisi: %d%n"
                        + "- Oda Tutari: %s TL%n"
                        + "- Ek Hizmet Tutari: %s TL%n"
                        + "- Toplam Tutar: %s TL%n"
                        + "- Odenen Tutar: %s TL (%s)%n%n"
                        + "Bizi tercih ettiginiz icin tesekkur ederiz.",
                misafirAdSoyad,
                fatura.getOdaNo(),
                fatura.getGeceSayisi(),
                fatura.getOdaTutari(),
                fatura.getEkHizmetTutari(),
                fatura.getToplamTutar(),
                fatura.getOdenenTutar(),
                fatura.getOdemeTuru()
        );

        return sendSafely(aliciEposta.trim(), konu, icerik);
    }

    public boolean rezervasyonOnayGonder(
            String aliciEposta,
            String misafirAdSoyad,
            String odaNo,
            LocalDate giris,
            LocalDate cikis,
            BigDecimal tutar
    ) {
        if (aliciEposta == null || aliciEposta.isBlank()) {
            return false;
        }

        String konu = "Rezervasyon Onayi - Oda " + odaNo;
        String icerik = String.format(
                "Sayin %s,%n%n"
                        + "Rezervasyonunuz onaylanmistir:%n"
                        + "- Oda No: %s%n"
                        + "- Giris Tarihi: %s%n"
                        + "- Cikis Tarihi: %s%n"
                        + "- Tahmini Tutar: %s TL%n%n"
                        + "Iyi konaklamalar dileriz.",
                misafirAdSoyad,
                odaNo,
                giris,
                cikis,
                tutar
        );

        return sendSafely(aliciEposta.trim(), konu, icerik);
    }

    private boolean sendSafely(String aliciEposta, String konu, String icerik) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(aliciEposta);
            message.setSubject(konu);
            message.setText(icerik);
            mailSender.send(message);
            return true;
        } catch (Exception ex) {
            log.warn("E-posta gonderilemedi (alici={}): {}", aliciEposta, ex.getMessage());
            return false;
        }
    }
}
