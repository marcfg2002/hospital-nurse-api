package Cocky_Camel.hospital;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import Cocky_Camel.hospital.PatientDtos.AppointmentRequest;
import Cocky_Camel.hospital.PatientDtos.AppointmentResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

	private final AppointmentService appointments;

	public AppointmentController(AppointmentService appointments) {
		this.appointments = appointments;
	}

	/** Las consultas de quien pregunta, del día «from» al día «to», ambos incluidos. */
	@GetMapping
	public List<AppointmentResponse> agenda(@RequestAttribute(SessionInterceptor.NURSE_ID) int me,
			@RequestParam LocalDate from, @RequestParam LocalDate to) {
		return appointments.agenda(me, from, to);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AppointmentResponse create(@RequestAttribute(SessionInterceptor.NURSE_ID) int me, @Valid @RequestBody AppointmentRequest request) {
		return appointments.create(me, request);
	}

	@PutMapping("/{id}")
	public AppointmentResponse update(@RequestAttribute(SessionInterceptor.NURSE_ID) int me, @PathVariable int id,
			@Valid @RequestBody AppointmentRequest request) {
		return appointments.update(me, id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cancel(@RequestAttribute(SessionInterceptor.NURSE_ID) int me, @PathVariable int id) {
		appointments.cancel(me, id);
	}
}
