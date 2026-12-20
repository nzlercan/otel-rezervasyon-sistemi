-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/05_indexes.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Sik sorgulanan sutunlar icin B-Tree ve bilesik (composite) indeksler
-- Not: oda.oda_no, misafir.eposta, misafir.tc_pasaport_no, personel.eposta,
--      kullanici.kullanici_adi ve konaklama.rezervasyon_id sutunlarinda
--      01_schema.sql icindeki UNIQUE kisitlari nedeniyle otomatik indeks mevcuttur.
-- ============================================================================

USE otel_db;

-- ----------------------------------------------------------------------------
-- Idempotent Indeks Olusturma Yardimci Proseduru
-- MySQL 8.0'da CREATE INDEX IF NOT EXISTS bulunmadigi icin indeks varligini
-- information_schema.statistics uzerinden kontrol ederek guvenli olusturur.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_create_index_if_not_exists;

DELIMITER $$

CREATE PROCEDURE sp_create_index_if_not_exists(
    IN p_table_name  VARCHAR(64),
    IN p_index_name  VARCHAR(64),
    IN p_column_list VARCHAR(255)
)
BEGIN
    DECLARE v_index_exists INT DEFAULT 0;

    SELECT COUNT(*)
      INTO v_index_exists
      FROM information_schema.statistics
     WHERE table_schema = DATABASE()
       AND table_name   = p_table_name
       AND index_name   = p_index_name;

    IF v_index_exists = 0 THEN
        SET @ddl_sql = CONCAT(
            'CREATE INDEX ', p_index_name,
            ' ON ', p_table_name,
            ' (', p_column_list, ')'
        );
        PREPARE stmt FROM @ddl_sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 1. Rezervasyon Indeksleri (cakisma kontrolu, bos oda arama, aylik rapor)
-- ----------------------------------------------------------------------------
-- Trigger cakisma kontrolu ve sp_bos_odalar icin oda_id + durum + tarih araligi
CALL sp_create_index_if_not_exists(
    'rezervasyon',
    'idx_rezervasyon_oda_durum_tarih',
    'oda_id, durum, giris_tarihi, cikis_tarihi'
);

-- sp_aylik_doluluk_gelir_raporu ve tarih araligi filtreleri icin durum + tarih
CALL sp_create_index_if_not_exists(
    'rezervasyon',
    'idx_rezervasyon_tarih_durum',
    'durum, giris_tarihi, cikis_tarihi'
);

-- Gunluk check-in listesi sorgulari icin giris tarihi
CALL sp_create_index_if_not_exists(
    'rezervasyon',
    'idx_rezervasyon_giris_tarihi',
    'giris_tarihi'
);

-- Gunluk check-out listesi sorgulari icin cikis tarihi
CALL sp_create_index_if_not_exists(
    'rezervasyon',
    'idx_rezervasyon_cikis_tarihi',
    'cikis_tarihi'
);

-- Misafirin gecmis ve aktif rezervasyonlarini kronolojik listelemek icin
CALL sp_create_index_if_not_exists(
    'rezervasyon',
    'idx_rezervasyon_misafir_tarih',
    'misafir_id, giris_tarihi'
);

-- ----------------------------------------------------------------------------
-- 2. Misafir, Oda ve Sezon Fiyati Indeksleri
-- ----------------------------------------------------------------------------
-- Resepsiyon ekraninda soyad/ad ile hizli misafir arama
CALL sp_create_index_if_not_exists(
    'misafir',
    'idx_misafir_ad_soyad',
    'soyad, ad'
);

-- sp_bos_odalar icinde bakimda olmayan ve belirli tipteki odalari suzmek icin
CALL sp_create_index_if_not_exists(
    'oda',
    'idx_oda_durum_tip',
    'durum, oda_tipi_id'
);

-- sp_konaklama_tutar_hesapla dongusunde her gece icin hizli sezon fiyati arama
CALL sp_create_index_if_not_exists(
    'sezon_fiyati',
    'idx_sezon_fiyati_tip_tarih',
    'oda_tipi_id, baslangic_tarihi, bitis_tarihi'
);

-- ----------------------------------------------------------------------------
-- 3. Odeme, Temizlik ve Denetim Logu Indeksleri
-- ----------------------------------------------------------------------------
-- Aylik gelir raporunda tarih araligina gore odeme toplami almak icin
CALL sp_create_index_if_not_exists(
    'odeme',
    'idx_odeme_tarihi',
    'odeme_tarihi'
);

-- Her oda icin en son temizlik kaydini hizli cekmek icin
CALL sp_create_index_if_not_exists(
    'temizlik_kaydi',
    'idx_temizlik_oda_tarih',
    'oda_id, temizlik_tarihi'
);

-- Yonetici denetim ekraninda tablo ve zaman bazli log filtreleme icin
CALL sp_create_index_if_not_exists(
    'islem_log',
    'idx_islem_log_tablo_zaman',
    'tablo_adi, islem_zamani'
);

-- Yardimci proseduru temizle
DROP PROCEDURE IF EXISTS sp_create_index_if_not_exists;

-- ----------------------------------------------------------------------------
-- Dogrulama: Olusturulan idx_% indekslerini listele
-- ----------------------------------------------------------------------------
SELECT table_name,
       index_name,
       GROUP_CONCAT(column_name ORDER BY seq_in_index SEPARATOR ', ') AS sutunlar,
       index_type
  FROM information_schema.statistics
 WHERE table_schema = DATABASE()
   AND index_name LIKE 'idx\_%'
 GROUP BY table_name, index_name, index_type
 ORDER BY table_name, index_name;
