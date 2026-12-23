package Cocky_Camel.hospital;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PACIENTES")
public class Patient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Column(name = "NOMBRE", nullable = false, length = 80)
	private String name;

	@Column(name = "NACIMIENTO", nullable = false)
	private LocalDate birthDate;

	@Column(name = "ALERGIAS", nullable = false, length = 500)
	private String allergies;

	@Column(name = "ANTECEDENTES", nullable = false, length = 2000)
	private String background;

	protected Patient() {}

	public Patient(String name, LocalDate birthDate, String allergies, String background) {
		update(name, birthDate, allergies, background);
	}

	public final void update(String name, LocalDate birthDate, String allergies, String background) {
		this.name = name;
		this.birthDate = birthDate;
		this.allergies = allergies;
		this.background = background;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public LocalDate getBirthDate() {
		return birthDate;
	}

	public String getAllergies() {
		return allergies;
	}

	public String getBackground() {
		return background;
	}
}
