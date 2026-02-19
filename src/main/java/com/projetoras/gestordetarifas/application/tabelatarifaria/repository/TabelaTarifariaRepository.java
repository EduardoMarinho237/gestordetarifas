package com.projetoras.gestordetarifas.application.tabelatarifaria.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.projetoras.gestordetarifas.application.tabelatarifaria.entity.TabelaTarifaria;
import com.projetoras.gestordetarifas.domain.enums.CategoriaEnum;

import jakarta.persistence.LockModeType;

@Repository
public interface TabelaTarifariaRepository extends JpaRepository<TabelaTarifaria, Long> {

    Optional<TabelaTarifaria> findByUuidAndVisivelTrue(UUID uuid);

    List<TabelaTarifaria> findAllByVisivelTrue(Sort sort);

    Page<TabelaTarifaria> findAllByVisivelTrue(Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :hoje AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) " +
           "ORDER BY t.vigenciaInicio DESC")
    List<TabelaTarifaria> findTabelasVigentes(@Param("hoje") LocalDate hoje);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :hoje AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    List<TabelaTarifaria> findTabelasVigentesPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :hoje AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) " +
           "ORDER BY t.vigenciaInicio DESC")
    Page<TabelaTarifaria> findTabelasVigentes(@Param("hoje") LocalDate hoje, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :hoje AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Page<TabelaTarifaria> findTabelasVigentesPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :hoje AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio ASC")
    Optional<TabelaTarifaria> findTabelaVigentePorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :dataReferencia AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :dataReferencia) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Optional<TabelaTarifaria> findTabelaAtivaPorCategoriaComLock(
            @Param("dataReferencia") LocalDate dataReferencia,
            @Param("categoria") CategoriaEnum categoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.uuid <> :uuidExcluida AND " +
           "t.vigenciaInicio <= :dataReferencia AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :dataReferencia) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Optional<TabelaTarifaria> findTabelaAtivaPorCategoriaComLockExcluindoUuid(
            @Param("dataReferencia") LocalDate dataReferencia,
            @Param("categoria") CategoriaEnum categoria,
            @Param("uuidExcluida") UUID uuidExcluida);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio <= :dataReferencia AND (t.vigenciaFim IS NULL OR t.vigenciaFim >= :dataReferencia) AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Optional<TabelaTarifaria> findTabelaAtivaPorCategoria(
            @Param("dataReferencia") LocalDate dataReferencia,
            @Param("categoria") CategoriaEnum categoria);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    List<TabelaTarifaria> findAllPorCategoria(@Param("categoria") CategoriaEnum categoria);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Page<TabelaTarifaria> findAllPorCategoria(@Param("categoria") CategoriaEnum categoria, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "(t.vigenciaFim IS NULL OR t.vigenciaFim >= :hoje) " +
           "ORDER BY t.vigenciaInicio DESC")
    List<TabelaTarifaria> findTabelasAtivas(@Param("hoje") LocalDate hoje);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaFim IS NOT NULL AND t.vigenciaFim < :hoje " +
           "ORDER BY t.vigenciaFim DESC")
    List<TabelaTarifaria> findTabelasPassadas(@Param("hoje") LocalDate hoje);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaFim IS NOT NULL AND t.vigenciaFim < :hoje AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaFim DESC")
    List<TabelaTarifaria> findTabelasPassadasPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaFim IS NOT NULL AND t.vigenciaFim < :hoje " +
           "ORDER BY t.vigenciaFim DESC")
    Page<TabelaTarifaria> findTabelasPassadas(@Param("hoje") LocalDate hoje, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaFim IS NOT NULL AND t.vigenciaFim < :hoje AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaFim DESC")
    Page<TabelaTarifaria> findTabelasPassadasPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio > :hoje " +
           "ORDER BY t.vigenciaInicio ASC")
    List<TabelaTarifaria> findTabelasFuturas(@Param("hoje") LocalDate hoje);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio > :hoje AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio ASC")
    List<TabelaTarifaria> findTabelasFuturasPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio > :hoje " +
           "ORDER BY t.vigenciaInicio ASC")
    Page<TabelaTarifaria> findTabelasFuturas(@Param("hoje") LocalDate hoje, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "t.vigenciaInicio > :hoje AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio ASC")
    Page<TabelaTarifaria> findTabelasFuturasPorCategoria(@Param("hoje") LocalDate hoje, @Param("categoria") CategoriaEnum categoria, Pageable pageable);

    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Optional<TabelaTarifaria> findUltimaTabelaPorCategoria(@Param("categoria") CategoriaEnum categoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "EXISTS (SELECT 1 FROM t.categorias c WHERE c.categoria = :categoria) " +
           "ORDER BY t.vigenciaInicio DESC")
    Optional<TabelaTarifaria> findUltimaTabelaPorCategoriaComLock(@Param("categoria") CategoriaEnum categoria);

    @Query("SELECT COUNT(t) > 0 FROM TabelaTarifaria t WHERE " +
           "t.visivel = true AND " +
           "(CAST(:uuidExcluida AS text) IS NULL OR t.uuid <> :uuidExcluida) AND " +
           "(CAST(:vigenciaFim AS text) IS NULL OR t.vigenciaInicio <= :vigenciaFim) AND " +
           "(t.vigenciaFim IS NULL OR t.vigenciaFim >= :vigenciaInicio)")
    boolean existsSobreposicaoVigenciaTabela(
            @Param("vigenciaInicio") LocalDate vigenciaInicio,
            @Param("vigenciaFim") LocalDate vigenciaFim,
            @Param("uuidExcluida") UUID uuidExcluida);
}
