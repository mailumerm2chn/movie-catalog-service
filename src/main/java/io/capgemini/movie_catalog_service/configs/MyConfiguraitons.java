package io.capgemini.movie_catalog_service.configs;

import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyConfiguraitons {

	@Bean
	public InMemoryHttpExchangeRepository getInMemoryHttpExchangeRepository() {

		InMemoryHttpExchangeRepository inMemoryHttpExchangeRepository = new InMemoryHttpExchangeRepository();
		inMemoryHttpExchangeRepository.setCapacity(200);
		return inMemoryHttpExchangeRepository;
	}
}
