package pt.upt.projetolp.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="avaria")
public class Avaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String estado = "ABERTA";

    @Column(nullable = false)
    private LocalDateTime dataRegisto;

    private LocalDateTime dataFecho;

    @ManyToOne
    @JoinColumn(name= "espaco_id")
    private Espaco espaco;

    @ManyToOne
    @JoinColumn(name= "equipamento_id")
    private Equipamento equipamento;

    @ManyToOne
    @JoinColumn(name = "utilizador_id", nullable = false)
    private Utilizador utilizador;

    public Avaria(){}

    public Avaria(String descricao, Espaco espaco, Equipamento equipamento, Utilizador utilizador){
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descricao obrigatoria");
        }

        if (utilizador == null) {
            throw new IllegalArgumentException("Utilizador obrigatorio");
        }


        if ((espaco == null && equipamento == null)
                || (espaco != null && equipamento != null)) {
            throw new IllegalArgumentException("Indique um espaco ou um equipamento");
        }

        this.descricao = descricao;
        this.espaco = espaco;
        this.equipamento = equipamento;
        this.utilizador = utilizador;
        this.estado = "ABERTA";
        this.dataRegisto = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getDataRegisto() {
        return dataRegisto;
    }

    public LocalDateTime getDataFecho() {
        return dataFecho;
    }

    public Espaco getEspaco() {
        return espaco;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public Utilizador getUtilizador() {
        return utilizador;
    }



    public void setEstado(String estado) {
        if (!"ABERTA".equals(estado) && !"FECHADA".equals(estado)){
            throw new IllegalArgumentException("Estado invalido");
        }
        this.estado = estado;
    }


    public void setDataFecho(LocalDateTime dataFecho) {
        this.dataFecho = dataFecho;
    }






}
