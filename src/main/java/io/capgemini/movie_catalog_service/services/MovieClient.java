package io.capgemini.movie_catalog_service.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import io.capgemini.movie_catalog_service.models.Movie;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class MovieClient {

	private final RestTemplate restTemplate;

	public MovieClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	@CircuitBreaker(name = "movie-info-service", fallbackMethod = "getMovieFallback")
	public Movie getMovie(String movieId) {
		return restTemplate.getForObject("http://movie-info-service/movies/" + movieId, Movie.class);
	}

	// Signature must match + Throwable at the end
	public Movie getMovieFallback(String movieId, Throwable t) {
		return new Movie(movieId, "Unknown Movie");
	}
}
