package Cocky_Camel.hospital;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Sesión abierta. Se guarda el hash del token, nunca el token. */
@Entity
@Table(name = "SESIONES")
public class Session {

	@Id
	@Column(name = "TOKEN_HASH", length = 64)
	private String tokenHash;

	@Column(name = "ENFERMERO_ID", nullable = false)
	private int nurseId;

	@Column(name = "CADUCA", nullable = false)
	private Instant expiresAt;

	protected Session() {}

	public Session(String tokenHash, int nurseId, Instant expiresAt) {
		this.tokenHash = tokenHash;
		this.nurseId = nurseId;
		this.expiresAt = expiresAt;
	}

	public int getNurseId() {
		return nurseId;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}
}
