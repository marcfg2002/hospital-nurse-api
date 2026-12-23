package Cocky_Camel.hospital;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import Cocky_Camel.hospital.PatientDtos.AppointmentRequest;
import Cocky_Camel.hospital.PatientDtos.AppointmentResponse;

/** La agenda. Cada enfermero ve y cambia solo la suya. */
@Service
public class AppointmentService {

	private final AppointmentRepository appointments;
	private final PatientService patients;

	public AppointmentService(AppointmentRepository appointments, PatientService patients) {
		this.appointments = appointments;
		this.patients = patients;
	}

	@Transactional(readOnly = true)
	public List<AppointmentResponse> agenda(int nurseId, LocalDate from, LocalDate to) {
		return appointments.agenda(nurseId, from.atStartOfDay(), to.plusDays(1).atStartOfDay()).stream().map(AppointmentResponse::of).toList();
	}

	@Transactional
	public AppointmentResponse create(int nurseId, AppointmentRequest r) {
		LocalDateTime end = freeUntil(nurseId, r, 0);
		return AppointmentResponse.of(appointments.save(new Appointment(nurseId, patients.find(r.patientId()), r.startsAt(), end, r.reason().trim())));
	}

	@Transactional
	public AppointmentResponse update(int nurseId, int id, AppointmentRequest r) {
		Appointment appointment = findPending(nurseId, id);
		appointment.update(patients.find(r.patientId()), r.startsAt(), freeUntil(nurseId, r, id), r.reason().trim());
		return AppointmentResponse.of(appointment);
	}

	@Transactional
	public void cancel(int nurseId, int id) {
		appointments.delete(findPending(nurseId, id));
	}

	private LocalDateTime freeUntil(int nurseId, AppointmentRequest r, int except) {
		LocalDateTime end = r.startsAt().plusMinutes(r.minutes());
		if (appointments.overlaps(nurseId, r.startsAt(), end, except)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tienes otra consulta a esa hora.");
		}
		return end;
	}

	private Appointment findPending(int nurseId, int id) {
		Appointment appointment = appointments.findByIdAndNurseId(id, nurseId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa consulta."));
		if (appointment.isDone()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Esa consulta ya está atendida.");
		}
		return appointment;
	}
}
