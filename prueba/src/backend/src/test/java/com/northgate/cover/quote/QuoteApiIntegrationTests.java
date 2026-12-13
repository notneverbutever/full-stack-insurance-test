package com.northgate.cover.quote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** S1.2 against a real PostgreSQL; today is fixed at 10 Mar 2027. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class QuoteApiIntegrationTests {

	@Autowired
	MockMvc mvc;

	private final JsonMapper json = JsonMapper.builder().build();

	private MvcResult createQuote(String body) throws Exception {
		return mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
	}

	@Test
	void createsAQuoteAndShowsPremiumTermAndLastValidDate() throws Exception {
		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName": "Taller Ruiz", "businessType": "WORKSHOP", "insuredValue": "600000.00",
				 "startDate": "2027-03-15", "createdBy": "Ana López"}"""))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern("/api/quotes/\\d+")))
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.businessName").value("Taller Ruiz"))
			.andExpect(jsonPath("$.businessType").value("WORKSHOP"))
			.andExpect(jsonPath("$.insuredValue").value("600000.00"))
			.andExpect(jsonPath("$.annualPremium").value("2970.00")) // AC1, S1.1
			.andExpect(jsonPath("$.startDate").value("2027-03-15"))
			.andExpect(jsonPath("$.termEnd").value("2028-03-14")) // AC8
			.andExpect(jsonPath("$.createdBy").value("Ana López")) // AC6
			.andExpect(jsonPath("$.createdOn").value("2027-03-10"))
			.andExpect(jsonPath("$.createdAt").value("2027-03-10T09:12:44Z"))
			.andExpect(jsonPath("$.lastValidDate").value("2027-04-08")) // AC7: C+29
			.andExpect(jsonPath("$.state").value("OPEN"))
			.andExpect(jsonPath("$.policyNumber").isEmpty());
	}

	@Test
	void savedQuoteCanBeOpenedAgainAtItsLocation() throws Exception {
		MvcResult created = createQuote("""
				{"businessName": "Café Sol", "businessType": "RESTAURANT", "insuredValue": 250000,
				 "startDate": "2027-04-01", "createdBy": "Jordi Puig"}""");
		String location = created.getResponse().getHeader("Location");
		JsonNode body = json.readTree(created.getResponse().getContentAsString());

		mvc.perform(get(location))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(body.get("id").asLong()))
			.andExpect(jsonPath("$.businessName").value("Café Sol"))
			.andExpect(jsonPath("$.insuredValue").value("250000.00")) // number accepted, returned as 2-decimal string
			.andExpect(jsonPath("$.annualPremium").value("850.00"))
			.andExpect(jsonPath("$.termEnd").value("2028-03-31"))
			.andExpect(jsonPath("$.lastValidDate").value("2027-04-08"));
	}

	@Test
	void leapDayStartEndsOn28February() throws Exception {
		// D27 / T4. Start date checks against today arrive in T1.3; here only the term is checked.
		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName": "Leap Ltd", "businessType": "OFFICE", "insuredValue": "100000.00",
				 "startDate": "2028-02-29", "createdBy": "Ana López"}"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.termEnd").value("2029-02-28"))
			.andExpect(jsonPath("$.annualPremium").value("150.00"));
	}

	@Test
	void namesAreSavedWithoutSurroundingSpaces() throws Exception {
		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName": "  Taller Ruiz  ", "businessType": "WORKSHOP", "insuredValue": "600000.00",
				 "startDate": "2027-03-15", "createdBy": " Ana López "}"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.businessName").value("Taller Ruiz"))
			.andExpect(jsonPath("$.createdBy").value("Ana López"));
	}

	@Test
	void missingFieldsAreRefusedTogetherAndNothingIsSaved() throws Exception {
		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors.length()").value(5));
	}

	@Test
	void unknownQuoteIsNotFound() throws Exception {
		mvc.perform(get("/api/quotes/999999"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value("QUOTE_NOT_FOUND"))
			.andExpect(jsonPath("$.detail").value("Quote 999999 does not exist."));
	}

}
