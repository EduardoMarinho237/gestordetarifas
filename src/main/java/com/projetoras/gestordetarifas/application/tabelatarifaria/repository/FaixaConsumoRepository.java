package com.projetoras.gestordetarifas.application.tabelatarifaria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.FaixaConsumo;

@Repository
public interface FaixaConsumoRepository extends JpaRepository<FaixaConsumo, Long> {
}
