-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/03_procedures.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Bos oda arama, sezon fiyatli konaklama tutar hesaplama ve
--         aylik doluluk/gelir raporu sakli yordamlari
-- ============================================================================

USE otel_db;

-- ----------------------------------------------------------------------------
-- 1. sp_bos_odalar
-- Verilen giris/cikis tarih araligi ve opsiyonel oda tipi filtresine gore
-- bakimda olmayan ve cakisan aktif rezervasyonu bulunmayan odalari listeler.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_bos_odalar;

DELIMITER $$

CREATE PROCEDURE sp_bos_odalar(
    IN p_giris_tarihi DATE,
    IN p_cikis_tarihi DATE,
    IN p_oda_tipi_id  INT
)
BEGIN
    IF p_giris_tarihi IS NULL OR p_cikis_tarihi IS NULL OR p_cikis_tarihi <= p_giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Gecersiz tarih araligi: cikis tarihi giris tarihinden buyuk olmalidir.';
    END IF;

    SELECT o.id AS oda_id,
           o.oda_no,
           o.kat,
           o.oda_tipi_id,
           ot.tip_adi,
           ot.kapasite,
           ot.temel_fiyat,
           o.durum
      FROM oda o
      JOIN oda_tipi ot
        ON o.oda_tipi_id = ot.id
     WHERE o.durum <> 'BAKIMDA'
       AND (p_oda_tipi_id IS NULL OR o.oda_tipi_id = p_oda_tipi_id)
       AND NOT EXISTS (
           SELECT 1
             FROM rezervasyon r
            WHERE r.oda_id = o.id
              AND r.durum <> 'IPTAL'
              AND p_giris_tarihi < r.cikis_tarihi
              AND p_cikis_tarihi > r.giris_tarihi
       )
     ORDER BY o.oda_no ASC;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 2. sp_konaklama_tutar_hesapla
-- Konaklamanin her gecesini giris_tarihi'nden cikis_tarihi - 1 gun'e kadar
-- WHILE dongusu ile tarar; sezon_fiyati eslesmesi varsa onu, yoksa
-- oda_tipi.temel_fiyat degerini ekler ve ek hizmetleri toplama dahil eder.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_konaklama_tutar_hesapla;

DELIMITER $$

CREATE PROCEDURE sp_konaklama_tutar_hesapla(
    IN p_konaklama_id INT
)
BEGIN
    DECLARE v_kayit_var        INT            DEFAULT 0;
    DECLARE v_giris_tarihi     DATE;
    DECLARE v_cikis_tarihi     DATE;
    DECLARE v_oda_tipi_id      INT;
    DECLARE v_temel_fiyat      DECIMAL(10, 2);
    DECLARE v_tarih            DATE;
    DECLARE v_gecelik_fiyat    DECIMAL(10, 2);
    DECLARE v_gece_sayisi      INT            DEFAULT 0;
    DECLARE v_oda_tutari       DECIMAL(12, 2) DEFAULT 0.00;
    DECLARE v_ek_hizmet_tutari DECIMAL(12, 2) DEFAULT 0.00;

    DECLARE CONTINUE HANDLER FOR NOT FOUND BEGIN END;

    SELECT COUNT(*)
      INTO v_kayit_var
      FROM konaklama k
      JOIN rezervasyon r
        ON r.id = k.rezervasyon_id
     WHERE k.id = p_konaklama_id;

    IF p_konaklama_id IS NULL OR v_kayit_var = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Belirtilen konaklama veya rezervasyon kaydi bulunamadi.';
    END IF;

    SELECT r.giris_tarihi,
           r.cikis_tarihi,
           o.oda_tipi_id,
           ot.temel_fiyat
      INTO v_giris_tarihi,
           v_cikis_tarihi,
           v_oda_tipi_id,
           v_temel_fiyat
      FROM konaklama k
      JOIN rezervasyon r
        ON r.id = k.rezervasyon_id
      JOIN oda o
        ON o.id = r.oda_id
      JOIN oda_tipi ot
        ON ot.id = o.oda_tipi_id
     WHERE k.id = p_konaklama_id;

    SET v_tarih = v_giris_tarihi;

    WHILE v_tarih < v_cikis_tarihi DO
        SET v_gecelik_fiyat = NULL;

        SELECT sf.gecelik_fiyat
          INTO v_gecelik_fiyat
          FROM sezon_fiyati sf
         WHERE sf.oda_tipi_id = v_oda_tipi_id
           AND v_tarih BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
         ORDER BY sf.id DESC
         LIMIT 1;

        SET v_oda_tutari = v_oda_tutari + COALESCE(v_gecelik_fiyat, v_temel_fiyat);
        SET v_gece_sayisi = v_gece_sayisi + 1;
        SET v_tarih = DATE_ADD(v_tarih, INTERVAL 1 DAY);
    END WHILE;

    SELECT COALESCE(SUM(kh.adet * kh.birim_fiyat_anlik), 0.00)
      INTO v_ek_hizmet_tutari
      FROM konaklama_hizmeti kh
     WHERE kh.konaklama_id = p_konaklama_id;

    SELECT p_konaklama_id                       AS konaklama_id,
           v_gece_sayisi                        AS gece_sayisi,
           v_oda_tutari                         AS oda_tutari,
           v_ek_hizmet_tutari                   AS ek_hizmet_tutari,
           (v_oda_tutari + v_ek_hizmet_tutari)  AS toplam_tutar;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 3. sp_aylik_doluluk_gelir_raporu
-- Belirtilen yil ve ay icin toplam oda kapasitesi, dolu oda-gece sayisi,
-- doluluk yuzdesi, aktif/tamamlanan rezervasyon sayisi ve tahsil edilen
-- toplam odeme gelirini hesaplar.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_aylik_doluluk_gelir_raporu;

DELIMITER $$

CREATE PROCEDURE sp_aylik_doluluk_gelir_raporu(
    IN p_yil INT,
    IN p_ay  INT
)
BEGIN
    DECLARE v_ay_basi             DATE;
    DECLARE v_ay_sonu             DATE;
    DECLARE v_sonraki_ay_basi     DATE;
    DECLARE v_gun_sayisi          INT            DEFAULT 0;
    DECLARE v_toplam_oda          INT            DEFAULT 0;
    DECLARE v_kapasite_oda_gece   INT            DEFAULT 0;
    DECLARE v_dolu_oda_gece       INT            DEFAULT 0;
    DECLARE v_rezervasyon_sayisi  INT            DEFAULT 0;
    DECLARE v_toplam_gelir        DECIMAL(12, 2) DEFAULT 0.00;
    DECLARE v_doluluk_orani       DECIMAL(5, 2)  DEFAULT 0.00;

    IF p_yil IS NULL OR p_yil < 2000 OR p_yil > 2100 OR p_ay IS NULL OR p_ay < 1 OR p_ay > 12 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Gecersiz yil veya ay parametresi: ay 1 ile 12 arasinda olmalidir.';
    END IF;

    SET v_ay_basi = STR_TO_DATE(CONCAT(p_yil, '-', LPAD(p_ay, 2, '0'), '-01'), '%Y-%m-%d');
    SET v_ay_sonu = LAST_DAY(v_ay_basi);
    SET v_sonraki_ay_basi = DATE_ADD(v_ay_sonu, INTERVAL 1 DAY);
    SET v_gun_sayisi = DAY(v_ay_sonu);

    SELECT COUNT(*)
      INTO v_toplam_oda
      FROM oda;

    SET v_kapasite_oda_gece = v_toplam_oda * v_gun_sayisi;

    SELECT COUNT(*),
           COALESCE(
               SUM(
                   DATEDIFF(
                       LEAST(r.cikis_tarihi, v_sonraki_ay_basi),
                       GREATEST(r.giris_tarihi, v_ay_basi)
                   )
               ),
               0
           )
      INTO v_rezervasyon_sayisi,
           v_dolu_oda_gece
      FROM rezervasyon r
     WHERE r.durum IN ('ONAYLI', 'TAMAMLANDI')
       AND r.giris_tarihi < v_sonraki_ay_basi
       AND r.cikis_tarihi > v_ay_basi;

    SELECT COALESCE(SUM(o.tutar), 0.00)
      INTO v_toplam_gelir
      FROM odeme o
     WHERE o.odeme_tarihi >= v_ay_basi
       AND o.odeme_tarihi < v_sonraki_ay_basi;

    IF v_kapasite_oda_gece > 0 THEN
        SET v_doluluk_orani = ROUND((v_dolu_oda_gece / v_kapasite_oda_gece) * 100, 2);
    END IF;

    SELECT p_yil                AS yil,
           p_ay                 AS ay,
           v_toplam_oda         AS toplam_oda_sayisi,
           v_gun_sayisi         AS ay_gun_sayisi,
           v_kapasite_oda_gece  AS kapasite_oda_gece,
           v_dolu_oda_gece      AS dolu_oda_gece,
           v_doluluk_orani      AS doluluk_orani_yuzde,
           v_rezervasyon_sayisi AS toplam_rezervasyon_sayisi,
           v_toplam_gelir       AS toplam_gelir;
END$$

DELIMITER ;
