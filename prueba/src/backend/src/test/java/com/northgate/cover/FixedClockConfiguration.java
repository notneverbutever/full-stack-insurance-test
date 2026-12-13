package com.northgate.cover;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Business date fixed at {@link #TODAY} so date rules are deterministic in tests. */
@TestConfiguration(proxyBeanMethods = false)
public class FixedClockConfiguration {

	public static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

	public static final Instant NOW = Instant.parse("2027-03-10T09:12:44Z");

	@Bean
	@Primary
	Clock fixedClock() {
		return Clock.fixed(NOW, ZoneOffset.UTC);
	}

}
