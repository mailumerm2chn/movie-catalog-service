package io.capgemini.movie_catalog_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
//import org.springframework.web.client.RestClient;

@SpringBootApplication
public class App {
	@Bean
	@LoadBalanced
	public RestTemplate getRestTemplate(RestTemplateBuilder builder) {
		var factory = new HttpComponentsClientHttpRequestFactory();
		// “low‑level guards” that prevent a thread from hanging forever when the remote
		// side is slow or unreachable.
		factory.setConnectTimeout(2000); // TCP Connect
		factory.setConnectionRequestTimeout(2000);
		return builder.requestFactory(() -> factory).build();// new RequestFactor(factory)
	}

	@Bean
	public WebClient.Builder getWebClientBuilder() {
		return WebClient.builder();
	}

//	@Bean
//	public RestClient getRestClient() {
//		RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(2, TimeUnit.MILLISECONDS) // TCP
//																													// Connect
//				.setResponseTimeout(3, TimeUnit.MILLISECONDS) // Pool Acquire
//				.setConnectTimeout(2, TimeUnit.MILLISECONDS).build(); // Response Read
//		CloseableHttpClient httpClient = HttpClientBuilder.create().setDefaultRequestConfig(requestConfig).build();
//		var factory = new HttpComponentsClientHttpRequestFactory(httpClient);
//
//		return RestClient.builder().requestFactory(factory).build();
//	}

	public static void main(String[] args) {
		SpringApplication.run(App.class, args);
		System.out.println("Hello World!");
	}
}
