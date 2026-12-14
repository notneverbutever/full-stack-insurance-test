package com.northgate.cover.shared.error;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = ApiExceptionHandlerTests.SampleController.class)
@Import(ApiExceptionHandlerTests.SampleController.class)
class ApiExceptionHandlerTests {

	private static final MediaType PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON;

	@Autowired
	MockMvc mvc;

	@Test
	void invalidInputListsEveryFieldError() throws Exception {
		mvc.perform(post("/api/sample").contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"businessName": " ", "insuredValue": 5}"""))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.title").value("Invalid request"))
			.andExpect(jsonPath("$.detail").exists())
			.andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_FAILED))
			.andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("businessName", "insuredValue")))
			.andExpect(jsonPath("$.errors[?(@.field=='insuredValue')].message").value("must be at least 10000.00"));
	}

	@Test
	void unreadableBodyIsMalformedRequest() throws Exception {
		mvc.perform(post("/api/sample").contentType(MediaType.APPLICATION_JSON).content("{not json"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value(ErrorCode.MALFORMED_REQUEST))
			.andExpect(jsonPath("$.title").exists());
	}

	@Test
	void wrongTypeIsAFieldErrorNamingTheAllowedValues() throws Exception {
		mvc.perform(post("/api/sample").contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"businessName": "Taller", "insuredValue": "lots"}"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_FAILED))
			.andExpect(jsonPath("$.errors[0].field").value("insuredValue"))
			.andExpect(jsonPath("$.errors[0].message").value("Insured value must be a number."));
	}

	@Test
	void labelsComeFromTheFieldName() {
		org.assertj.core.api.Assertions.assertThat(ApiExceptionHandler.label("insuredValue")).isEqualTo("Insured value");
		org.assertj.core.api.Assertions.assertThat(ApiExceptionHandler.label("startDate")).isEqualTo("Start date");
		org.assertj.core.api.Assertions.assertThat(ApiExceptionHandler.label("quote.businessType")).isEqualTo("Business type");
	}

	@Test
	void unknownEndpointIsNotFound() throws Exception {
		mvc.perform(get("/api/does-not-exist"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value(ErrorCode.NOT_FOUND));
	}

	@Test
	void wrongMethodIsMethodNotAllowed() throws Exception {
		mvc.perform(get("/api/sample"))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value(ErrorCode.METHOD_NOT_ALLOWED));
	}

	@Test
	void businessRefusalKeepsItsStatusCodeAndDetail() throws Exception {
		mvc.perform(get("/api/sample/refused"))
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(409))
			.andExpect(jsonPath("$.title").value("Conflict"))
			.andExpect(jsonPath("$.code").value("QUOTE_ALREADY_ISSUED"))
			.andExpect(jsonPath("$.detail").value("This quote has already been issued."));
	}

	@Test
	void unexpectedErrorHidesInternals() throws Exception {
		mvc.perform(get("/api/sample/boom"))
			.andExpect(status().isInternalServerError())
			.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value(ErrorCode.INTERNAL_ERROR))
			.andExpect(jsonPath("$.detail").value(not(containsString("secret"))));
	}

	record SampleRequest(@NotBlank String businessName,
			@NotNull @DecimalMin(value = "10000.00", message = "must be at least 10000.00") BigDecimal insuredValue) {
	}

	@RestController
	static class SampleController {

		@PostMapping("/api/sample")
		void create(@Valid @RequestBody SampleRequest request) {
		}

		@GetMapping("/api/sample/refused")
		void refused() {
			throw new ApiException(HttpStatus.CONFLICT, "QUOTE_ALREADY_ISSUED", "This quote has already been issued.");
		}

		@GetMapping("/api/sample/boom")
		void boom() {
			throw new IllegalStateException("secret connection string");
		}

	}

}
