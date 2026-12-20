-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/07_index_benchmark.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Indekssiz (IGNORE INDEX / Full Table Scan) vs Indeksli sorgu
--         calisma plani (EXPLAIN / EXPLAIN ANALYZE) ve sure karsilastirmasi
-- ============================================================================

USE otel_db;

-- Optimizer istatistiklerinin guncel olmasi icin tablolari analiz et
ANALYZE TABLE rezervasyon, misafir, odeme, oda, sezon_fiyati, temizlik_kaydi;

-- Sorgu bazli gercek calisma surelerini olcmek icin profiling'i ac
SET profiling = 1;

-- ============================================================================
-- TEST 1: Rezervasyon Tarih Cakisma ve Oda Filtreleme Sorgusu
-- Kullandigi Indeks: idx_rezervasyon_oda_durum_tarih
-- ============================================================================

-- 1A. Indekssiz Plan (Full Table Scan - type: ALL)
EXPLAIN
SELECT r.id, r.oda_id, r.giris_tarihi, r.cikis_tarihi, r.durum
  FROM rezervasyon r IGNORE INDEX (
      idx_rezervasyon_oda_durum_tarih,
      idx_rezervasyon_tarih_durum,
      idx_rezervasyon_giris_tarihi,
      idx_rezervasyon_cikis_tarihi
  )
 WHERE r.oda_id = 5
   AND r.durum <> 'IPTAL'
   AND r.giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 40 DAY)
   AND r.cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL -40 DAY);

-- 1A. Indekssiz Gercek Calisma
SELECT COUNT(*) AS indekssiz_cakisma_sayisi
  FROM rezervasyon r IGNORE INDEX (
      idx_rezervasyon_oda_durum_tarih,
      idx_rezervasyon_tarih_durum,
      idx_rezervasyon_giris_tarihi,
      idx_rezervasyon_cikis_tarihi
  )
 WHERE r.oda_id = 5
   AND r.durum <> 'IPTAL'
   AND r.giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 40 DAY)
   AND r.cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL -40 DAY);

-- 1B. Indeksli Plan (type: ref / range, key: idx_rezervasyon_oda_durum_tarih)
EXPLAIN
SELECT r.id, r.oda_id, r.giris_tarihi, r.cikis_tarihi, r.durum
  FROM rezervasyon r
 WHERE r.oda_id = 5
   AND r.durum <> 'IPTAL'
   AND r.giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 40 DAY)
   AND r.cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL -40 DAY);

-- 1B. Indeksli Gercek Calisma ve EXPLAIN ANALYZE
EXPLAIN ANALYZE
SELECT r.id, r.oda_id, r.giris_tarihi, r.cikis_tarihi, r.durum
  FROM rezervasyon r
 WHERE r.oda_id = 5
   AND r.durum <> 'IPTAL'
   AND r.giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 40 DAY)
   AND r.cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL -40 DAY);

-- ============================================================================
-- TEST 2: Resepsiyon Soyad / Ad ile Misafir Arama Sorgusu
-- Kullandigi Indeks: idx_misafir_ad_soyad (soyad, ad)
-- ============================================================================

-- 2A. Indekssiz Plan (type: ALL)
EXPLAIN
SELECT id, ad, soyad, telefon, eposta
  FROM misafir IGNORE INDEX (idx_misafir_ad_soyad)
 WHERE soyad LIKE 'Ka%'
 ORDER BY soyad, ad;

SELECT id, ad, soyad, telefon, eposta
  FROM misafir IGNORE INDEX (idx_misafir_ad_soyad)
 WHERE soyad LIKE 'Ka%'
 ORDER BY soyad, ad;

-- 2B. Indeksli Plan (type: range, key: idx_misafir_ad_soyad)
EXPLAIN
SELECT id, ad, soyad, telefon, eposta
  FROM misafir
 WHERE soyad LIKE 'Ka%'
 ORDER BY soyad, ad;

EXPLAIN ANALYZE
SELECT id, ad, soyad, telefon, eposta
  FROM misafir
 WHERE soyad LIKE 'Ka%'
 ORDER BY soyad, ad;

-- ============================================================================
-- TEST 3: Aylik Odeme Tarih Araligi Gelir Toplami Sorgusu
-- Kullandigi Indeks: idx_odeme_tarihi (odeme_tarihi)
-- ============================================================================

-- 3A. Indekssiz Plan (type: ALL)
EXPLAIN
SELECT COUNT(*) AS odeme_adedi, COALESCE(SUM(tutar), 0.00) AS toplam_tahsilat
  FROM odeme IGNORE INDEX (idx_odeme_tarihi)
 WHERE odeme_tarihi >= DATE_ADD(CURDATE(), INTERVAL -120 DAY)
   AND odeme_tarihi <  DATE_ADD(CURDATE(), INTERVAL -60 DAY);

SELECT COUNT(*) AS odeme_adedi, COALESCE(SUM(tutar), 0.00) AS toplam_tahsilat
  FROM odeme IGNORE INDEX (idx_odeme_tarihi)
 WHERE odeme_tarihi >= DATE_ADD(CURDATE(), INTERVAL -120 DAY)
   AND odeme_tarihi <  DATE_ADD(CURDATE(), INTERVAL -60 DAY);

-- 3B. Indeksli Plan (type: range, key: idx_odeme_tarihi)
EXPLAIN
SELECT COUNT(*) AS odeme_adedi, COALESCE(SUM(tutar), 0.00) AS toplam_tahsilat
  FROM odeme
 WHERE odeme_tarihi >= DATE_ADD(CURDATE(), INTERVAL -120 DAY)
   AND odeme_tarihi <  DATE_ADD(CURDATE(), INTERVAL -60 DAY);

EXPLAIN ANALYZE
SELECT COUNT(*) AS odeme_adedi, COALESCE(SUM(tutar), 0.00) AS toplam_tahsilat
  FROM odeme
 WHERE odeme_tarihi >= DATE_ADD(CURDATE(), INTERVAL -120 DAY)
   AND odeme_tarihi <  DATE_ADD(CURDATE(), INTERVAL -60 DAY);

-- ============================================================================
-- Olculen Sorgu Sureleri Ozeti
-- ============================================================================
SHOW PROFILES;

SET profiling = 0;
