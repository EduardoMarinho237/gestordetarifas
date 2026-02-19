package com.projetoras.gestordetarifas.application.calculo.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.projetoras.gestordetarifas.application.calculo.entity.Calculo;

@Repository
public interface CalculoRepository extends JpaRepository<Calculo, Long> {

    Optional<Calculo> findByUuid(UUID uuid);

    @Query("SELECT c FROM Calculo c ORDER BY c.dataHoraCalculo DESC")
    Page<Calculo> findAllOrderByDataHoraCalculoDesc(Pageable pageable);

    @Query("SELECT c FROM Calculo c WHERE DATE(c.dataHoraCalculo) = DATE(:data) ORDER BY c.dataHoraCalculo DESC")
    Page<Calculo> findByDataHoraCalculo(@Param("data") Instant data, Pageable pageable);

    @Query("SELECT c FROM Calculo c WHERE c.categoria = :categoria ORDER BY c.dataHoraCalculo DESC")
    Page<Calculo> findByCategoria(@Param("categoria") String categoria, Pageable pageable);

    @Query("SELECT c FROM Calculo c WHERE c.categoria = :categoria ORDER BY c.dataHoraCalculo DESC")
    List<Calculo> findAllByCategoriaOrderByDataHoraCalculoDesc(@Param("categoria") String categoria);

    @Query("SELECT c FROM Calculo c WHERE c.tabelaTarifariaId = :tabelaId ORDER BY c.dataHoraCalculo DESC")
    Page<Calculo> findByTabelaTarifariaId(@Param("tabelaId") Long tabelaId, Pageable pageable);
}
