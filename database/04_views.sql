-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/04_views.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: Gunluk giris/cikis misafir listesi ve oda durumu/son temizlik
--         bilgisi icin salt okunur veritabani gorunumleri (View)
-- ============================================================================

USE otel_db;

-- ----------------------------------------------------------------------------
-- 1. vw_gunluk_giris_cikis
-- Resepsiyon ekraninda bugunun beklenen check-in (giris_tarihi = CURDATE())
-- ve check-out (cikis_tarihi = CURDATE()) rezervasyonlarini tek sorguda sunar.
-- Iptal edilmemis tum aktif/tamamlanmis kayitlari konaklama detayiyla birlestirir.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_gunluk_giris_cikis AS
SELECT r.id AS rezervasyon_id,
       CASE
           WHEN r.cikis_tarihi = CURDATE() THEN 'CIKIS'
           ELSE 'GIRIS'
       END AS islem_tipi,
       r.giris_tarihi,
       r.cikis_tarihi,
       r.kisi_sayisi,
       r.durum AS rezervasyon_durumu,
       m.id AS misafir_id,
       CONCAT(m.ad, ' ', m.soyad) AS misafir_ad_soyad,
       m.telefon,
       m.eposta,
       o.id AS oda_id,
       o.oda_no,
       o.kat,
       ot.tip_adi,
       o.durum AS oda_durumu,
       k.id AS konaklama_id,
       k.gercek_giris_zamani,
       k.gercek_cikis_zamani
  FROM rezervasyon r
  JOIN misafir m
    ON m.id = r.misafir_id
  JOIN oda o
    ON o.id = r.oda_id
  JOIN oda_tipi ot
    ON ot.id = o.oda_tipi_id
  LEFT JOIN konaklama k
    ON k.rezervasyon_id = r.id
 WHERE r.durum <> 'IPTAL'
   AND (r.giris_tarihi = CURDATE() OR r.cikis_tarihi = CURDATE())
 ORDER BY islem_tipi ASC, o.oda_no ASC;

-- ----------------------------------------------------------------------------
-- 2. vw_oda_durum_temizlik
-- Tum fiziksel odalarin anlik durumunu, oda tipini ve her oda icin en son
-- yapilan temizlik kaydini (ayni tarihte birden fazla kayit varsa en yuksek
-- id'li olanini) kat gorevlisi ad-soyadiyla birlikte listeler.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW vw_oda_durum_temizlik AS
SELECT o.id AS oda_id,
       o.oda_no,
       o.kat,
       ot.tip_adi,
       ot.kapasite,
       ot.temel_fiyat,
       o.durum AS oda_durumu,
       tk.temizlik_tarihi AS son_temizlik_tarihi,
       tk.durum AS son_temizlik_durumu,
       CONCAT(p.ad, ' ', p.soyad) AS son_temizleyen_personel,
       tk.notlar AS son_temizlik_notu
  FROM oda o
  JOIN oda_tipi ot
    ON ot.id = o.oda_tipi_id
  LEFT JOIN (
      SELECT t1.oda_id,
             MAX(t1.id) AS son_temizlik_id
        FROM temizlik_kaydi t1
        JOIN (
            SELECT oda_id,
                   MAX(temizlik_tarihi) AS son_tarih
              FROM temizlik_kaydi
             GROUP BY oda_id
        ) son_t
          ON son_t.oda_id = t1.oda_id
         AND son_t.son_tarih = t1.temizlik_tarihi
       GROUP BY t1.oda_id
  ) son_kayit
    ON son_kayit.oda_id = o.id
  LEFT JOIN temizlik_kaydi tk
    ON tk.id = son_kayit.son_temizlik_id
  LEFT JOIN personel p
    ON p.id = tk.personel_id
 ORDER BY o.oda_no ASC;
