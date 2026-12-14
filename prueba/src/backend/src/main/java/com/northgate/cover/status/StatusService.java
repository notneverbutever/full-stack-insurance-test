package com.northgate.cover.status;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.Formats;
import com.northgate.cover.shared.Money;
import com.northgate.cover.shared.error.ApiException;
import com.northgate.cover.shared.error.ErrorCode;
import com.northgate.cover.shared.error.FieldError;
import com.northgate.cover.shared.error.FieldValidationException;
import com.northgate.cover.shared.time.BusinessClock;

@Service
public class StatusService {

	private static final Logger log = LoggerFactory.getLogger(StatusService.class);

	private static final int VALIDATION_TIMEOUT_SECONDS = 2;

	private final DataSource dataSource;

	private final BusinessClock clock;

	private final ReviewRule reviewRule;

	private final boolean demoClockEnabled;

	StatusService(DataSource dataSource, BusinessClock clock, ReviewRule reviewRule,
			@Value("${northgate.demo-clock:false}") boolean demoClockEnabled) {
		this.dataSource = dataSource;
		this.clock = clock;
		this.reviewRule = reviewRule;
		this.demoClockEnabled = demoClockEnabled;
	}

	public StatusResponse current() {
		return StatusResponse.of(databaseReachable() ? ComponentStatus.UP : ComponentStatus.DOWN, clock.today(),
				demoClockEnabled, Money.format(reviewRule.limit()));
	}

	/** Moves the business date forward (D29): 409 when the demo clock is off, then 400 on the date. */
	public StatusResponse moveToday(LocalDate date) {
		if (!demoClockEnabled) {
			throw new ApiException(HttpStatus.CONFLICT, ErrorCode.DEMO_CLOCK_DISABLED,
					"The demo date can only be changed when NORTHGATE_DEMO_CLOCK is true.");
		}
		if (date == null) {
			throw new FieldValidationException(new FieldError("today", "Demo date is required."));
		}
		LocalDate today = clock.today();
		if (!clock.moveForwardTo(date)) {
			throw new FieldValidationException(
					new FieldError("today", "Demo date must be after " + Formats.date(today) + "."));
		}
		log.info("Demo date moved forward from {} to {}", today, date);
		return current();
	}

	private boolean databaseReachable() {
		try (Connection connection = dataSource.getConnection()) {
			return connection.isValid(VALIDATION_TIMEOUT_SECONDS);
		}
		catch (SQLException ex) {
			log.warn("Database unreachable: {}", ex.getMessage());
			return false;
		}
	}

}
