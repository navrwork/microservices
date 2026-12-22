package com.navr.httpclients;

import com.navr.httpclients.clients.formatter.JsonPayloadFormatter;
import com.navr.httpclients.clients.formatter.PayloadFormatter;
import com.navr.httpclients.clients.formatter.ToonPayloadFormatter;
import com.navr.httpclients.clients.formatter.XmlPayloadFormatter;
import com.navr.httpclients.dto.PostDetailDto;
import com.navr.httpclients.dto.PostDto;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayloadFormatterTests {

	private final PostDto post = new PostDto(7, 42, "Format demo", "Adapter payload");

	@Test
	void jsonAdapterRoundTripsPost() {
		assertRoundTrip(new JsonPayloadFormatter(new ObjectMapper()));
	}

	@Test
	void xmlAdapterRoundTripsPost() {
		assertRoundTrip(new XmlPayloadFormatter());
	}

	@Test
	void toonAdapterRoundTripsPost() {
		assertRoundTrip(new ToonPayloadFormatter());
	}

	@Test
	void toonAdapterRoundTripsPostList() {
		ToonPayloadFormatter format = new ToonPayloadFormatter();
		List<PostDto> posts = List.of(
				post,
				new PostDto(8, 43, "Second post", "Second payload"));

		assertEquals(posts, format.decodeList(format.encodeList(posts)));
	}

	@Test
	void postDetailUsesFormattedDateAndRating() throws Exception {
		PostDetailDto detail = new PostDetailDto(
				7,
				42,
				"Format demo",
				"Adapter payload",
				LocalDate.of(2024, 1, 15),
				4.25,
				"internal-42");

		String json = new ObjectMapper().writeValueAsString(detail);

		assertEquals(
				"{\"creatorId\":7,\"postId\":42,\"heading\":\"Format demo\",\"content\":\"Adapter payload\",\"publishedDate\":\"2024-01-15\",\"rating\":\"4.25\"}",
				json);
	}

	@Test
	void toonFormatterEncodesPostDetail() {
		PostDetailDto detail = PostDetailDto.from(post);
		String toon = new ToonPayloadFormatter().encodeDetail(detail);

		assertEquals(
				"postDetail:\n"
						+ "  userId: \"7\"\n"
						+ "  id: \"42\"\n"
						+ "  title: \"Format demo\"\n"
						+ "  body: \"Adapter payload\"\n"
						+ "  publishedDate: \"2024-01-14\"\n"
						+ "  rating: \"2.0\"",
				toon);
	}

	private void assertRoundTrip(PayloadFormatter adapter) {
		String payload = adapter.encode(post);
		PostDto decoded = adapter.decode(payload);

		assertEquals(post, decoded);
	}
}
