package pt.upt.projetolp.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilizador")
public class Utilizador {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nome;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String tipo;

	@Column(nullable = false)
	private String estado = "ATIVO";

	@OneToMany(mappedBy = "utilizador")
	private List<Reserva> reservas = new ArrayList<>();

	
	public Utilizador() {
	}


	public Utilizador(String nome, String email, String tipo) {


		this.nome = nome;
		this.email = email;
		this.tipo = tipo;
		this.estado = "ATIVO";
	}



	public Long getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getEmail() {
		return email;
	}

	public String getTipo() {
		return tipo;
	}

	public String getEstado() {
		return estado;
	}

	public List<Reserva> getReservas() {
		return reservas;
	}



	public void setNome(String nome) {


		this.nome = nome;
	}

	public void setEmail(String email) {



		this.email = email;
	}

	public void setTipo(String tipo) {



		this.tipo = tipo;
	}

	public void setEstado(String estado) {



		this.estado = estado;
	}

	@Override
	public String toString() {

		return "Utilizador [id=" + id + ", nome=" + nome + ", email=" + email + ", tipo=" + tipo + ", estado=" + estado
				+ "]";
	}
}
