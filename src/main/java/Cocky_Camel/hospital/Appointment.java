package Cocky_Camel.hospital;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Una consulta en la agenda de un enfermero. */
@Entity
@Table(name = "CONSULTAS")
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Column(name = "ENFERMERO_ID", nullable = false)
	private int nurseId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "PACIENTE_ID", nullable = false)
	private Patient patient;

	@Column(name = "INICIO", nullable = false)
	private LocalDateTime startsAt;

	@Column(name = "FIN", nullable = false)
	private LocalDateTime endsAt;

	@Column(name = "MOTIVO", nullable = false, length = 200)
	private String reason;

	@Column(name = "ATENDIDA", nullable = false)
	private boolean done;

	protected Appointment() {}

	public Appointment(int nurseId, Patient patient, LocalDateTime startsAt, LocalDateTime endsAt, String reason) {
		this.nurseId = nurseId;
		update(patient, startsAt, endsAt, reason);
	}

	public final void update(Patient patient, LocalDateTime startsAt, LocalDateTime endsAt, String reason) {
		this.patient = patient;
		this.startsAt = startsAt;
		this.endsAt = endsAt;
		this.reason = reason;
	}

	public void markDone() {
		done = true;
	}

	public int getId() {
		return id;
	}

	public int getNurseId() {
		return nurseId;
	}

	public Patient getPatient() {
		return patient;
	}

	public LocalDateTime getStartsAt() {
		return startsAt;
	}

	public LocalDateTime getEndsAt() {
		return endsAt;
	}

	public String getReason() {
		return reason;
	}

	public boolean isDone() {
		return done;
	}
}
