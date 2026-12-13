-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya: database/01_schema.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB, utf8mb4 / utf8mb4_turkish_ci)
-- Kapsam: 13 adet 3NF uyumlu tablo, PK/FK, UNIQUE, ENUM ve CHECK kısıtları
-- Not: Windows ve Linux/Docker uyumluluğu için tüm tablo/sütun adları
--      küçük harf snake_case olarak tanımlanmıştır.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS otel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_turkish_ci;

USE otel_db;

-- Temiz ve tekrar çalıştırılabilir (idempotent) kurulum için FK kontrolünü geçici kapat
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS islem_log;
DROP TABLE IF EXISTS temizlik_kaydi;
DROP TABLE IF EXISTS odeme;
DROP TABLE IF EXISTS konaklama_hizmeti;
DROP TABLE IF EXISTS ek_hizmet;
DROP TABLE IF EXISTS konaklama;
DROP TABLE IF EXISTS rezervasyon;
DROP TABLE IF EXISTS kullanici;
DROP TABLE IF EXISTS personel;
DROP TABLE IF EXISTS misafir;
DROP TABLE IF EXISTS sezon_fiyati;
DROP TABLE IF EXISTS oda;
DROP TABLE IF EXISTS oda_tipi;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Tablo: oda_tipi (Ödev PDF: OdaTipi)
-- Rolü: Standart, Deluxe, Suit gibi oda kategorilerini, kapasiteyi ve
--       sezon dışı varsayılan temel fiyatı tutar. (3NF: oda tablosundaki
--       tekrarlanan tip bilgilerini ayırır.)
-- ----------------------------------------------------------------------------
CREATE TABLE oda_tipi (
    id                INT            AUTO_INCREMENT PRIMARY KEY,
    tip_adi           VARCHAR(50)    NOT NULL UNIQUE,
    kapasite          INT            NOT NULL,
    aciklama          TEXT           NULL,
    temel_fiyat       DECIMAL(10, 2) NOT NULL,
    olusturma_tarihi  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_oda_tipi_kapasite CHECK (kapasite > 0),
    CONSTRAINT chk_oda_tipi_fiyat    CHECK (temel_fiyat >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 2. Tablo: oda (Ödev PDF: Oda)
-- Rolü: Fiziksel otel odalarını (oda numarası, kat, oda tipi ve güncel durum)
--       tutar. Oda durumu check-in/check-out trigger'ları ile güncellenir.
-- ----------------------------------------------------------------------------
CREATE TABLE oda (
    id           INT                                          AUTO_INCREMENT PRIMARY KEY,
    oda_no       VARCHAR(10)                                  NOT NULL UNIQUE,
    kat          INT                                          NOT NULL,
    oda_tipi_id  INT                                          NOT NULL,
    durum        ENUM('BOS', 'DOLU', 'TEMIZLIKTE', 'BAKIMDA') NOT NULL DEFAULT 'BOS',
    CONSTRAINT fk_oda_oda_tipi
        FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 3. Tablo: sezon_fiyati (Ödev PDF: SezonFiyati)
-- Rolü: Oda tipine ve tarih aralığına göre değişen gecelik fiyatları tutar.
--       sp_konaklama_tutar_hesapla prosedürü her gece için bu tabloyu okur.
-- ----------------------------------------------------------------------------
CREATE TABLE sezon_fiyati (
    id                INT            AUTO_INCREMENT PRIMARY KEY,
    oda_tipi_id       INT            NOT NULL,
    sezon_adi         VARCHAR(80)    NOT NULL,
    baslangic_tarihi  DATE           NOT NULL,
    bitis_tarihi      DATE           NOT NULL,
    gecelik_fiyat     DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_sezon_oda_tipi
        FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_sezon_tarih CHECK (bitis_tarihi >= baslangic_tarihi),
    CONSTRAINT chk_sezon_fiyat CHECK (gecelik_fiyat >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 4. Tablo: misafir (Ödev PDF: Misafir)
-- Rolü: Otele kayıt olan ve rezervasyon yapan misafirlerin kimlik ve
--       iletişim bilgilerini tutar.
-- ----------------------------------------------------------------------------
CREATE TABLE misafir (
    id                INT          AUTO_INCREMENT PRIMARY KEY,
    ad                VARCHAR(60)  NOT NULL,
    soyad             VARCHAR(60)  NOT NULL,
    tc_pasaport_no    VARCHAR(20)  NOT NULL UNIQUE,
    telefon           VARCHAR(20)  NOT NULL,
    eposta            VARCHAR(120) NOT NULL UNIQUE,
    dogum_tarihi      DATE         NULL,
    olusturma_tarihi  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 5. Tablo: personel (Ödev PDF: Personel)
-- Rolü: Resepsiyon, kat görevlisi ve yönetici personelin özlük ve görev
--       bilgilerini tutar.
-- ----------------------------------------------------------------------------
CREATE TABLE personel (
    id                INT                                            AUTO_INCREMENT PRIMARY KEY,
    ad                VARCHAR(60)                                    NOT NULL,
    soyad             VARCHAR(60)                                    NOT NULL,
    gorev             ENUM('RESEPSIYON', 'KAT_GOREVLISI', 'YONETICI') NOT NULL,
    telefon           VARCHAR(20)                                    NULL,
    eposta            VARCHAR(120)                                   NOT NULL UNIQUE,
    ise_giris_tarihi  DATE                                           NOT NULL,
    aktif             BOOLEAN                                        NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 6. Tablo: kullanici (Ödev PDF: Kullanici)
-- Rolü: Sisteme JWT ile giriş yapacak kullanıcıların kimlik bilgilerini ve
--       rolünü tutar. chk_kullanici_iliski kısıtı ile her kullanıcı ya bir
--       misafire ya da bir personele bağlanır (ikisi birden olamaz).
-- ----------------------------------------------------------------------------
CREATE TABLE kullanici (
    id                INT                                      AUTO_INCREMENT PRIMARY KEY,
    kullanici_adi     VARCHAR(80)                              NOT NULL UNIQUE,
    sifre_hash        VARCHAR(255)                             NOT NULL,
    rol               ENUM('MISAFIR', 'RESEPSIYON', 'YONETICI') NOT NULL,
    misafir_id        INT                                      NULL UNIQUE,
    personel_id       INT                                      NULL UNIQUE,
    aktif             BOOLEAN                                  NOT NULL DEFAULT TRUE,
    olusturma_tarihi  TIMESTAMP                                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kullanici_misafir
        FOREIGN KEY (misafir_id) REFERENCES misafir (id)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,
    CONSTRAINT fk_kullanici_personel
        FOREIGN KEY (personel_id) REFERENCES personel (id)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT,
    CONSTRAINT chk_kullanici_iliski CHECK (
        (rol = 'MISAFIR' AND misafir_id IS NOT NULL AND personel_id IS NULL)
        OR (rol IN ('RESEPSIYON', 'YONETICI') AND personel_id IS NOT NULL AND misafir_id IS NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 7. Tablo: rezervasyon (Ödev PDF: Rezervasyon)
-- Rolü: Misafirlerin belirli bir oda ve tarih aralığı için oluşturduğu
--       rezervasyonları tutar. Tarih çakışması DB Trigger ile engellenir.
-- ----------------------------------------------------------------------------
CREATE TABLE rezervasyon (
    id                    INT                                                 AUTO_INCREMENT PRIMARY KEY,
    misafir_id            INT                                                 NOT NULL,
    oda_id                INT                                                 NOT NULL,
    giris_tarihi          DATE                                                NOT NULL,
    cikis_tarihi          DATE                                                NOT NULL,
    kisi_sayisi           INT                                                 NOT NULL,
    durum                 ENUM('BEKLEMEDE', 'ONAYLI', 'IPTAL', 'TAMAMLANDI')  NOT NULL DEFAULT 'ONAYLI',
    toplam_tahmini_tutar  DECIMAL(10, 2)                                      NULL,
    olusturma_tarihi      TIMESTAMP                                           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rezervasyon_misafir
        FOREIGN KEY (misafir_id) REFERENCES misafir (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_rezervasyon_oda
        FOREIGN KEY (oda_id) REFERENCES oda (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_rezervasyon_kisi  CHECK (kisi_sayisi > 0),
    CONSTRAINT chk_rezervasyon_tarih CHECK (cikis_tarihi > giris_tarihi),
    CONSTRAINT chk_rezervasyon_tutar CHECK (toplam_tahmini_tutar IS NULL OR toplam_tahmini_tutar >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 8. Tablo: konaklama (Ödev PDF: Konaklama)
-- Rolü: Check-in anında açılır, gerçek giriş-çıkış zamanını ve işlemi yapan
--       personeli tutar. Rezervasyon ile 1:1 (rezervasyon_id UNIQUE) ilişkilidir.
-- ----------------------------------------------------------------------------
CREATE TABLE konaklama (
    id                   INT          AUTO_INCREMENT PRIMARY KEY,
    rezervasyon_id       INT          NOT NULL UNIQUE,
    gercek_giris_zamani  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    gercek_cikis_zamani  DATETIME     NULL,
    personel_id          INT          NOT NULL,
    notlar               VARCHAR(255) NULL,
    CONSTRAINT fk_konaklama_rezervasyon
        FOREIGN KEY (rezervasyon_id) REFERENCES rezervasyon (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_konaklama_personel
        FOREIGN KEY (personel_id) REFERENCES personel (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_konaklama_zaman CHECK (
        gercek_cikis_zamani IS NULL OR gercek_cikis_zamani >= gercek_giris_zamani
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 9. Tablo: ek_hizmet (Ödev PDF: EkHizmet)
-- Rolü: Kahvaltı, Spa, Otopark, Oda Servisi gibi ek hizmet kataloğunu ve
--       güncel birim fiyatlarını tutar.
-- ----------------------------------------------------------------------------
CREATE TABLE ek_hizmet (
    id           INT            AUTO_INCREMENT PRIMARY KEY,
    hizmet_adi   VARCHAR(80)    NOT NULL UNIQUE,
    birim_fiyat  DECIMAL(10, 2) NOT NULL,
    aciklama     VARCHAR(255)   NULL,
    aktif        BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_ek_hizmet_fiyat CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 10. Tablo: konaklama_hizmeti (Ödev PDF: KonaklamaHizmeti)
-- Rolü: Konaklama ile EkHizmet arasındaki N:M ilişkiyi çözen ara tablodur.
--       birim_fiyat_anlik sütunu, katalog fiyatı sonradan değişse bile geçmiş
--       konaklama faturasının bozulmamasını sağlar.
-- ----------------------------------------------------------------------------
CREATE TABLE konaklama_hizmeti (
    id                 INT            AUTO_INCREMENT PRIMARY KEY,
    konaklama_id       INT            NOT NULL,
    ek_hizmet_id       INT            NOT NULL,
    adet               INT            NOT NULL DEFAULT 1,
    birim_fiyat_anlik  DECIMAL(10, 2) NOT NULL,
    tarih              DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_kh_konaklama
        FOREIGN KEY (konaklama_id) REFERENCES konaklama (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_kh_ek_hizmet
        FOREIGN KEY (ek_hizmet_id) REFERENCES ek_hizmet (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_kh_adet  CHECK (adet > 0),
    CONSTRAINT chk_kh_fiyat CHECK (birim_fiyat_anlik >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 11. Tablo: odeme (Ödev PDF: Odeme)
-- Rolü: Check-out sırasında (veya ön ödeme olarak) alınan nakit/kart
--       ödemelerini tutar.
-- ----------------------------------------------------------------------------
CREATE TABLE odeme (
    id            INT                     AUTO_INCREMENT PRIMARY KEY,
    konaklama_id  INT                     NOT NULL,
    tutar         DECIMAL(10, 2)          NOT NULL,
    odeme_turu    ENUM('NAKIT', 'KART')   NOT NULL,
    odeme_tarihi  DATETIME                NOT NULL DEFAULT CURRENT_TIMESTAMP,
    aciklama      VARCHAR(255)            NULL,
    CONSTRAINT fk_odeme_konaklama
        FOREIGN KEY (konaklama_id) REFERENCES konaklama (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_odeme_tutar CHECK (tutar > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 12. Tablo: temizlik_kaydi (Ödev PDF: TemizlikKaydi)
-- Rolü: Kat görevlilerinin odalar için gerçekleştirdiği temizlik kayıtlarını
--       tutar. vw_oda_durum_temizlik görünümü son temizlik tarihini buradan alır.
-- ----------------------------------------------------------------------------
CREATE TABLE temizlik_kaydi (
    id               INT                                             AUTO_INCREMENT PRIMARY KEY,
    oda_id           INT                                             NOT NULL,
    personel_id      INT                                             NOT NULL,
    temizlik_tarihi  DATETIME                                        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum            ENUM('BEKLIYOR', 'DEVAM_EDIYOR', 'TAMAMLANDI')  NOT NULL DEFAULT 'TAMAMLANDI',
    notlar           VARCHAR(255)                                    NULL,
    CONSTRAINT fk_temizlik_oda
        FOREIGN KEY (oda_id) REFERENCES oda (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_temizlik_personel
        FOREIGN KEY (personel_id) REFERENCES personel (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- ----------------------------------------------------------------------------
-- 13. Tablo: islem_log (Ödev PDF: IslemLog)
-- Rolü: rezervasyon ve odeme tablolarındaki INSERT / UPDATE / DELETE
--       değişikliklerini trigger'lar aracılığıyla otomatik kaydeden denetim
--       (audit) tablosudur.
-- ----------------------------------------------------------------------------
CREATE TABLE islem_log (
    id            BIGINT                            AUTO_INCREMENT PRIMARY KEY,
    tablo_adi     VARCHAR(50)                       NOT NULL,
    islem_turu    ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    kayit_id      INT                               NOT NULL,
    eski_deger    TEXT                              NULL,
    yeni_deger    TEXT                              NULL,
    islem_zamani  TIMESTAMP                         NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;
