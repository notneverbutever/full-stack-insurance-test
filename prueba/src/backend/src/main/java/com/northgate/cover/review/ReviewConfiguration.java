package com.northgate.cover.review;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ReviewProperties.class)
class ReviewConfiguration {

	@Bean
	ReviewRule reviewRule(ReviewProperties properties) {
		return new ReviewRule(properties.reviewLimit());
	}

}
