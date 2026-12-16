-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/02_triggers.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Tarih cakisma engeli, check-in/check-out oda durumu guncellemesi
--         ve rezervasyon/odeme tablolarinin otomatik denetim (audit) loglari
-- ============================================================================

USE otel_db;

-- ----------------------------------------------------------------------------
-- 1. Cakisan Tarihli Rezervasyon Engeli (INSERT)
-- Ayni oda icin aktif (IPTAL olmayan) ve tarih araligi kesisen bir kayit
-- varsa ekleme islemini SQLSTATE '45000' ile durdurur.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_insert;

DELIMITER $$

CREATE TRIGGER trg_rezervasyon_cakisma_insert
BEFORE INSERT ON rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_cakisma_sayisi INT DEFAULT 0;

    IF NEW.durum <> 'IPTAL' THEN
        SELECT COUNT(*)
          INTO v_cakisma_sayisi
          FROM rezervasyon r
         WHERE r.oda_id = NEW.oda_id
           AND r.durum <> 'IPTAL'
           AND NEW.giris_tarihi < r.cikis_tarihi
           AND NEW.cikis_tarihi > r.giris_tarihi;

        IF v_cakisma_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Secilen oda bu tarih araliginda zaten rezerve edilmistir.';
        END IF;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 2. Cakisan Tarihli Rezervasyon Engeli (UPDATE)
-- Rezervasyon guncellenirken (oda degisikligi, tarih uzatma veya iptalden
-- geri alma durumunda) kendisi haric cakisan aktif kayit kontrolu yapar.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_update;

DELIMITER $$

CREATE TRIGGER trg_rezervasyon_cakisma_update
BEFORE UPDATE ON rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_cakisma_sayisi INT DEFAULT 0;

    IF NEW.durum <> 'IPTAL' THEN
        SELECT COUNT(*)
          INTO v_cakisma_sayisi
          FROM rezervasyon r
         WHERE r.oda_id = NEW.oda_id
           AND r.id <> NEW.id
           AND r.durum <> 'IPTAL'
           AND NEW.giris_tarihi < r.cikis_tarihi
           AND NEW.cikis_tarihi > r.giris_tarihi;

        IF v_cakisma_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Secilen oda bu tarih araliginda zaten rezerve edilmistir.';
        END IF;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 3. Check-in Oda Durumu Guncellemesi (AFTER INSERT ON konaklama)
-- Konaklama kaydi acildiginda ilgili rezervasyona bagli odanin durumunu
-- otomatik olarak 'DOLU' yapar.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_konaklama_checkin_oda_dolu;

DELIMITER $$

CREATE TRIGGER trg_konaklama_checkin_oda_dolu
AFTER INSERT ON konaklama
FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    SELECT r.oda_id
      INTO v_oda_id
      FROM rezervasyon r
     WHERE r.id = NEW.rezervasyon_id;

    UPDATE oda
       SET durum = 'DOLU'
     WHERE id = v_oda_id;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 4. Check-out Oda ve Rezervasyon Durumu Guncellemesi (AFTER UPDATE ON konaklama)
-- gercek_cikis_zamani ilk kez dolduruldugunda ilgili odayi 'TEMIZLIKTE'
-- ve ilgili rezervasyonu 'TAMAMLANDI' durumuna gecirir.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_konaklama_checkout_oda_temizlik;

DELIMITER $$

CREATE TRIGGER trg_konaklama_checkout_oda_temizlik
AFTER UPDATE ON konaklama
FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    IF OLD.gercek_cikis_zamani IS NULL AND NEW.gercek_cikis_zamani IS NOT NULL THEN
        SELECT r.oda_id
          INTO v_oda_id
          FROM rezervasyon r
         WHERE r.id = NEW.rezervasyon_id;

        UPDATE oda
           SET durum = 'TEMIZLIKTE'
         WHERE id = v_oda_id;

        UPDATE rezervasyon
           SET durum = 'TAMAMLANDI'
         WHERE id = NEW.rezervasyon_id;
    END IF;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 5. Rezervasyon Denetim Logu (AFTER INSERT)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_rezervasyon_insert;

DELIMITER $$

CREATE TRIGGER trg_log_rezervasyon_insert
AFTER INSERT ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'rezervasyon',
        'INSERT',
        NEW.id,
        NULL,
        CONCAT(
            'misafir_id=', NEW.misafir_id,
            ', oda_id=', NEW.oda_id,
            ', giris=', NEW.giris_tarihi,
            ', cikis=', NEW.cikis_tarihi,
            ', kisi=', NEW.kisi_sayisi,
            ', durum=', NEW.durum,
            ', tutar=', COALESCE(NEW.toplam_tahmini_tutar, 0)
        )
    );
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 6. Rezervasyon Denetim Logu (AFTER UPDATE)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_rezervasyon_update;

DELIMITER $$

CREATE TRIGGER trg_log_rezervasyon_update
AFTER UPDATE ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'rezervasyon',
        'UPDATE',
        NEW.id,
        CONCAT(
            'misafir_id=', OLD.misafir_id,
            ', oda_id=', OLD.oda_id,
            ', giris=', OLD.giris_tarihi,
            ', cikis=', OLD.cikis_tarihi,
            ', kisi=', OLD.kisi_sayisi,
            ', durum=', OLD.durum,
            ', tutar=', COALESCE(OLD.toplam_tahmini_tutar, 0)
        ),
        CONCAT(
            'misafir_id=', NEW.misafir_id,
            ', oda_id=', NEW.oda_id,
            ', giris=', NEW.giris_tarihi,
            ', cikis=', NEW.cikis_tarihi,
            ', kisi=', NEW.kisi_sayisi,
            ', durum=', NEW.durum,
            ', tutar=', COALESCE(NEW.toplam_tahmini_tutar, 0)
        )
    );
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 7. Rezervasyon Denetim Logu (AFTER DELETE)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_rezervasyon_delete;

DELIMITER $$

CREATE TRIGGER trg_log_rezervasyon_delete
AFTER DELETE ON rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'rezervasyon',
        'DELETE',
        OLD.id,
        CONCAT(
            'misafir_id=', OLD.misafir_id,
            ', oda_id=', OLD.oda_id,
            ', giris=', OLD.giris_tarihi,
            ', cikis=', OLD.cikis_tarihi,
            ', kisi=', OLD.kisi_sayisi,
            ', durum=', OLD.durum,
            ', tutar=', COALESCE(OLD.toplam_tahmini_tutar, 0)
        ),
        NULL
    );
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 8. Odeme Denetim Logu (AFTER INSERT)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_odeme_insert;

DELIMITER $$

CREATE TRIGGER trg_log_odeme_insert
AFTER INSERT ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'odeme',
        'INSERT',
        NEW.id,
        NULL,
        CONCAT(
            'konaklama_id=', NEW.konaklama_id,
            ', tutar=', NEW.tutar,
            ', odeme_turu=', NEW.odeme_turu,
            ', odeme_tarihi=', NEW.odeme_tarihi,
            ', aciklama=', COALESCE(NEW.aciklama, '-')
        )
    );
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 9. Odeme Denetim Logu (AFTER UPDATE)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_odeme_update;

DELIMITER $$

CREATE TRIGGER trg_log_odeme_update
AFTER UPDATE ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'odeme',
        'UPDATE',
        NEW.id,
        CONCAT(
            'konaklama_id=', OLD.konaklama_id,
            ', tutar=', OLD.tutar,
            ', odeme_turu=', OLD.odeme_turu,
            ', odeme_tarihi=', OLD.odeme_tarihi,
            ', aciklama=', COALESCE(OLD.aciklama, '-')
        ),
        CONCAT(
            'konaklama_id=', NEW.konaklama_id,
            ', tutar=', NEW.tutar,
            ', odeme_turu=', NEW.odeme_turu,
            ', odeme_tarihi=', NEW.odeme_tarihi,
            ', aciklama=', COALESCE(NEW.aciklama, '-')
        )
    );
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 10. Odeme Denetim Logu (AFTER DELETE)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_log_odeme_delete;

DELIMITER $$

CREATE TRIGGER trg_log_odeme_delete
AFTER DELETE ON odeme
FOR EACH ROW
BEGIN
    INSERT INTO islem_log (
        tablo_adi,
        islem_turu,
        kayit_id,
        eski_deger,
        yeni_deger
    ) VALUES (
        'odeme',
        'DELETE',
        OLD.id,
        CONCAT(
            'konaklama_id=', OLD.konaklama_id,
            ', tutar=', OLD.tutar,
            ', odeme_turu=', OLD.odeme_turu,
            ', odeme_tarihi=', OLD.odeme_tarihi,
            ', aciklama=', COALESCE(OLD.aciklama, '-')
        ),
        NULL
    );
END$$

DELIMITER ;
