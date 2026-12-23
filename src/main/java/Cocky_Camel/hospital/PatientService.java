package Cocky_Camel.hospital;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import Cocky_Camel.hospital.PatientDtos.PatientRequest;
import Cocky_Camel.hospital.PatientDtos.PatientResponse;
import Cocky_Camel.hospital.PatientDtos.VisitRequest;
import Cocky_Camel.hospital.PatientDtos.VisitResponse;

@Service
public class PatientService {

	private final PatientRepository patients;
	private final VisitRepository visits;
	private final AppointmentRepository appointments;
	private final NurseRepository nurses;

	public PatientService(PatientRepository patients, VisitRepository visits, AppointmentRepository appointments, NurseRepository nurses) {
		this.patients = patients;
		this.visits = visits;
		this.appointments = appointments;
		this.nurses = nurses;
	}

	public List<PatientResponse> list(String name) {
		return patients.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim()).stream().map(PatientResponse::of).toList();
	}

	public PatientResponse get(int id) {
		return PatientResponse.of(find(id));
	}

	public PatientResponse create(PatientRequest r) {
		return PatientResponse.of(patients.save(new Patient(r.name().trim(), r.birthDate(), text(r.allergies()), text(r.background()))));
	}

	@Transactional
	public PatientResponse update(int id, PatientRequest r) {
		Patient patient = find(id);
		patient.update(r.name().trim(), r.birthDate(), text(r.allergies()), text(r.background()));
		return PatientResponse.of(patient);
	}

	public List<VisitResponse> history(int patientId) {
		find(patientId);
		return visits.findByPatientIdOrderByVisitedAtDescIdDesc(patientId).stream().map(VisitResponse::of).toList();
	}

	/** Añade la visita al historial y, si viene de la agenda, marca la consulta como atendida. */
	@Transactional
	public VisitResponse addVisit(int patientId, int nurseId, VisitRequest r) {
		find(patientId);
		if ((r.systolic() == null) != (r.diastolic() == null) || (r.systolic() != null && r.systolic() <= r.diastolic())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Revisa la tensión: hacen falta la máxima y la mínima.");
		}
		if (r.appointmentId() != null) {
			Appointment appointment = appointments.findByIdAndNurseId(r.appointmentId(), nurseId)
					.filter(a -> a.getPatient().getId() == patientId)
					.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa consulta."));
			if (appointment.isDone()) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Esa consulta ya está atendida.");
			}
			appointment.markDone();
		}
		String nurse = nurses.findById(nurseId).orElseThrow().getName();
		return VisitResponse.of(visits.save(new Visit(patientId, nurse, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
				r.reason().trim(), r.notes().trim(), text(r.treatment()), r.temperature(), r.pulse(), r.systolic(), r.diastolic(), r.oxygen())));
	}

	Patient find(int id) {
		return patients.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese paciente."));
	}

	private static String text(String value) {
		return value == null ? "" : value.trim();
	}
}
