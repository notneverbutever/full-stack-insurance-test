package com.northgate.cover.quote;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;

import tools.jackson.databind.json.JsonMapper;

/**
 * S1.2 AC2–AC5 boundary table and S1.3 AC2, on a real PostgreSQL. Today (T) is fixed at 10 Mar 2027,
 * so T−1 = 9 Mar, T+60 = 9 May, T+61 = 10 May 2027.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class QuoteValidationIntegrationTests {

	private static final String RANGE = "Insured value must be between 10,000.00 and 2,000,000.00.";

	private static final String START_WINDOW = "Start date must be between 10 Mar 2027 and 9 May 2027.";

	@Autowired
	MockMvc mvc;

	@Autowired
	QuoteRepository quotes;

	private final JsonMapper json = JsonMapper.builder().build();

	/** A valid quote with one field replaced. */
	private ResultActions createWith(String field, Object value) throws Exception {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("businessName", "Taller Ruiz");
		body.put("businessType", "WORKSHOP");
		body.put("insuredValue", "600000.00");
		body.put("startDate", "2027-03-15");
		body.put("createdBy", "Ana López");
		body.put(field, value);
		return post(json.writeValueAsString(body));
	}

	private ResultActions post(String body) throws Exception {
		return mvc.perform(
				org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/quotes")
					.contentType(MediaType.APPLICATION_JSON)
					.content(body));
	}

	private void expectOnlyFieldError(ResultActions result, String field, String message) throws Exception {
		result.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors.length()").value(1))
			.andExpect(jsonPath("$.errors[0].field").value(field))
			.andExpect(jsonPath("$.errors[0].message").value(message));
	}

	// ---- S1.2 boundary table ----

	@ParameterizedTest(name = "insured value {0} → accepted")
	@CsvSource({ "10000.00", "2000000.00", "10000", "500000.01" })
	void acceptsInsuredValuesInsideTheRange(String value) throws Exception {
		createWith("insuredValue", value).andExpect(status().isCreated());
	}

	@ParameterizedTest(name = "insured value {0} → refused")
	@CsvSource({ "9999.99", "2000000.01", "0", "-10000.00" })
	void refusesInsuredValuesOutsideTheRange(String value) throws Exception {
		expectOnlyFieldError(createWith("insuredValue", value), "insuredValue", RANGE);
	}

	@ParameterizedTest(name = "start date {0} ({1}) → accepted")
	@CsvSource({ "2027-03-10, T", "2027-05-09, T+60" })
	void acceptsStartDatesFromTodayTo60DaysAhead(String date, String label) throws Exception {
		createWith("startDate", date).andExpect(status().isCreated());
	}

	@ParameterizedTest(name = "start date {0} ({1}) → refused")
	@CsvSource({ "2027-03-09, T-1", "2027-05-10, T+61" })
	void refusesStartDatesOutsideTheWindow(String date, String label) throws Exception {
		expectOnlyFieldError(createWith("startDate", date), "startDate", START_WINDOW);
	}

	@ParameterizedTest(name = "business name \"{0}\" → refused")
	@CsvSource(value = { "''", "'   '" }, quoteCharacter = '\'')
	void refusesAnEmptyBusinessName(String name) throws Exception {
		expectOnlyFieldError(createWith("businessName", name), "businessName", "Business name is required.");
	}

	@Test
	void refusesABusinessNameOf201Characters() throws Exception {
		expectOnlyFieldError(createWith("businessName", "x".repeat(201)), "businessName",
				"Business name must be at most 200 characters.");
	}

	@Test
	void accepts200CharactersIgnoringSpacesAtTheEnds() throws Exception {
		// D25: spaces at the start and end are not counted, and not saved
		createWith("businessName", "  " + "x".repeat(200) + "  ").andExpect(status().isCreated())
			.andExpect(jsonPath("$.businessName").value("x".repeat(200)));
	}

	@Test
	void refusesAnUnknownBusinessType() throws Exception {
		expectOnlyFieldError(createWith("businessType", "FARM"), "businessType",
				"Business type must be one of: Office, Retail shop, Restaurant, Workshop.");
	}

	@ParameterizedTest(name = "business type {0} → accepted")
	@CsvSource({ "OFFICE", "RETAIL_SHOP", "RESTAURANT", "WORKSHOP" })
	void acceptsEachBusinessType(String type) throws Exception {
		createWith("businessType", type).andExpect(status().isCreated());
	}

	// ---- other input rules (contract §2.4) ----

	@Test
	void refusesMoreThanTwoDecimals() throws Exception {
		expectOnlyFieldError(createWith("insuredValue", "250000.005"), "insuredValue",
				"Insured value must have at most two decimals.");
	}

	@Test
	void refusesAnEmptyOr201CharacterCreatorName() throws Exception {
		expectOnlyFieldError(createWith("createdBy", "  "), "createdBy", "Your name is required.");
		expectOnlyFieldError(createWith("createdBy", "y".repeat(201)), "createdBy",
				"Your name must be at most 200 characters.");
	}

	@Test
	void reportsAValueOfTheWrongTypeUnderItsField() throws Exception {
		expectOnlyFieldError(createWith("insuredValue", "a lot"), "insuredValue", "Insured value must be a number.");
		expectOnlyFieldError(createWith("startDate", "next week"), "startDate", "Start date must be a valid date.");
	}

	@Test
	void aBodyThatIsNotJsonIsStillAMalformedRequest() throws Exception {
		post("{not json").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
			.andExpect(jsonPath("$.errors").doesNotExist());
	}

	// ---- S1.3 AC2 "Try it" and refusal point 1 ----

	@Test
	void showsBothMessagesWhenInsuredValueAndStartDateAreWrong() throws Exception {
		Map<String, Object> body = Map.of("businessName", "Taller Ruiz", "businessType", "WORKSHOP", "insuredValue",
				"5000.00", "startDate", "2027-05-10", "createdBy", "Ana López");
		post(json.writeValueAsString(body)).andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.length()").value(2))
			.andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("insuredValue", "startDate")))
			.andExpect(jsonPath("$.errors[*].message").value(containsInAnyOrder(RANGE, START_WINDOW)));
	}

	@Test
	void nothingIsSavedWhenAQuoteIsRefused() throws Exception {
		long before = quotes.count();
		createWith("insuredValue", "9999.99").andExpect(status().isBadRequest());
		createWith("startDate", "2027-05-10").andExpect(status().isBadRequest());
		createWith("businessType", "FARM").andExpect(status().isBadRequest());
		assertThat(quotes.count()).isEqualTo(before);
	}

}
