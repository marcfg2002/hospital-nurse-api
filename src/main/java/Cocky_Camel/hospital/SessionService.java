package Cocky_Camel.hospital;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {

	private static final Duration DURATION = Duration.ofHours(12);

	private final SessionRepository sessions;
	private final SecureRandom random = new SecureRandom();

	public SessionService(SessionRepository sessions) {
		this.sessions = sessions;
	}

	/** Abre una sesión y devuelve su token. */
	@Transactional
	public String open(int nurseId) {
		sessions.deleteByExpiresAtBefore(Instant.now());
		byte[] bytes = new byte[32];
		random.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		sessions.save(new Session(hash(token), nurseId, Instant.now().plus(DURATION)));
		return token;
	}

	public Optional<Integer> nurseId(String token) {
		return sessions.findById(hash(token)).filter(s -> s.getExpiresAt().isAfter(Instant.now())).map(Session::getNurseId);
	}

	@Transactional
	public void close(String token) {
		sessions.deleteById(hash(token));
	}

	@Transactional
	public void closeAll(int nurseId) {
		sessions.deleteByNurseId(nurseId);
	}

	private static String hash(String token) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
