-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yonetim Sistemi
-- Dosya: database/06_seed_data.sql
-- Hedef DBMS: MySQL 8.0+ (InnoDB)
-- Kapsam: 24 oda, 50 misafir, 253 cakismasiz rezervasyon, sezon fiyatlari,
--         personel, kullanici, ek hizmet, konaklama, odeme ve temizlik verileri
-- Not: Idempotent tasarlanmistir; tekrar calistirildiginda tablolari temizleyip
--      AUTO_INCREMENT sayaclarini sifirlayarak ayni tutarli veri setini yukler.
-- ============================================================================

USE otel_db;

-- ----------------------------------------------------------------------------
-- 1. Temizlik (Idempotent Kurulum)
-- ----------------------------------------------------------------------------
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE islem_log;
TRUNCATE TABLE temizlik_kaydi;
TRUNCATE TABLE odeme;
TRUNCATE TABLE konaklama_hizmeti;
TRUNCATE TABLE ek_hizmet;
TRUNCATE TABLE konaklama;
TRUNCATE TABLE rezervasyon;
TRUNCATE TABLE kullanici;
TRUNCATE TABLE personel;
TRUNCATE TABLE misafir;
TRUNCATE TABLE sezon_fiyati;
TRUNCATE TABLE oda;
TRUNCATE TABLE oda_tipi;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 2. Oda Tipleri (4 Kategori)
-- ----------------------------------------------------------------------------
INSERT INTO oda_tipi (tip_adi, kapasite, aciklama, temel_fiyat) VALUES
('Standart',   2, 'Cift kisilik veya iki tek kisilik yatak, calisma masasi ve sehir manzarasi.', 2200.00),
('Deluxe',     3, 'Genis oturma alani, balkon, espresso makinesi ve panoramik manzara.',         3400.00),
('Aile Odasi', 4, 'Birbirine baglantili iki yatak odasi, genis banyo ve cocuk dostu donanim.',   4200.00),
('Suit',       4, 'Ayri salon, jakuzi, VIP karsilama ve ozel teras imkani.',                    5800.00);

-- ----------------------------------------------------------------------------
-- 3. Odalar (24 Fiziksel Oda: Her Tipten 6 Oda)
-- ----------------------------------------------------------------------------
INSERT INTO oda (oda_no, kat, oda_tipi_id, durum) VALUES
('101', 1, 1, 'BOS'), ('102', 1, 1, 'BOS'), ('103', 1, 1, 'BOS'),
('104', 1, 1, 'BOS'), ('105', 1, 1, 'BOS'), ('106', 1, 1, 'BOS'),
('201', 2, 2, 'BOS'), ('202', 2, 2, 'BOS'), ('203', 2, 2, 'BOS'),
('204', 2, 2, 'BOS'), ('205', 2, 2, 'BOS'), ('206', 2, 2, 'BOS'),
('301', 3, 3, 'BOS'), ('302', 3, 3, 'BOS'), ('303', 3, 3, 'BOS'),
('304', 3, 3, 'BOS'), ('305', 3, 3, 'BOS'), ('306', 3, 3, 'BOS'),
('401', 4, 4, 'BOS'), ('402', 4, 4, 'BOS'), ('403', 4, 4, 'BOS'),
('404', 4, 4, 'BOS'), ('405', 4, 4, 'BOS'), ('406', 4, 4, 'BAKIMDA');

-- ----------------------------------------------------------------------------
-- 4. Sezon Fiyatlari (12 Kayit: 4 Oda Tipi x 3 Donem)
-- ----------------------------------------------------------------------------
INSERT INTO sezon_fiyati (oda_tipi_id, sezon_adi, baslangic_tarihi, bitis_tarihi, gecelik_fiyat) VALUES
(1, 'Yaz Yuksek Sezon 2026', '2026-06-01', '2026-09-15', 2900.00),
(2, 'Yaz Yuksek Sezon 2026', '2026-06-01', '2026-09-15', 4400.00),
(3, 'Yaz Yuksek Sezon 2026', '2026-06-01', '2026-09-15', 5300.00),
(4, 'Yaz Yuksek Sezon 2026', '2026-06-01', '2026-09-15', 7200.00),
(1, 'Sonbahar Kampanyasi',   '2026-10-01', '2026-12-24', 2000.00),
(2, 'Sonbahar Kampanyasi',   '2026-10-01', '2026-12-24', 3100.00),
(3, 'Sonbahar Kampanyasi',   '2026-10-01', '2026-12-24', 3900.00),
(4, 'Sonbahar Kampanyasi',   '2026-10-01', '2026-12-24', 5400.00),
(1, 'Yilbasi Ozel Donemi',   '2026-12-25', '2027-01-10', 3200.00),
(2, 'Yilbasi Ozel Donemi',   '2026-12-25', '2027-01-10', 4800.00),
(3, 'Yilbasi Ozel Donemi',   '2026-12-25', '2027-01-10', 5900.00),
(4, 'Yilbasi Ozel Donemi',   '2026-12-25', '2027-01-10', 8100.00);

-- ----------------------------------------------------------------------------
-- 5. Personel (8 Calisan: 1 Yonetici, 3 Resepsiyon, 4 Kat Gorevlisi)
-- ----------------------------------------------------------------------------
INSERT INTO personel (ad, soyad, gorev, telefon, eposta, ise_giris_tarihi, aktif) VALUES
('Selim',  'Kaya',    'YONETICI',      '05321000101', 'selim.kaya@otel.local',    '2022-03-01', TRUE),
('Mehmet', 'Demir',   'RESEPSIYON',    '05321000102', 'mehmet.demir@otel.local',  '2023-05-15', TRUE),
('Elif',   'Arslan',  'RESEPSIYON',    '05321000103', 'elif.arslan@otel.local',   '2024-01-10', TRUE),
('Burak',  'Sahin',   'RESEPSIYON',    '05321000104', 'burak.sahin@otel.local',   '2024-07-01', TRUE),
('Fatma',  'Yilmaz',  'KAT_GOREVLISI', '05321000105', 'fatma.yilmaz@otel.local',  '2022-08-20', TRUE),
('Hatice', 'Celik',   'KAT_GOREVLISI', '05321000106', 'hatice.celik@otel.local',  '2023-02-12', TRUE),
('Ayse',   'Koc',     'KAT_GOREVLISI', '05321000107', 'ayse.koc@otel.local',      '2023-11-05', TRUE),
('Zeliha', 'Aydin',   'KAT_GOREVLISI', '05321000108', 'zeliha.aydin@otel.local',  '2025-02-01', TRUE);

-- ----------------------------------------------------------------------------
-- 6. Misafirler (50 Benzersiz Misafir)
-- ----------------------------------------------------------------------------
INSERT INTO misafir (ad, soyad, tc_pasaport_no, telefon, eposta, dogum_tarihi) VALUES
('Zeynep',   'Kaya',      '10000000001', '05331000001', 'zeynep.kaya@mail.local',      '1995-04-12'),
('Ahmet',    'Yilmaz',    '10000000002', '05331000002', 'ahmet.yilmaz@mail.local',     '1988-09-23'),
('Merve',    'Demir',     '10000000003', '05331000003', 'merve.demir@mail.local',      '1992-01-17'),
('Emre',     'Celik',     '10000000004', '05331000004', 'emre.celik@mail.local',       '1990-06-30'),
('Seda',     'Sahin',     '10000000005', '05331000005', 'seda.sahin@mail.local',       '1997-11-08'),
('Can',      'Ozturk',    '10000000006', '05331000006', 'can.ozturk@mail.local',       '1985-03-19'),
('Ece',      'Aydin',     '10000000007', '05331000007', 'ece.aydin@mail.local',        '1999-07-25'),
('Murat',    'Ozdemir',   '10000000008', '05331000008', 'murat.ozdemir@mail.local',    '1983-12-03'),
('Gamze',    'Arslan',    '10000000009', '05331000009', 'gamze.arslan@mail.local',     '1994-05-14'),
('Kerem',    'Dogan',     '10000000010', '05331000010', 'kerem.dogan@mail.local',      '1991-08-21'),
('Irem',     'Kilic',     '10000000011', '05331000011', 'irem.kilic@mail.local',       '1996-02-09'),
('Oguz',     'Aslan',     '10000000012', '05331000012', 'oguz.aslan@mail.local',       '1987-10-11'),
('Buse',     'Cetin',     '10000000013', '05331000013', 'buse.cetin@mail.local',       '1998-03-27'),
('Tolga',    'Kara',      '10000000014', '05331000014', 'tolga.kara@mail.local',       '1984-06-15'),
('Derya',    'Koc',       '10000000015', '05331000015', 'derya.koc@mail.local',        '1993-09-02'),
('Serkan',   'Kurt',      '10000000016', '05331000016', 'serkan.kurt@mail.local',      '1986-01-28'),
('Ceren',    'Ozkan',     '10000000017', '05331000017', 'ceren.ozkan@mail.local',      '1995-12-19'),
('Kaan',     'Simsek',    '10000000018', '05331000018', 'kaan.simsek@mail.local',      '1992-07-07'),
('Pinar',    'Polat',     '10000000019', '05331000019', 'pinar.polat@mail.local',      '1989-11-24'),
('Baris',    'Korkmaz',   '10000000020', '05331000020', 'baris.korkmaz@mail.local',    '1990-04-04'),
('Selin',    'Erdogan',   '10000000021', '05331000021', 'selin.erdogan@mail.local',    '1997-08-16'),
('Umut',     'Yildiz',    '10000000022', '05331000022', 'umut.yildiz@mail.local',      '1991-05-29'),
('Ezgi',     'Yildirim',  '10000000023', '05331000023', 'ezgi.yildirim@mail.local',    '1994-10-06'),
('Volkan',   'Aksoy',     '10000000024', '05331000024', 'volkan.aksoy@mail.local',     '1982-02-13'),
('Melis',    'Gunes',     '10000000025', '05331000025', 'melis.gunes@mail.local',      '1998-06-22'),
('Tuna',     'Tekin',     '10000000026', '05331000026', 'tuna.tekin@mail.local',       '1993-01-10'),
('Asli',     'Bulut',     '10000000027', '05331000027', 'asli.bulut@mail.local',       '1996-09-18'),
('Hakan',    'Keskin',    '10000000028', '05331000028', 'hakan.keskin@mail.local',     '1981-07-01'),
('Nihan',    'Acar',      '10000000029', '05331000029', 'nihan.acar@mail.local',       '1990-03-15'),
('Sinan',    'Tas',       '10000000030', '05331000030', 'sinan.tas@mail.local',        '1987-12-27'),
('Burcu',    'Turan',     '10000000031', '05331000031', 'burcu.turan@mail.local',      '1995-05-05'),
('Onur',     'Coskun',    '10000000032', '05331000032', 'onur.coskun@mail.local',      '1989-08-12'),
('Gizem',    'Sari',      '10000000033', '05331000033', 'gizem.sari@mail.local',       '1994-02-20'),
('Cem',      'Karaca',    '10000000034', '05331000034', 'cem.karaca@mail.local',       '1986-11-14'),
('Tugba',    'Guler',     '10000000035', '05331000035', 'tugba.guler@mail.local',      '1992-04-28'),
('Arda',     'Kaplan',    '10000000036', '05331000036', 'arda.kaplan@mail.local',      '1999-01-03'),
('Yasemin',  'Eren',      '10000000037', '05331000037', 'yasemin.eren@mail.local',     '1991-10-09'),
('Furkan',   'Yalcin',    '10000000038', '05331000038', 'furkan.yalcin@mail.local',    '1997-06-11'),
('Hande',    'Avci',      '10000000039', '05331000039', 'hande.avci@mail.local',       '1993-03-23'),
('Deniz',    'Ozer',      '10000000040', '05331000040', 'deniz.ozer@mail.local',       '1988-07-17'),
('Leyla',    'Uzun',      '10000000041', '05331000041', 'leyla.uzun@mail.local',       '1996-12-08'),
('Berke',    'Metin',     '10000000042', '05331000042', 'berke.metin@mail.local',      '1994-04-19'),
('Cansu',    'Bal',       '10000000043', '05331000043', 'cansu.bal@mail.local',        '1998-09-26'),
('Ilker',    'Sen',       '10000000044', '05331000044', 'ilker.sen@mail.local',        '1985-05-02'),
('Damla',    'Unal',      '10000000045', '05331000045', 'damla.unal@mail.local',       '1992-11-30'),
('Koray',    'Erdem',     '10000000046', '05331000046', 'koray.erdem@mail.local',      '1989-01-21'),
('Sinem',    'Yavuz',     '10000000047', '05331000047', 'sinem.yavuz@mail.local',      '1995-08-04'),
('Mert',     'Cicek',     '10000000048', '05331000048', 'mert.cicek@mail.local',       '1991-02-15'),
('Ebru',     'Bayram',    '10000000049', '05331000049', 'ebru.bayram@mail.local',      '1990-10-13'),
('Alper',    'Kilicoglu', '10000000050', '05331000050', 'alper.kilicoglu@mail.local',  '1984-06-07');

-- ----------------------------------------------------------------------------
-- 7. Kullanicilar (1 Yonetici, 3 Resepsiyon, 10 Misafir - chk_kullanici_iliski uyumlu)
--    Demo hesaplarin duz metin sifresi: 123456 (BCrypt hash ile saklanir).
-- ----------------------------------------------------------------------------
INSERT INTO kullanici (kullanici_adi, sifre_hash, rol, misafir_id, personel_id, aktif) VALUES
('yonetici',        '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'YONETICI',   NULL, 1, TRUE),
('resepsiyon1',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'RESEPSIYON', NULL, 2, TRUE),
('resepsiyon2',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'RESEPSIYON', NULL, 3, TRUE),
('resepsiyon3',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'RESEPSIYON', NULL, 4, TRUE),
('zeynep.kaya',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    1,  NULL, TRUE),
('ahmet.yilmaz',    '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    2,  NULL, TRUE),
('merve.demir',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    3,  NULL, TRUE),
('emre.celik',      '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    4,  NULL, TRUE),
('seda.sahin',      '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    5,  NULL, TRUE),
('can.ozturk',      '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    6,  NULL, TRUE),
('ece.aydin',       '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    7,  NULL, TRUE),
('murat.ozdemir',   '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    8,  NULL, TRUE),
('gamze.arslan',    '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    9,  NULL, TRUE),
('kerem.dogan',     '$2a$10$9rTCbFoT2IrjtP3ElyCc2u7fJlZktBesQSDDrmGzJLGLCe5peMb4.', 'MISAFIR',    10, NULL, TRUE);

-- ----------------------------------------------------------------------------
-- 8. Ek Hizmetler Katalogu (8 Hizmet)
-- ----------------------------------------------------------------------------
INSERT INTO ek_hizmet (hizmet_adi, birim_fiyat, aciklama, aktif) VALUES
('Acik Bufe Kahvalti', 350.00,  'Kisi basi gunluk acik bufe kahvalti hizmeti.',       TRUE),
('Spa ve Hamam',       950.00,  'Sauna, buhar odasi ve Turk hamami gunluk girisi.',   TRUE),
('Otopark',            200.00,  'Gunluk kapali vale otopark hizmeti.',                TRUE),
('Oda Servisi',        450.00,  '24 saat odaya ozel menu servisi.',                   TRUE),
('Havaalani Transfer', 1200.00, 'Tek yon VIP havalimani transfer hizmeti.',           TRUE),
('Camasirhane',        300.00,  'Yikama ve utuleme paketi.',                          TRUE),
('Minibar Paketi',     500.00,  'Gunluk alkolsuz icecek ve atistirmalik paketi.',     TRUE),
('Gec Cikis',          800.00,  'Saat 16:00 ya kadar gec check-out imkani.',          TRUE);

-- ----------------------------------------------------------------------------
-- 9. Rezervasyon, Konaklama, Ek Hizmet, Odeme ve Temizlik Verileri
--    23 oda x 11 zaman dilimi = 253 cakismasiz rezervasyon.
--    02_triggers.sql tetikleyicileriyle tam uyumlu sekilde eklenir.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_seed_otel_verileri;

DELIMITER $$

CREATE PROCEDURE sp_seed_otel_verileri()
BEGIN
    DECLARE v_oda_id           INT DEFAULT 1;
    DECLARE v_slot             INT DEFAULT 1;
    DECLARE v_misafir_id       INT;
    DECLARE v_personel_id      INT;
    DECLARE v_kat_gorevlisi_id INT;
    DECLARE v_giris            DATE;
    DECLARE v_cikis            DATE;
    DECLARE v_gece             INT;
    DECLARE v_kisi             INT;
    DECLARE v_temel_fiyat      DECIMAL(10, 2);
    DECLARE v_tahmini_tutar    DECIMAL(10, 2);
    DECLARE v_rez_id           INT;
    DECLARE v_konaklama_id     INT;
    DECLARE v_hizmet_id        INT;
    DECLARE v_hizmet_fiyat     DECIMAL(10, 2);
    DECLARE v_ek_tutar         DECIMAL(10, 2);
    DECLARE v_odeme_turu       VARCHAR(10);

    WHILE v_oda_id <= 23 DO
        SELECT ot.temel_fiyat
          INTO v_temel_fiyat
          FROM oda o
          JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
         WHERE o.id = v_oda_id;

        -- Slot 1..9: Gecmis donem (CURDATE - 220 gun ile CURDATE - 70 gun arasi)
        SET v_slot = 1;
        WHILE v_slot <= 9 DO
            SET v_misafir_id = ((v_oda_id * 7 + v_slot * 3) MOD 50) + 1;
            SET v_personel_id = ((v_oda_id + v_slot) MOD 3) + 2;
            SET v_gece = 2 + ((v_oda_id + v_slot) MOD 3);
            SET v_kisi = 1 + ((v_oda_id + v_slot) MOD 2);
            SET v_giris = DATE_ADD(CURDATE(), INTERVAL (-220 + (v_slot - 1) * 18 + (v_oda_id MOD 3)) DAY);
            SET v_cikis = DATE_ADD(v_giris, INTERVAL v_gece DAY);
            SET v_tahmini_tutar = v_temel_fiyat * v_gece;

            IF ((v_oda_id + v_slot) MOD 7) = 0 THEN
                -- Yaklasik %14 iptal edilen gecmis rezervasyon
                INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
                VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'IPTAL', v_tahmini_tutar);
            ELSE
                -- Once ONAYLI rezervasyon ve check-in, sonra check-out + ek hizmet + odeme
                INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
                VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'ONAYLI', v_tahmini_tutar);
                SET v_rez_id = LAST_INSERT_ID();

                INSERT INTO konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, personel_id, notlar)
                VALUES (v_rez_id, TIMESTAMP(v_giris, '14:00:00'), NULL, v_personel_id, 'Standart check-in');
                SET v_konaklama_id = LAST_INSERT_ID();

                SET v_hizmet_id = ((v_oda_id + v_slot) MOD 8) + 1;
                SELECT birim_fiyat INTO v_hizmet_fiyat FROM ek_hizmet WHERE id = v_hizmet_id;

                INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat_anlik, tarih)
                VALUES (v_konaklama_id, v_hizmet_id, v_kisi, v_hizmet_fiyat, TIMESTAMP(v_giris, '18:30:00'));

                SET v_ek_tutar = v_hizmet_fiyat * v_kisi;

                IF (v_slot MOD 2) = 0 THEN
                    INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat_anlik, tarih)
                    VALUES (v_konaklama_id, 1, v_kisi, 350.00, TIMESTAMP(DATE_ADD(v_giris, INTERVAL 1 DAY), '09:00:00'));
                    SET v_ek_tutar = v_ek_tutar + (350.00 * v_kisi);
                END IF;

                UPDATE konaklama
                   SET gercek_cikis_zamani = TIMESTAMP(v_cikis, '11:00:00')
                 WHERE id = v_konaklama_id;

                SET v_odeme_turu = IF((v_oda_id + v_slot) MOD 3 = 0, 'NAKIT', 'KART');

                INSERT INTO odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi, aciklama)
                VALUES (v_konaklama_id, v_tahmini_tutar + v_ek_tutar, v_odeme_turu, TIMESTAMP(v_cikis, '11:10:00'), 'Check-out tahsilati');
            END IF;

            SET v_slot = v_slot + 1;
        END WHILE;

        -- Slot 10: Bugun ve aktif konaklama penceresi (vw_gunluk_giris_cikis icin veri)
        SET v_misafir_id = ((v_oda_id * 3 + 11) MOD 50) + 1;
        SET v_personel_id = (v_oda_id MOD 3) + 2;

        IF v_oda_id BETWEEN 1 AND 5 THEN
            -- Bugun check-out yapacak aktif konaklamalar
            SET v_giris = DATE_ADD(CURDATE(), INTERVAL -3 DAY);
            SET v_cikis = CURDATE();
            INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
            VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, 2, 'ONAYLI', v_temel_fiyat * 3);
            SET v_rez_id = LAST_INSERT_ID();

            INSERT INTO konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, personel_id, notlar)
            VALUES (v_rez_id, TIMESTAMP(v_giris, '14:15:00'), NULL, v_personel_id, 'Bugun cikis yapacak misafir');
            SET v_konaklama_id = LAST_INSERT_ID();

            INSERT INTO konaklama_hizmeti (konaklama_id, ek_hizmet_id, adet, birim_fiyat_anlik, tarih)
            VALUES (v_konaklama_id, 1, 2, 350.00, TIMESTAMP(DATE_ADD(v_giris, INTERVAL 1 DAY), '09:15:00'));

        ELSEIF v_oda_id BETWEEN 6 AND 10 THEN
            -- Bugun check-in yapmasi beklenen onayli rezervasyonlar
            SET v_giris = CURDATE();
            SET v_cikis = DATE_ADD(CURDATE(), INTERVAL 3 DAY);
            INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
            VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, 2, 'ONAYLI', v_temel_fiyat * 3);

        ELSEIF v_oda_id BETWEEN 11 AND 15 THEN
            -- Su an otelde konaklayan aktif misafirler
            SET v_giris = DATE_ADD(CURDATE(), INTERVAL -1 DAY);
            SET v_cikis = DATE_ADD(CURDATE(), INTERVAL 2 DAY);
            INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
            VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, 2, 'ONAYLI', v_temel_fiyat * 3);
            SET v_rez_id = LAST_INSERT_ID();

            INSERT INTO konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, personel_id, notlar)
            VALUES (v_rez_id, TIMESTAMP(v_giris, '15:00:00'), NULL, v_personel_id, 'Aktif konaklama');

        ELSE
            -- Yakin gelecek onayli rezervasyonlar
            SET v_giris = DATE_ADD(CURDATE(), INTERVAL 5 DAY);
            SET v_cikis = DATE_ADD(CURDATE(), INTERVAL 8 DAY);
            INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
            VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, 2, 'ONAYLI', v_temel_fiyat * 3);
        END IF;

        -- Slot 11: Ileri tarihli gelecek rezervasyonlar (CURDATE + 25 gun ve sonrasi)
        SET v_misafir_id = ((v_oda_id * 5 + 23) MOD 50) + 1;
        SET v_giris = DATE_ADD(CURDATE(), INTERVAL (25 + (v_oda_id MOD 5)) DAY);
        SET v_gece = 2 + (v_oda_id MOD 3);
        SET v_cikis = DATE_ADD(v_giris, INTERVAL v_gece DAY);

        INSERT INTO rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, toplam_tahmini_tutar)
        VALUES (
            v_misafir_id,
            v_oda_id,
            v_giris,
            v_cikis,
            2,
            IF(v_oda_id MOD 4 = 0, 'BEKLEMEDE', 'ONAYLI'),
            v_temel_fiyat * v_gece
        );

        -- Her oda icin 2 adet gecmis temizlik kaydi
        SET v_kat_gorevlisi_id = (v_oda_id MOD 4) + 5;
        INSERT INTO temizlik_kaydi (oda_id, personel_id, temizlik_tarihi, durum, notlar)
        VALUES
        (v_oda_id, v_kat_gorevlisi_id, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -14 DAY), '12:30:00'), 'TAMAMLANDI', 'Periyodik genel temizlik'),
        (v_oda_id, v_kat_gorevlisi_id, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -2 DAY),  '13:15:00'), 'TAMAMLANDI', 'Carsaf degisimi ve dezenfeksiyon');

        SET v_oda_id = v_oda_id + 1;
    END WHILE;

    -- 24 numarali bakim odasi icin son temizlik/kontrol kaydi
    INSERT INTO temizlik_kaydi (oda_id, personel_id, temizlik_tarihi, durum, notlar)
    VALUES (24, 5, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL -5 DAY), '10:00:00'), 'BEKLIYOR', 'Bakim sonrasi temizlik bekliyor');

    -- Aktif konaklamasi olmayan odalarin operasyonel durumlarini guncelle
    UPDATE oda SET durum = 'BOS'        WHERE id BETWEEN 6 AND 10;
    UPDATE oda SET durum = 'BOS'        WHERE id BETWEEN 16 AND 20;
    UPDATE oda SET durum = 'TEMIZLIKTE' WHERE id BETWEEN 21 AND 23;
    UPDATE oda SET durum = 'BAKIMDA'    WHERE id = 24;
END$$

DELIMITER ;

CALL sp_seed_otel_verileri();

DROP PROCEDURE IF EXISTS sp_seed_otel_verileri;

-- ----------------------------------------------------------------------------
-- 10. Dogrulama: Tum Tablolardaki Kayit Sayilari
-- ----------------------------------------------------------------------------
SELECT 'oda_tipi'          AS tablo_adi, COUNT(*) AS kayit_sayisi FROM oda_tipi
UNION ALL SELECT 'oda',               COUNT(*) FROM oda
UNION ALL SELECT 'sezon_fiyati',      COUNT(*) FROM sezon_fiyati
UNION ALL SELECT 'misafir',           COUNT(*) FROM misafir
UNION ALL SELECT 'personel',          COUNT(*) FROM personel
UNION ALL SELECT 'kullanici',         COUNT(*) FROM kullanici
UNION ALL SELECT 'ek_hizmet',         COUNT(*) FROM ek_hizmet
UNION ALL SELECT 'rezervasyon',       COUNT(*) FROM rezervasyon
UNION ALL SELECT 'konaklama',         COUNT(*) FROM konaklama
UNION ALL SELECT 'konaklama_hizmeti', COUNT(*) FROM konaklama_hizmeti
UNION ALL SELECT 'odeme',             COUNT(*) FROM odeme
UNION ALL SELECT 'temizlik_kaydi',    COUNT(*) FROM temizlik_kaydi
UNION ALL SELECT 'islem_log',         COUNT(*) FROM islem_log;
