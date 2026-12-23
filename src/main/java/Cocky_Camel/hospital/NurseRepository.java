package Cocky_Camel.hospital;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NurseRepository extends JpaRepository<Nurse, Integer> {

	List<Nurse> findAllByOrderByNameAsc();

	List<Nurse> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

	Optional<Nurse> findFirstByUserIgnoreCase(String user);
}
