package com.projetoras.gestordetarifas.application.calculo.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "calculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Calculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uuid", nullable = false, unique = true)
    private UUID uuid;

    @Column(name = "consumo_informado", nullable = false)
    private Integer consumoInformado;

    @Column(name = "categoria", nullable = false, length = 50)
    private String categoria;

    @Column(name = "tabela_tarifaria_id", nullable = false)
    private Long tabelaTarifariaId;

    @Column(name = "tabela_tarifaria_uuid", nullable = false)
    private UUID tabelaTarifariaUuid;

    @Column(name = "data_hora_calculo", nullable = false)
    private Instant dataHoraCalculo;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @ElementCollection
    @CollectionTable(name = "calculo_detalhe_faixa", joinColumns = @JoinColumn(name = "calculo_id"))
    @OrderColumn(name = "ordem")
    private List<DetalheFaixaCalculo> detalhes;

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetalheFaixaCalculo {

        @Column(name = "inicio_faixa", nullable = false)
        private Integer inicioFaixa;

        @Column(name = "fim_faixa")
        private Integer fimFaixa;

        @Column(name = "consumo_na_faixa", nullable = false)
        private Integer consumoNaFaixa;

        @Column(name = "valor_unitario", nullable = false, precision = 10, scale = 2)
        private BigDecimal valorUnitario;

        @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
        private BigDecimal subtotal;
    }
}
