package Cocky_Camel.hospital;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/** La API entera, con base de datos en memoria. */
@SpringBootTest
@AutoConfigureMockMvc
class NurseApiTest {

	@Autowired MockMvc mvc;
	@Autowired NurseRepository nurses;
	@Autowired SessionRepository sessions;
	@Autowired PatientRepository patients;
	@Autowired VisitRepository visits;
	@Autowired AppointmentRepository appointments;
	@Autowired JdbcTemplate jdbc;

	private int laura;
	private int pau;

	@BeforeEach
	void setUp() throws Exception {
		appointments.deleteAll();
		visits.deleteAll();
		patients.deleteAll();
		sessions.deleteAll();
		nurses.deleteAll();
		laura = register("Laura Gil", "laura");
		pau = register("Pau Serra", "pau");
	}

	private int register(String name, String user) throws Exception {
		String body = send(post("/nurse"), null, "{'name':'%s','user':'%s','password':'secreta123'}".formatted(name, user))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private ResultActions send(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
		if (token != null) request.header("Authorization", "Bearer " + token);
		if (json != null) request.contentType(MediaType.APPLICATION_JSON).content(json.replace('\'', '"'));
		return mvc.perform(request);
	}

	private ResultActions login(String user, String password) throws Exception {
		return send(post("/nurse/login"), null, "{'user':'%s','password':'%s'}".formatted(user, password));
	}

	private String token(String user) throws Exception {
		return JsonPath.read(login(user, "secreta123").andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.token");
	}

	@Test
	void passwordsAreStoredEncryptedAndNeverReturned() throws Exception {
		assertThat(nurses.findById(laura).orElseThrow().getPassword()).startsWith("$2");
		send(get("/nurse"), token("laura"), null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(content().string(not(containsString("password"))));
	}

	@Test
	void loginIgnoresUserCaseAndRejectsBadPasswords() throws Exception {
		login("LAURA", "secreta123").andExpect(status().isOk()).andExpect(jsonPath("$.nurse.name").value("Laura Gil"));
		login("laura", "otra").andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
		login("nadie", "secreta123").andExpect(status().isUnauthorized());
	}

	@Test
	void oldPlainPasswordIsEncryptedOnFirstLogin() throws Exception {
		jdbc.update("UPDATE ENFERMEROS SET PASSWORD = '1234' WHERE USUARIO = 'pau'");
		login("pau", "mal").andExpect(status().isUnauthorized());
		login("pau", "1234").andExpect(status().isOk());
		assertThat(nurses.findById(pau).orElseThrow().getPassword()).startsWith("$2");
		login("pau", "1234").andExpect(status().isOk());
	}

	@Test
	void everythingElseNeedsASession() throws Exception {
		send(get("/nurse"), null, null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").exists());
		send(get("/nurse/" + laura), "inventado", null).andExpect(status().isUnauthorized());
		send(delete("/nurse/" + laura), null, null).andExpect(status().isUnauthorized());
		send(get("/nurse/"), null, null).andExpect(status().is4xxClientError());
	}

	@Test
	void logoutAndExpiryCloseTheSession() throws Exception {
		String token = token("laura");
		send(post("/nurse/logout"), token, null).andExpect(status().isNoContent());
		send(get("/nurse"), token, null).andExpect(status().isUnauthorized());

		String other = token("laura");
		jdbc.update("UPDATE SESIONES SET CADUCA = ?", java.sql.Timestamp.from(Instant.now().minusSeconds(60)));
		send(get("/nurse"), other, null).andExpect(status().isUnauthorized());
	}

	@Test
	void searchFindsPartOfTheName() throws Exception {
		String token = token("laura");
		send(get("/nurse").param("name", "SERR"), token, null).andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].name").value("Pau Serra"));
		send(get("/nurse").param("name", "zzz"), token, null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getByIdAndMissing() throws Exception {
		String token = token("laura");
		send(get("/nurse/" + pau), token, null).andExpect(jsonPath("$.user").value("pau"));
		send(get("/nurse/999999"), token, null).andExpect(status().isNotFound());
	}

	@Test
	void registerRejectsBadDataAndTakenUsers() throws Exception {
		send(post("/nurse"), null, "{'name':'','user':'nuevo','password':'secreta123'}").andExpect(status().isBadRequest());
		send(post("/nurse"), null, "{'name':'Ana','user':'a b','password':'secreta123'}").andExpect(status().isBadRequest());
		send(post("/nurse"), null, "{'name':'Ana','user':'ana','password':'corta'}").andExpect(status().isBadRequest());
		send(post("/nurse"), null, "no es json").andExpect(status().isBadRequest());
		send(post("/nurse"), null, "{'name':'Ana','user':'Laura','password':'secreta123'}").andExpect(status().isConflict());
	}

	@Test
	void updateNameKeepsThePassword() throws Exception {
		send(put("/nurse/" + laura), token("laura"), "{'name':'Laura Gil Mas'}").andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Laura Gil Mas"));
		login("laura", "secreta123").andExpect(status().isOk());
	}

	@Test
	void changingThePasswordNeedsTheCurrentOne() throws Exception {
		String token = token("laura");
		send(put("/nurse/" + laura), token, "{'name':'Otro','currentPassword':'mal','newPassword':'nuevaclave1'}")
				.andExpect(status().isBadRequest());
		assertThat(nurses.findById(laura).orElseThrow().getName()).isEqualTo("Laura Gil");
		send(put("/nurse/" + laura), token, "{'name':'Laura Gil','currentPassword':'secreta123','newPassword':'nuevaclave1'}")
				.andExpect(status().isOk());
		login("laura", "secreta123").andExpect(status().isUnauthorized());
		login("laura", "nuevaclave1").andExpect(status().isOk());
	}

	@Test
	void nobodyCanChangeOrDeleteSomeoneElse() throws Exception {
		String token = token("laura");
		send(put("/nurse/" + pau), token, "{'name':'Hackeado'}").andExpect(status().isForbidden());
		send(delete("/nurse/" + pau), token, null).andExpect(status().isForbidden());
		assertThat(nurses.existsById(pau)).isTrue();
	}

	@Test
	void deletingTheAccountClosesItsSessions() throws Exception {
		String token = token("laura");
		send(delete("/nurse/" + laura), token, null).andExpect(status().isNoContent());
		assertThat(nurses.existsById(laura)).isFalse();
		send(get("/nurse"), token, null).andExpect(status().isUnauthorized());
	}

	private int patient(String token, String name) throws Exception {
		return JsonPath.read(send(post("/patient"), token, "{'name':'%s','birthDate':'1958-03-14','allergies':'Penicilina'}".formatted(name))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
	}

	private String at(int patient, String time, int minutes) {
		return "{'patientId':%d,'startsAt':'2027-01-11T%s','minutes':%d,'reason':'Control'}".formatted(patient, time, minutes);
	}

	private ResultActions agenda(String token) throws Exception {
		return send(get("/appointment").param("from", "2027-01-11").param("to", "2027-01-11"), token, null).andExpect(status().isOk());
	}

	@Test
	void patientsCanBeAddedEditedAndFound() throws Exception {
		String token = token("laura");
		int marta = patient(token, "Marta Vidal");
		send(put("/patient/" + marta), token, "{'name':'Marta Vidal','birthDate':'1958-03-14','background':'Hipertensión'}")
				.andExpect(status().isOk()).andExpect(jsonPath("$.allergies").value("")).andExpect(jsonPath("$.birthDate").value("1958-03-14"));
		send(get("/patient").param("name", "vid"), token("pau"), null).andExpect(jsonPath("$", hasSize(1)));
		send(post("/patient"), token, "{'name':'X','birthDate':'2999-01-01'}").andExpect(status().isBadRequest());
		send(post("/patient"), token, "{'name':'X','birthDate':'ayer'}").andExpect(status().isBadRequest());
		send(get("/patient/999999"), token, null).andExpect(status().isNotFound());
		send(get("/patient"), null, null).andExpect(status().isUnauthorized());
	}

	@Test
	void agendaHasNoOverlapsAndIsPrivate() throws Exception {
		String token = token("laura");
		int marta = patient(token, "Marta Vidal");
		int id = JsonPath.read(send(post("/appointment"), token, at(marta, "09:00", 30)).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(), "$.id");
		send(post("/appointment"), token, at(marta, "09:29", 10)).andExpect(status().isConflict());
		send(post("/appointment"), token, at(marta, "08:50", 60)).andExpect(status().isConflict());
		send(post("/appointment"), token, at(marta, "09:30", 15)).andExpect(status().isCreated());
		send(post("/appointment"), token("pau"), at(marta, "09:00", 30)).andExpect(status().isCreated());
		agenda(token).andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].patientName").value("Marta Vidal"))
				.andExpect(jsonPath("$[0].minutes").value(30));

		send(put("/appointment/" + id), token("pau"), at(marta, "12:00", 30)).andExpect(status().isNotFound());
		send(delete("/appointment/" + id), token("pau"), null).andExpect(status().isNotFound());
		send(put("/appointment/" + id), token, at(marta, "09:10", 10)).andExpect(status().isOk());
		send(put("/appointment/" + id), token, at(marta, "09:25", 10)).andExpect(status().isConflict());
		send(delete("/appointment/" + id), token, null).andExpect(status().isNoContent());
		agenda(token).andExpect(jsonPath("$", hasSize(1)));
		send(get("/appointment"), token, null).andExpect(status().isBadRequest());
		send(post("/appointment"), token, at(999999, "15:00", 10)).andExpect(status().isNotFound());
	}

	@Test
	void aVisitGoesToTheHistoryAndClosesItsAppointment() throws Exception {
		String token = token("laura");
		int marta = patient(token, "Marta Vidal");
		int other = patient(token, "Joan Puig");
		int id = JsonPath.read(send(post("/appointment"), token, at(marta, "09:00", 30)).andReturn().getResponse().getContentAsString(), "$.id");
		String visit = "{'appointmentId':%d,'reason':'Control','notes':'Estable','temperature':36.5,'systolic':138,'diastolic':84}".formatted(id);

		send(post("/patient/" + other + "/visits"), token, visit).andExpect(status().isNotFound());
		send(post("/patient/" + marta + "/visits"), token("pau"), visit).andExpect(status().isNotFound());
		send(post("/patient/" + marta + "/visits"), token, visit).andExpect(status().isCreated());
		send(post("/patient/" + marta + "/visits"), token, visit).andExpect(status().isConflict());
		send(delete("/appointment/" + id), token, null).andExpect(status().isConflict());
		agenda(token).andExpect(jsonPath("$[0].done").value(true));
		send(post("/patient/" + marta + "/visits"), token("pau"), "{'reason':'Urgencia','notes':'Mareo'}").andExpect(status().isCreated());

		send(delete("/nurse/" + laura), token, null).andExpect(status().isNoContent());
		assertThat(appointments.count()).isZero();
		send(get("/patient/" + marta + "/visits"), token("pau"), null).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].reason").value("Urgencia")).andExpect(jsonPath("$[1].nurseName").value("Laura Gil"))
				.andExpect(jsonPath("$[1].temperature").value(36.5));
	}

	@Test
	void visitsRejectImpossibleValues() throws Exception {
		String token = token("laura");
		String path = "/patient/" + patient(token, "Marta Vidal") + "/visits";
		for (String bad : new String[] { "'temperature':365", "'pulse':5", "'oxygen':101", "'systolic':120", "'systolic':80,'diastolic':120" }) {
			send(post(path), token, "{'reason':'Control','notes':'x'," + bad + "}").andExpect(status().isBadRequest());
		}
		send(post(path), token, "{'reason':'Control','notes':' '}").andExpect(status().isBadRequest());
	}
}
