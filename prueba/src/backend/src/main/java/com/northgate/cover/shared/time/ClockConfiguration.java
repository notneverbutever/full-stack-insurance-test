package com.northgate.cover.shared.time;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ClockConfiguration {

	/** Zone that defines "today" for everyone: NORTHGATE_TIME_ZONE, default UTC (OS6). */
	@Bean
	Clock clock(@Value("${northgate.time-zone:UTC}") ZoneId zone) {
		return Clock.system(zone);
	}

}
