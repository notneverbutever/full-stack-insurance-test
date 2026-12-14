package com.northgate.cover.rating;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exposes the pure rating rules to the services; the rules themselves stay free of Spring (A5). */
@Configuration(proxyBeanMethods = false)
class RatingConfiguration {

	@Bean
	RatingCalculator ratingCalculator() {
		return new RatingCalculator();
	}

}
