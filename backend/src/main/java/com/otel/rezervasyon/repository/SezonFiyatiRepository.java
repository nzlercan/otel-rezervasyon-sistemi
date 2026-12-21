package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Integer> {

    List<SezonFiyati> findByOdaTipiIdOrderByBaslangicTarihiAsc(Integer odaTipiId);

    List<SezonFiyati> findByOdaTipiIdAndBaslangicTarihiLessThanEqualAndBitisTarihiGreaterThanEqual(
            Integer odaTipiId,
            LocalDate tarih1,
            LocalDate tarih2
    );
}
