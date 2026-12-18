package com.travel_ease.travel_ease;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TravelEaseApplicationTests {
	@Value("${local.server.port}")
	private int port;

	@Test
	void contextLoads() {
	}

	@Test
	void tripPlansPageReturnsPaginationMetadata() throws Exception {
		String response = get("/api/trip-plans/page?page=0&size=5&sort=departureDate,desc");

		assertTrue(response.contains("\"content\""));
		assertTrue(response.contains("\"totalPages\""));
		assertTrue(response.contains("\"totalElements\""));
	}

	@Test
	void dashboardSummaryReturnsRequiredCounts() throws Exception {
		String response = get("/api/dashboard/summary");

		assertTrue(response.contains("\"travelers\""));
		assertTrue(response.contains("\"travelAgents\""));
		assertTrue(response.contains("\"freeAgencyBranches\""));
		assertTrue(response.contains("\"departuresToday\""));
		assertTrue(response.contains("\"drafted\""));
		assertTrue(response.contains("\"expenses\""));
	}

	private String get(String path) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
				.GET()
				.build();
		HttpResponse<String> response = HttpClient.newHttpClient()
				.send(request, HttpResponse.BodyHandlers.ofString());
		assertEquals(200, response.statusCode());
		return response.body();
	}
}
