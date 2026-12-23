package Cocky_Camel.hospital;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Lo que entra y sale por la API. La contraseña solo entra. */
public final class NurseDtos {

	private static final String USER_PATTERN = "[A-Za-z0-9._-]{3,30}";
	private static final String USER_MESSAGE = "El usuario debe tener entre 3 y 30 letras, números, puntos o guiones.";
	// BCrypt solo usa los primeros 72 bytes
	private static final int MAX_PASSWORD = 60;
	private static final String PASSWORD_MESSAGE = "La contraseña debe tener entre 8 y 60 caracteres.";

	private NurseDtos() {}

	public record NurseResponse(int id, String name, String user) {
		static NurseResponse of(Nurse nurse) {
			return new NurseResponse(nurse.getId(), nurse.getName(), nurse.getUser());
		}
	}

	public record LoginRequest(@NotBlank(message = "Escribe tu usuario.") String user,
			@NotBlank(message = "Escribe tu contraseña.") String password) {}

	public record LoginResponse(String token, NurseResponse nurse) {}

	public record RegisterRequest(
			@NotBlank(message = "Escribe el nombre.") @Size(max = 80, message = "El nombre es demasiado largo.") String name,
			@NotBlank(message = USER_MESSAGE) @Pattern(regexp = USER_PATTERN, message = USER_MESSAGE) String user,
			@NotBlank(message = PASSWORD_MESSAGE) @Size(min = 8, max = MAX_PASSWORD, message = PASSWORD_MESSAGE) String password) {}

	/** Sin newPassword se conserva la contraseña; para cambiarla hay que dar la actual. */
	public record UpdateRequest(
			@NotBlank(message = "Escribe el nombre.") @Size(max = 80, message = "El nombre es demasiado largo.") String name,
			String currentPassword,
			@Size(min = 8, max = MAX_PASSWORD, message = PASSWORD_MESSAGE) String newPassword) {}

	public record ErrorResponse(String message) {}
}
