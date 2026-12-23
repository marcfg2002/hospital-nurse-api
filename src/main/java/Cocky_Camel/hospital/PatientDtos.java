package Cocky_Camel.hospital;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/** Lo que entra y sale por la API sobre pacientes, consultas y visitas. */
public final class PatientDtos {

	private PatientDtos() {}

	public record PatientRequest(
			@NotBlank(message = "Escribe el nombre.") @Size(max = 80, message = "El nombre es demasiado largo.") String name,
			@NotNull(message = "Indica la fecha de nacimiento.") @PastOrPresent(message = "La fecha de nacimiento no puede ser futura.") LocalDate birthDate,
			@Size(max = 500, message = "Las alergias no pueden pasar de 500 caracteres.") String allergies,
			@Size(max = 2000, message = "Los antecedentes no pueden pasar de 2000 caracteres.") String background) {}

	public record PatientResponse(int id, String name, LocalDate birthDate, String allergies, String background) {
		static PatientResponse of(Patient p) {
			return new PatientResponse(p.getId(), p.getName(), p.getBirthDate(), p.getAllergies(), p.getBackground());
		}
	}

	public record AppointmentRequest(
			@NotNull(message = "Elige un paciente.") Integer patientId,
			@NotNull(message = "Indica el día y la hora.") LocalDateTime startsAt,
			@NotNull(message = "Indica la duración.") @Min(value = 5, message = "La consulta dura 5 minutos como mínimo.") @Max(value = 240, message = "La consulta dura 4 horas como máximo.") Integer minutes,
			@NotBlank(message = "Escribe el motivo.") @Size(max = 200, message = "El motivo es demasiado largo.") String reason) {}

	public record AppointmentResponse(int id, int patientId, String patientName, LocalDateTime startsAt, long minutes,
			String reason, boolean done) {
		static AppointmentResponse of(Appointment a) {
			return new AppointmentResponse(a.getId(), a.getPatient().getId(), a.getPatient().getName(), a.getStartsAt(),
					ChronoUnit.MINUTES.between(a.getStartsAt(), a.getEndsAt()), a.getReason(), a.isDone());
		}
	}

	/** Las constantes son opcionales. Los límites solo frenan errores al teclear. */
	public record VisitRequest(
			Integer appointmentId,
			@NotBlank(message = "Escribe el motivo.") @Size(max = 200, message = "El motivo es demasiado largo.") String reason,
			@NotBlank(message = "Escribe qué tenía el paciente.") @Size(max = 4000, message = "Las observaciones son demasiado largas.") String notes,
			@Size(max = 2000, message = "El tratamiento es demasiado largo.") String treatment,
			@DecimalMin(value = "25", message = "Revisa la temperatura.") @DecimalMax(value = "45", message = "Revisa la temperatura.") @Digits(integer = 2, fraction = 1, message = "Revisa la temperatura.") BigDecimal temperature,
			@Min(value = 20, message = "Revisa el pulso.") @Max(value = 300, message = "Revisa el pulso.") Integer pulse,
			@Min(value = 40, message = "Revisa la tensión.") @Max(value = 300, message = "Revisa la tensión.") Integer systolic,
			@Min(value = 20, message = "Revisa la tensión.") @Max(value = 200, message = "Revisa la tensión.") Integer diastolic,
			@Min(value = 40, message = "Revisa el oxígeno.") @Max(value = 100, message = "Revisa el oxígeno.") Integer oxygen) {}

	public record VisitResponse(int id, String nurseName, LocalDateTime visitedAt, String reason, String notes, String treatment,
			BigDecimal temperature, Integer pulse, Integer systolic, Integer diastolic, Integer oxygen) {
		static VisitResponse of(Visit v) {
			return new VisitResponse(v.getId(), v.getNurseName(), v.getVisitedAt(), v.getReason(), v.getNotes(), v.getTreatment(),
					v.getTemperature(), v.getPulse(), v.getSystolic(), v.getDiastolic(), v.getOxygen());
		}
	}
}
