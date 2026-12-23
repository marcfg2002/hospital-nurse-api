package Cocky_Camel.hospital;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Integer> {

	List<Patient> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
