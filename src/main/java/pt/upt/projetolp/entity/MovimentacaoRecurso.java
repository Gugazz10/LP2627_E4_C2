package pt.upt.projetolp.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "movimentacao_recurso")
public class MovimentacaoRecurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @ManyToOne
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;

    @Column(nullable = false)
    private LocalDateTime dataLevantamento;

    private LocalDateTime dataDevolucao;

    private String danosPreExistentes;
    @Column(nullable = false)
    private boolean estadoConfirmado = false;

    public MovimentacaoRecurso() {
    }

    public MovimentacaoRecurso(Reserva reserva,
                              Equipamento equipamento,
                              LocalDateTime dataLevantamento) {
        this.reserva = reserva;
        this.equipamento = equipamento;
        this.dataLevantamento = dataLevantamento;
    }

    public Long getId() {
        return id;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDateTime getDataLevantamento() {
        return dataLevantamento;
    }

    public LocalDateTime getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDateTime dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public String getDanosPreExistentes() {
        return danosPreExistentes;
    }

    public void setDanosPreExistentes(String danosPreExistentes) {
        this.danosPreExistentes = danosPreExistentes;
    }

    public boolean isEstadoConfirmado() {
        return estadoConfirmado;
    }

    public void setEstadoConfirmado(boolean estadoConfirmado) {
        this.estadoConfirmado = estadoConfirmado;
    }
}
