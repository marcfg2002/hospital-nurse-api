package Cocky_Camel.hospital;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

	@Query("select a from Appointment a join fetch a.patient where a.nurseId = :nurseId and a.startsAt >= :from and a.startsAt < :to order by a.startsAt")
	List<Appointment> agenda(int nurseId, LocalDateTime from, LocalDateTime to);

	@Query("select count(a) > 0 from Appointment a where a.nurseId = :nurseId and a.id <> :except and a.startsAt < :end and a.endsAt > :start")
	boolean overlaps(int nurseId, LocalDateTime start, LocalDateTime end, int except);

	/** La agenda de otro enfermero no existe para quien pregunta. */
	Optional<Appointment> findByIdAndNurseId(int id, int nurseId);

	void deleteByNurseId(int nurseId);
}
