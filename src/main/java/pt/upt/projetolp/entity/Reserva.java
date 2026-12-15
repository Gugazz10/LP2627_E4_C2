package pt.upt.projetolp.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "reserva")
public class Reserva {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDateTime dataInicio;

	@Column(nullable = false)
	private LocalDateTime dataFim;

	@Column(nullable = false)
	private String estado = "ATIVA";
	
	@Column
	private String motivoCancelamento;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "utilizador_id", nullable = false)
	private Utilizador utilizador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "espaco_id")
	private Espaco espaco;

	@ManyToMany
	@JoinTable(name = "reserva_equipamento", joinColumns = @JoinColumn(name = "reserva_id"), inverseJoinColumns = @JoinColumn(name = "equipamento_id"))
	private List<Equipamento> equipamentos = new ArrayList<>();

	
	public Reserva() {
	}


	public Reserva(LocalDateTime dataInicio, LocalDateTime dataFim, Utilizador utilizador, Espaco espaco) {

		this.dataInicio = dataInicio;
		this.dataFim = dataFim;
		this.utilizador = utilizador;
		this.espaco = espaco;
		this.estado = "ATIVA";
	}


	public Long getId() {
		return id;
	}

	public LocalDateTime getDataInicio() {
		return dataInicio;
	}

	public LocalDateTime getDataFim() {
		return dataFim;
	}

	public String getEstado() {
		return estado;
	}

	public Utilizador getUtilizador() {
		return utilizador;
	}

	public Espaco getEspaco() {
		return espaco;
	}

	public List<Equipamento> getEquipamentos() {
		return equipamentos;
	}
	
	public String getMotivoCancelamento() {
	    return motivoCancelamento;
	}

	
	public void setDatas(LocalDateTime inicio, LocalDateTime fim) {

		this.dataInicio = inicio;
		this.dataFim = fim;
	}

	public void setEstado(String estado) {
	
	    this.estado = estado;
	}


	public void setUtilizador(Utilizador utilizador) {

		this.utilizador = utilizador;
	}

	public void setEspaco(Espaco espaco) {
		this.espaco = espaco;
	}



	public void addEquipamento(Equipamento equipamento) {

		if (!equipamentos.contains(equipamento)) {
			equipamentos.add(equipamento);
		}

		if (!equipamento.getReservas().contains(this)) {
			equipamento.getReservas().add(this);
		}
	}



	public void setEquipamentos(List<Equipamento> novos) {

		for (Equipamento equipamento : new ArrayList<>(equipamentos)) {

			equipamento.getReservas().remove(this);
		}

		equipamentos.clear();

		for (Equipamento equipamento : novos) {
			addEquipamento(equipamento);
		}
	}
	
	public void setMotivoCancelamento(String motivoCancelamento) {
	    this.motivoCancelamento = motivoCancelamento;
	}

	@Override
	public String toString() {

		return "Reserva [id=" + id + ", inicio=" + dataInicio + ", fim=" + dataFim + ", estado=" + estado + "]";
	}
}
