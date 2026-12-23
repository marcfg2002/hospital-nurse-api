package Cocky_Camel.hospital;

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
import org.springframework.web.server.ResponseStatusException;

import Cocky_Camel.hospital.NurseDtos.LoginRequest;
import Cocky_Camel.hospital.NurseDtos.LoginResponse;
import Cocky_Camel.hospital.NurseDtos.NurseResponse;
import Cocky_Camel.hospital.NurseDtos.RegisterRequest;
import Cocky_Camel.hospital.NurseDtos.UpdateRequest;
import Cocky_Camel.hospital.SessionInterceptor.NoSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/nurse")
public class NurseController {

	private final NurseService nurses;
	private final SessionService sessions;

	public NurseController(NurseService nurses, SessionService sessions) {
		this.nurses = nurses;
		this.sessions = sessions;
	}

	@NoSession
	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return nurses.login(request);
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(@RequestAttribute(SessionInterceptor.TOKEN) String token) {
		sessions.close(token);
	}

	@NoSession
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public NurseResponse register(@Valid @RequestBody RegisterRequest request) {
		return nurses.register(request);
	}

	@GetMapping
	public List<NurseResponse> list(@RequestParam(required = false) String name) {
		return nurses.list(name);
	}

	@GetMapping("/{id}")
	public NurseResponse get(@PathVariable int id) {
		return nurses.get(id);
	}

	@PutMapping("/{id}")
	public NurseResponse update(@PathVariable int id, @RequestAttribute(SessionInterceptor.NURSE_ID) int me,
			@Valid @RequestBody UpdateRequest request) {
		onlyOwn(id, me);
		return nurses.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable int id, @RequestAttribute(SessionInterceptor.NURSE_ID) int me) {
		onlyOwn(id, me);
		nurses.delete(id);
	}

	private static void onlyOwn(int id, int me) {
		if (id != me) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes cambiar tu propia cuenta.");
		}
	}
}
