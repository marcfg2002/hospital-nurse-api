package Cocky_Camel.hospital;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, String> {

	void deleteByNurseId(int nurseId);

	void deleteByExpiresAtBefore(Instant now);
}
