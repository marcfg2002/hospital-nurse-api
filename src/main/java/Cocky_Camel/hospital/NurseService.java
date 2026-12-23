package Cocky_Camel.hospital;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import Cocky_Camel.hospital.NurseDtos.LoginRequest;
import Cocky_Camel.hospital.NurseDtos.LoginResponse;
import Cocky_Camel.hospital.NurseDtos.NurseResponse;
import Cocky_Camel.hospital.NurseDtos.RegisterRequest;
import Cocky_Camel.hospital.NurseDtos.UpdateRequest;

@Service
public class NurseService {

	private final NurseRepository nurses;
	private final SessionService sessions;
	private final AppointmentRepository appointments;
	private final PasswordEncoder encoder;

	public NurseService(NurseRepository nurses, SessionService sessions, AppointmentRepository appointments, PasswordEncoder encoder) {
		this.nurses = nurses;
		this.sessions = sessions;
		this.appointments = appointments;
		this.encoder = encoder;
	}

	public List<NurseResponse> list(String name) {
		List<Nurse> found = name == null || name.isBlank() ? nurses.findAllByOrderByNameAsc()
				: nurses.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim());
		return found.stream().map(NurseResponse::of).toList();
	}

	public NurseResponse get(int id) {
		return NurseResponse.of(find(id));
	}

	public NurseResponse register(RegisterRequest request) {
		if (nurses.findFirstByUserIgnoreCase(request.user()).isPresent()) {
			throw userTaken();
		}
		try {
			return NurseResponse.of(nurses.saveAndFlush(
					new Nurse(request.name().trim(), request.user(), encoder.encode(request.password()))));
		} catch (DataIntegrityViolationException e) {
			// Dos registros a la vez con el mismo usuario
			throw userTaken();
		}
	}

	@Transactional
	public LoginResponse login(LoginRequest request) {
		Nurse nurse = nurses.findFirstByUserIgnoreCase(request.user().trim())
				.filter(n -> matches(n, request.password()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos."));
		if (!isEncoded(nurse)) {
			nurse.setPassword(encoder.encode(request.password()));
		}
		return new LoginResponse(sessions.open(nurse.getId()), NurseResponse.of(nurse));
	}

	@Transactional
	public NurseResponse update(int id, UpdateRequest request) {
		Nurse nurse = find(id);
		nurse.setName(request.name().trim());
		if (request.newPassword() != null) {
			if (request.currentPassword() == null || !matches(nurse, request.currentPassword())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta.");
			}
			nurse.setPassword(encoder.encode(request.newPassword()));
		}
		return NurseResponse.of(nurse);
	}

	/** Se va su agenda; lo que escribió en los historiales se queda. */
	@Transactional
	public void delete(int id) {
		nurses.delete(find(id));
		appointments.deleteByNurseId(id);
		sessions.closeAll(id);
	}

	private Nurse find(int id) {
		return nurses.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese enfermero."));
	}

	/** Las cuentas antiguas tienen la contraseña sin cifrar: se cifra la primera vez que entran. */
	private boolean matches(Nurse nurse, String password) {
		return isEncoded(nurse) ? encoder.matches(password, nurse.getPassword()) : nurse.getPassword().equals(password);
	}

	private static boolean isEncoded(Nurse nurse) {
		return nurse.getPassword().matches("\\$2[aby]\\$\\d\\d\\$.{53}");
	}

	private static ResponseStatusException userTaken() {
		return new ResponseStatusException(HttpStatus.CONFLICT, "Ese usuario ya existe. Prueba con otro.");
	}
}
