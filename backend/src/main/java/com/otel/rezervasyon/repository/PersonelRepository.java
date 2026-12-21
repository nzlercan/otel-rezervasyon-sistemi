package com.otel.rezervasyon.repository;

import com.otel.rezervasyon.entity.Personel;
import com.otel.rezervasyon.entity.enums.PersonelGorev;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonelRepository extends JpaRepository<Personel, Integer> {

    Optional<Personel> findByEposta(String eposta);

    List<Personel> findByGorevAndAktifTrue(PersonelGorev gorev);
}
