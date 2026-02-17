package io.capgemini.movie_catalog_service.controller;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import io.capgemini.movie_catalog_service.models.CatalogItem;
import io.capgemini.movie_catalog_service.models.Movie;
import io.capgemini.movie_catalog_service.models.UserRating;
import io.capgemini.movie_catalog_service.services.MovieClient;
import io.capgemini.movie_catalog_service.services.RatingClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@RestController
@RequestMapping("/catalog")
public class MovieCatalogResource {

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	WebClient.Builder webClientBuilder;

	private final MovieClient movieClient;
	private final RatingClient ratingClient;

	public MovieCatalogResource(MovieClient movieClient, RatingClient ratingClient) {
		this.movieClient = movieClient;
		this.ratingClient = ratingClient;
	}

//	@CircuitBreaker(name = "rating-data-service", fallbackMethod = "getUserRatingsFallback")
//	protected UserRating getUserRatings(String userId) {
//		return restTemplate.getForObject("http://rating-data-service/ratingData/users/" + userId, UserRating.class);
//	}
//
//	protected UserRating getUserRatingsFallback(String userId, Throwable t) {
//		// return an empty/default rating list so the page can still render
//		UserRating ur = new UserRating();
//		ur.setUserRating(List.of()); // or minimal placeholder list
//		return ur;
//	}
//
//	@CircuitBreaker(name = "movie-info-service", fallbackMethod = "getMovieFallback")
//	protected Movie getMovie(String movieId) {
//		return restTemplate.getForObject("http://movie-info-service/movies/" + movieId, Movie.class);
//	}
//
//	protected Movie getMovieFallback(String movieId, Throwable t) {
//		// return a placeholder movie; you can also include cause analysis
//		return new Movie(movieId, "Unknown Movie");
//	}

	@RequestMapping("/{userId}")
	public List<CatalogItem> getCatalog(@PathVariable("userId") String userId) {
		UserRating ratings = ratingClient.getUserRatings(userId); // protected by "rating-data-service" CB

		return ratings.getUserRating().stream().map(r -> {
			Movie m = movieClient.getMovie(r.getMovieId()); // protected by "movie-info-service" CB
			return new CatalogItem(m.getName(), "Desc", r.getRating());
		}).collect(Collectors.toList());
	}

	/**
	 * @RequestMapping("/{userId}")
	 * 
	 * @CircuitBreaker(name = "movie-info-service", fallbackMethod =
	 *                      "getCatalogFallback") public List<CatalogItem>
	 *                      getCatalog(@PathVariable("userId") String userId) {
	 * 
	 *                      // Movie movie =
	 *                      restTemplate.getForObject("http://localhost:8081/movies/101",
	 *                      Movie.class); // Movie movie =
	 *                      restTemplate.getForObject("http://localhost:8082/ratingData/users/"
	 *                      + userId, Rating.class); // UserRating ratings =
	 *                      restTemplate.getForObject("http://localhost:8082/ratingData/users/"
	 *                      + userId, // UserRating.class); UserRating ratings =
	 *                      restTemplate.getForObject("http://rating-data-service/ratingData/users/"
	 *                      + userId, UserRating.class); // Arrays.asList(new
	 *                      Rating("1234", 10), new Rating("5678", 9));
	 * 
	 *                      // List<CatalogItem> ratingsList = /* return
	 *                      ratings.stream().map(rating -> { Movie movie =
	 *                      webClientBuilder.build().get()
	 *                      .uri("http://localhost:8081/movies/" +
	 *                      rating.getRating(), Movie.class).retrieve()
	 *                      .bodyToMono(Movie.class).block(); // Movie movie =
	 *                      restTemplate.getForObject("http://localhost:8081/movies/"
	 *                      + rating.getRating(), Movie.class); return new
	 *                      CatalogItem(movie.getName(), "Desc",
	 *                      rating.getRating()); }).collect(Collectors.toList());
	 */
	/**
	 * return ratings.getUserRating().stream().map(rating -> { Movie movie =
	 * restTemplate.getForObject("http://movie-info-service/movies/" +
	 * rating.getMovieId(), Movie.class); return new CatalogItem(movie.getName(),
	 * "Desc", rating.getRating()); }).collect(Collectors.toList());
	 **/
//		return ratingsList; // Collections.singletonList(new CatalogItem("Avatar", "Test", 101));
//	}

	public List<CatalogItem> getCatalogFallback(String userId, Throwable throwable) {
		return Arrays.asList(new CatalogItem("Default Catalog", "Default Description", 1000));
	}

	@Autowired
	DiscoveryClient dc;

	@GetMapping("/debug/instances")
	public Object instances() {
		return dc.getInstances("movie-info-service");
	}

	@GetMapping("rating/debug/instances")
	public Object ratingInstances() {
		return dc.getInstances("rating-data-service");
	}

}
