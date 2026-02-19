package com.projetoras.gestordetarifas.application.tabelatarifaria.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "faixa_consumo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaixaConsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private UUID uuid;

    @Column(nullable = false)
    private Integer inicio;

    @Column
    private Integer fim;

    @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_tarifa_id", nullable = false)
    private CategoriaTarifa categoriaTarifa;

    @Column(nullable = false)
    private Boolean visivel;

    @Column(name = "deletado_em")
    private Instant deletadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @PreUpdate
    public void preUpdate() {
        atualizadoEm = Instant.now();
        validarIntegridadeReferencial();
    }

    @PrePersist
    public void prePersist() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
        if (visivel == null) {
            visivel = true;
        }
        atualizadoEm = Instant.now();
        validarIntegridadeReferencial();
    }
    
    public boolean isVisivel() {
        return visivel != null && visivel;
    }

    private void validarIntegridadeReferencial() {
        if (categoriaTarifa == null) {
            throw new IllegalArgumentException("Faixa de consumo deve estar associada a uma categoria de tarifa");
        }
    }
}
