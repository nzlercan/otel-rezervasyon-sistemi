package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EkHizmetRepository extends JpaRepository<EkHizmet, Integer> {

    Optional<EkHizmet> findByHizmetAdi(String hizmetAdi);

    List<EkHizmet> findByAktifTrueOrderByHizmetAdiAsc();
}
