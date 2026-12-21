-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/08_transaction_test.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Saf SQL uzerinde ACID Transaction (START TRANSACTION / COMMIT) ve
--         bilerek hata uretilerek atomik geri alma (ROLLBACK) testi
-- ============================================================================

USE otel_db;

-- Testte kullanilacak oda_id=1 ve oda_id=2 kayitlarinin onceki durumunu sakla
SET @oda1_onceki_durum = (SELECT durum FROM oda WHERE id = 1);
SET @oda2_onceki_durum = (SELECT durum FROM oda WHERE id = 2);

-- Idempotent calisma: Onceki test calismasindan kalma 2028 test kayitlarini temizle
DELETE o
  FROM odeme o
  JOIN konaklama k ON k.id = o.konaklama_id
  JOIN rezervasyon r ON r.id = k.rezervasyon_id
 WHERE r.giris_tarihi IN ('2028-05-01', '2028-06-01');

DELETE k
  FROM konaklama k
  JOIN rezervasyon r ON r.id = k.rezervasyon_id
 WHERE r.giris_tarihi IN ('2028-05-01', '2028-06-01');

DELETE FROM rezervasyon
 WHERE giris_tarihi IN ('2028-05-01', '2028-06-01');

-- ============================================================================
-- SENARYO 1: Basarili Check-out Transaction Testi (START TRANSACTION + COMMIT)
-- ============================================================================
INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
VALUES (1, 1, '2028-05-01', '2028-05-03', 2, 'ONAYLI', 4400.00);
SET @rez_commit_id = LAST_INSERT_ID();

INSERT INTO konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, personel_id, notlar)
VALUES (@rez_commit_id, '2028-05-01 14:00:00', NULL, 2, 'TX COMMIT test konaklamasi');
SET @kon_commit_id = LAST_INSERT_ID();

START TRANSACTION;

UPDATE konaklama
   SET gercek_cikis_zamani = '2028-05-03 11:00:00'
 WHERE id = @kon_commit_id;

INSERT INTO odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi, aciklama)
VALUES (@kon_commit_id, 4400.00, 'KART', '2028-05-03 11:05:00', 'TX COMMIT basarili odeme');

COMMIT;

-- Dogrulama 1: Check-out tamamlanmis, rezervasyon TAMAMLANDI ve odeme kalici olmali
SELECT 'SENARYO 1 - COMMIT SONUCU' AS test_adimi,
       r.id                         AS rezervasyon_id,
       r.durum                      AS rezervasyon_durumu,
       o.durum                      AS oda_durumu,
       k.gercek_cikis_zamani,
       COUNT(od.id)                 AS odeme_sayisi,
       COALESCE(SUM(od.tutar), 0)   AS odenen_tutar
  FROM rezervasyon r
  JOIN oda o        ON o.id = r.oda_id
  JOIN konaklama k  ON k.rezervasyon_id = r.id
  LEFT JOIN odeme od ON od.konaklama_id = k.id
 WHERE r.id = @rez_commit_id
 GROUP BY r.id, r.durum, o.durum, k.gercek_cikis_zamani;

-- ============================================================================
-- SENARYO 2: Hata Durumunda Atomik Geri Alma Testi (ROLLBACK)
-- Amac: Check-out guncellemesi basarili olsa bile ikinci adimda (gecersiz
--       odeme tutari -> chk_odeme_tutar CHECK kisiti ihlali) hata olustugunda
--       tum transaction geri alinir; gercek_cikis_zamani tekrar NULL olur,
--       oda 'DOLU' ve rezervasyon 'ONAYLI' kalir.
-- ============================================================================
INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
VALUES (2, 2, '2028-06-01', '2028-06-03', 2, 'ONAYLI', 4400.00);
SET @rez_rollback_id = LAST_INSERT_ID();

INSERT INTO konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, personel_id, notlar)
VALUES (@rez_rollback_id, '2028-06-01 14:00:00', NULL, 2, 'TX ROLLBACK test konaklamasi');
SET @kon_rollback_id = LAST_INSERT_ID();

DROP PROCEDURE IF EXISTS sp_test_checkout_rollback;

DELIMITER $$

CREATE PROCEDURE sp_test_checkout_rollback(
    IN p_konaklama_id INT
)
BEGIN
    DECLARE v_hata_kodu   INT DEFAULT 0;
    DECLARE v_hata_mesaji VARCHAR(255) DEFAULT '';

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        GET DIAGNOSTICS CONDITION 1
            v_hata_kodu   = MYSQL_ERRNO,
            v_hata_mesaji = MESSAGE_TEXT;

        ROLLBACK;

        SELECT 'SENARYO 2 - HATA YAKALANDI VE ROLLBACK YAPILDI' AS test_adimi,
               v_hata_kodu                                    AS mysql_hata_kodu,
               v_hata_mesaji                                  AS hata_mesaji;
    END;

    START TRANSACTION;

    -- 1. Adim (basarili olur): cikis zamanini doldurur (trigger odayi TEMIZLIKTE yapar)
    UPDATE konaklama
       SET gercek_cikis_zamani = '2028-06-03 11:00:00'
     WHERE id = p_konaklama_id;

    -- 2. Adim (bilerek hata): tutar <= 0 oldugu icin chk_odeme_tutar (Error 3819) firlatir
    INSERT INTO odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi, aciklama)
    VALUES (p_konaklama_id, -500.00, 'NAKIT', '2028-06-03 11:05:00', 'Bilerek hatali odeme');

    COMMIT;
END$$

DELIMITER ;

CALL sp_test_checkout_rollback(@kon_rollback_id);

DROP PROCEDURE IF EXISTS sp_test_checkout_rollback;

-- Dogrulama 2: ROLLBACK sayesinde 1. adim da geri alinmis olmali
-- Beklenen: rezervasyon_durumu='ONAYLI', oda_durumu='DOLU', gercek_cikis_zamani=NULL, odeme_sayisi=0
SELECT 'SENARYO 2 - ROLLBACK SONRASI VERI DURUMU' AS test_adimi,
       r.id                                       AS rezervasyon_id,
       r.durum                                    AS rezervasyon_durumu,
       o.durum                                    AS oda_durumu,
       k.gercek_cikis_zamani,
       COUNT(od.id)                               AS odeme_sayisi
  FROM rezervasyon r
  JOIN oda o         ON o.id = r.oda_id
  JOIN konaklama k   ON k.rezervasyon_id = r.id
  LEFT JOIN odeme od ON od.konaklama_id = k.id
 WHERE r.id = @rez_rollback_id
 GROUP BY r.id, r.durum, o.durum, k.gercek_cikis_zamani;

-- ============================================================================
-- Test Kayitlarini Temizle ve Odalarin Onceki Durumlarini Geri Yukle
-- ============================================================================
DELETE o
  FROM odeme o
  JOIN konaklama k ON k.id = o.konaklama_id
 WHERE k.id IN (@kon_commit_id, @kon_rollback_id);

DELETE FROM konaklama WHERE id IN (@kon_commit_id, @kon_rollback_id);
DELETE FROM rezervasyon WHERE id IN (@rez_commit_id, @rez_rollback_id);

UPDATE oda SET durum = @oda1_onceki_durum WHERE id = 1;
UPDATE oda SET durum = @oda2_onceki_durum WHERE id = 2;
