package com.projetoras.gestordetarifas.application.tabelatarifaria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.CategoriaTarifa;

@Repository
public interface CategoriaTarifaRepository extends JpaRepository<CategoriaTarifa, Long> {
}
