package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MisafirRepository extends JpaRepository<Misafir, Integer> {

    Optional<Misafir> findByEposta(String eposta);

    Optional<Misafir> findByTcPasaportNo(String tcPasaportNo);

    List<Misafir> findBySoyadStartingWithIgnoreCaseOrderBySoyadAscAdAsc(String soyad);
}
