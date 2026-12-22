package com.navr.httpclients.clients.formatter;

import com.navr.httpclients.dto.PostDto;
import com.navr.httpclients.dto.PostDetailDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates TOON payload encoding and decoding for the HTTP client learning module.
 *
 * <p>TOON is a custom format in this application, so this implementation intentionally provides
 * only the small, documented record structure needed by {@link PostDto}. It is not a general
 * TOON parser and should be replaced by an implementation backed by a TOON library or upstream
 * API specification when TOON support becomes a production requirement.</p>
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "format", havingValue = "toon")
public class ToonPayloadFormatter implements PayloadFormatter {

	/** {@inheritDoc} */
	@Override
	public String encode(PostDto post) {
		if (post == null) {
			throw new IllegalArgumentException("Post must not be null");
		}
		return "post:\n"
				+ "  userId: " + quote(post.userId()) + "\n"
				+ "  id: " + quote(post.id()) + "\n"
				+ "  title: " + quote(post.title()) + "\n"
				+ "  body: " + quote(post.body());
	}

	/**
	 * Encodes a post detail into the application TOON format.
	 *
	 * @param detail post detail to encode
	 * @return encoded post detail
	 */
	public String encodeDetail(PostDetailDto detail) {
		if (detail == null) {
			throw new IllegalArgumentException("Post detail must not be null");
		}
		return "postDetail:\n"
				+ "  userId: " + quote(detail.userId()) + "\n"
				+ "  id: " + quote(detail.id()) + "\n"
				+ "  title: " + quote(detail.title()) + "\n"
				+ "  body: " + quote(detail.body()) + "\n"
				+ "  publishedDate: " + quote(detail.publishedDate()) + "\n"
				+ "  rating: " + quote(detail.rating());
	}

	/** {@inheritDoc} */
	@Override
	public String encodeList(List<PostDto> posts) {
		if (posts == null) {
			throw new IllegalArgumentException("Posts must not be null");
		}
		StringBuilder payload = new StringBuilder("posts:");
		for (PostDto post : posts) {
			String postPayload = encode(post).replace("post:\n", "");
			payload.append("\n  - post:\n");
			payload.append(postPayload.lines()
					.map(line -> "      " + line.trim())
					.collect(java.util.stream.Collectors.joining("\n")));
		}
		return payload.toString();
	}

	/** {@inheritDoc} */
	@Override
	public PostDto decode(String payload) {
		Map<String, String> fields = parseBlock(payload);
		return new PostDto(
				parseInteger(fields.get("userId")),
				parseInteger(fields.get("id")),
				fields.get("title"),
				fields.get("body"));
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> decodeList(String payload) {
		List<PostDto> posts = new ArrayList<>();
		for (String block : payload.split("(?m)^\\s*-\\s*")) {
			if (!block.isBlank()) {
				String trimmed = block.trim();
				if (trimmed.equals("posts:") || trimmed.startsWith("posts:\n")) {
					continue;
				}
				String normalized = trimmed.startsWith("post:")
						? block
						: "post:\n" + block;
				posts.add(decode(normalized));
			}
		}
		return posts;
	}

	/** {@inheritDoc} */
	@Override
	public MediaType mediaType() {
		return new MediaType("application", "toon");
	}

	/** {@inheritDoc} */
	@Override
	public String formatName() {
		return "toon";
	}

	private Map<String, String> parseBlock(String payload) {
		Map<String, String> fields = new LinkedHashMap<>();
		for (String line : payload.lines().toList()) {
			String trimmed = line.trim();
			if (trimmed.isBlank() || trimmed.equals("post:")) {
				continue;
			}
			int separator = trimmed.indexOf(':');
			if (separator < 0) {
				throw new IllegalArgumentException("Invalid TOON payload line: " + line);
			}
			fields.put(trimmed.substring(0, separator).trim(),
					unquote(trimmed.substring(separator + 1).trim()));
		}
		return fields;
	}

	private Integer parseInteger(String value) {
		return value == null || value.isBlank() ? null : Integer.valueOf(value);
	}

	private String quote(Object value) {
		return value == null ? "null" : "\"" + String.valueOf(value)
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\n", "\\n") + "\"";
	}

	private String unquote(String value) {
		if ("null".equals(value)) {
			return null;
		}
		if (value.startsWith("\"") && value.endsWith("\"")) {
			return value.substring(1, value.length() - 1)
					.replace("\\n", "\n")
					.replace("\\\"", "\"")
					.replace("\\\\", "\\");
		}
		return value;
	}
}
