package Cocky_Camel.hospital;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import Cocky_Camel.hospital.NurseDtos.RegisterRequest;
import Cocky_Camel.hospital.PatientDtos.AppointmentRequest;

/** Personas inventadas para probar la app sin MySQL. Entra con aina.soler y camello123 */
@Component
@Profile("demo")
public class DemoData implements CommandLineRunner {

	private final NurseService nurses;
	private final PatientRepository patients;
	private final VisitRepository visits;
	private final AppointmentService agenda;

	public DemoData(NurseService nurses, PatientRepository patients, VisitRepository visits, AppointmentService agenda) {
		this.nurses = nurses;
		this.patients = patients;
		this.visits = visits;
		this.agenda = agenda;
	}

	@Override
	public void run(String... args) {
		List<Integer> team = List.of("Aina Soler", "Adrià Mas", "Biel Roca", "Carla Pons", "Dídac Vila", "Emma Font").stream()
				.map(name -> nurses.register(new RegisterRequest(name, user(name), "camello123")).id()).toList();

		int marta = patient("Marta Vidal", "1958-03-14", "Penicilina", "Hipertensión");
		int joan = patient("Joan Puig", "1990-11-02", "", "");
		int rosa = patient("Rosa Camps", "1946-07-21", "Látex", "Diabetes tipo 2");
		int nil = patient("Nil Ferrer", "2015-05-09", "Frutos secos", "Asma");
		patient("Olga Riera", "1983-01-30", "", "Migrañas");

		LocalDateTime now = LocalDate.now().atTime(10, 0);
		visits.save(new Visit(marta, "Biel Roca", now.minusDays(92), "Control de tensión", "Tensión alta. Dice que algunos días olvida la pastilla.",
				"Repasar con ella el pastillero semanal.", new BigDecimal("36.4"), 78, 158, 94, 97));
		visits.save(new Visit(marta, "Aina Soler", now.minusDays(31), "Control de tensión", "Más estable. Ya no se salta tomas.",
				"Seguir igual y volver en un mes.", new BigDecimal("36.5"), 74, 138, 84, 98));
		visits.save(new Visit(rosa, "Aina Soler", now.minusDays(7), "Cura del pie", "La herida evoluciona bien, sin signos de infección.",
				"Cambiar el apósito cada dos días.", new BigDecimal("36.7"), 80, 132, 78, 96));

		LocalDate today = LocalDate.now();
		int aina = team.get(0);
		agenda.create(aina, new AppointmentRequest(marta, today.atTime(9, 0), 20, "Control de tensión"));
		agenda.create(aina, new AppointmentRequest(rosa, today.atTime(9, 30), 30, "Cura del pie"));
		agenda.create(aina, new AppointmentRequest(nil, today.atTime(11, 0), 20, "Revisión del inhalador"));
		agenda.create(aina, new AppointmentRequest(joan, today.plusDays(1).atTime(10, 0), 15, "Quitar puntos"));
	}

	private int patient(String name, String birthDate, String allergies, String background) {
		return patients.save(new Patient(name, LocalDate.parse(birthDate), allergies, background)).getId();
	}

	private static String user(String name) {
		return Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().replace(' ', '.');
	}
}
