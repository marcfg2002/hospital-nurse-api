package Cocky_Camel.hospital;

import java.util.List;

import org.springframework.http.HttpStatus;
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

import Cocky_Camel.hospital.PatientDtos.PatientRequest;
import Cocky_Camel.hospital.PatientDtos.PatientResponse;
import Cocky_Camel.hospital.PatientDtos.VisitRequest;
import Cocky_Camel.hospital.PatientDtos.VisitResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/patient")
public class PatientController {

	private final PatientService patients;

	public PatientController(PatientService patients) {
		this.patients = patients;
	}

	@GetMapping
	public List<PatientResponse> list(@RequestParam(defaultValue = "") String name) {
		return patients.list(name);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PatientResponse create(@Valid @RequestBody PatientRequest request) {
		return patients.create(request);
	}

	@GetMapping("/{id}")
	public PatientResponse get(@PathVariable int id) {
		return patients.get(id);
	}

	@PutMapping("/{id}")
	public PatientResponse update(@PathVariable int id, @Valid @RequestBody PatientRequest request) {
		return patients.update(id, request);
	}

	@GetMapping("/{id}/visits")
	public List<VisitResponse> history(@PathVariable int id) {
		return patients.history(id);
	}

	@PostMapping("/{id}/visits")
	@ResponseStatus(HttpStatus.CREATED)
	public VisitResponse addVisit(@PathVariable int id, @RequestAttribute(SessionInterceptor.NURSE_ID) int me,
			@Valid @RequestBody VisitRequest request) {
		return patients.addVisit(id, me, request);
	}
}
