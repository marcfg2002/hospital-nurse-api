package Cocky_Camel.hospital;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Una entrada del historial. No se modifica: si algo cambia, se añade otra. */
@Entity
@Table(name = "VISITAS")
public class Visit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	@Column(name = "PACIENTE_ID", nullable = false)
	private int patientId;

	/** Se copia el nombre para que el historial se entienda aunque la cuenta ya no exista. */
	@Column(name = "ENFERMERO", nullable = false, length = 80)
	private String nurseName;

	@Column(name = "FECHA", nullable = false)
	private LocalDateTime visitedAt;

	@Column(name = "MOTIVO", nullable = false, length = 200)
	private String reason;

	@Column(name = "OBSERVACIONES", nullable = false, length = 4000)
	private String notes;

	@Column(name = "TRATAMIENTO", nullable = false, length = 2000)
	private String treatment;

	@Column(name = "TEMPERATURA", precision = 3, scale = 1)
	private BigDecimal temperature;

	@Column(name = "PULSO")
	private Integer pulse;

	@Column(name = "SISTOLICA")
	private Integer systolic;

	@Column(name = "DIASTOLICA")
	private Integer diastolic;

	@Column(name = "OXIGENO")
	private Integer oxygen;

	protected Visit() {}

	public Visit(int patientId, String nurseName, LocalDateTime visitedAt, String reason, String notes, String treatment,
			BigDecimal temperature, Integer pulse, Integer systolic, Integer diastolic, Integer oxygen) {
		this.patientId = patientId;
		this.nurseName = nurseName;
		this.visitedAt = visitedAt;
		this.reason = reason;
		this.notes = notes;
		this.treatment = treatment;
		this.temperature = temperature;
		this.pulse = pulse;
		this.systolic = systolic;
		this.diastolic = diastolic;
		this.oxygen = oxygen;
	}

	public int getId() {
		return id;
	}

	public String getNurseName() {
		return nurseName;
	}

	public LocalDateTime getVisitedAt() {
		return visitedAt;
	}

	public String getReason() {
		return reason;
	}

	public String getNotes() {
		return notes;
	}

	public String getTreatment() {
		return treatment;
	}

	public BigDecimal getTemperature() {
		return temperature;
	}

	public Integer getPulse() {
		return pulse;
	}

	public Integer getSystolic() {
		return systolic;
	}

	public Integer getDiastolic() {
		return diastolic;
	}

	public Integer getOxygen() {
		return oxygen;
	}
}
