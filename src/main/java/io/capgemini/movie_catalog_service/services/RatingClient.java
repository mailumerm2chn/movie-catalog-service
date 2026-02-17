package io.capgemini.movie_catalog_service.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import io.capgemini.movie_catalog_service.models.UserRating;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class RatingClient {

	private final RestTemplate restTemplate;

	public RatingClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	@CircuitBreaker(name = "rating-data-service", fallbackMethod = "getUserRatingsFallback")
	public UserRating getUserRatings(String userId) {
		return restTemplate.getForObject("http://rating-data-service/ratingData/users/" + userId, UserRating.class);
	}

	public UserRating getUserRatingsFallback(String userId, Throwable t) {
		var ur = new UserRating();
		ur.setUserRating(List.of());
		return ur;
	}
}
