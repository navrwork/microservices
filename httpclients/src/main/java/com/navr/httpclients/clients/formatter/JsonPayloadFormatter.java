package com.navr.httpclients.clients.formatter;

import com.navr.httpclients.dto.PostDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Encodes and decodes posts using JSON.
 */
@Component
@ConditionalOnProperty(
		prefix = "http.clients",
		name = "format",
		havingValue = "json",
		matchIfMissing = true)
public class JsonPayloadFormatter implements PayloadFormatter {

	private final ObjectMapper objectMapper;

	/**
	 * Creates a JSON payload formatter backed by Spring's configured object mapper.
	 *
	 * @param objectMapper configured JSON object mapper
	 */
	public JsonPayloadFormatter(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/** {@inheritDoc} */
	@Override
	public String encode(PostDto post) {
		try {
			return objectMapper.writeValueAsString(post);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not serialize post as JSON", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public String encodeList(List<PostDto> posts) {
		try {
			return objectMapper.writeValueAsString(posts);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not serialize posts as JSON", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public PostDto decode(String payload) {
		try {
			return objectMapper.readValue(payload, PostDto.class);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize post from JSON", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> decodeList(String payload) {
		try {
			return objectMapper.readValue(payload, new TypeReference<>() {
			});
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize posts from JSON", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public MediaType mediaType() {
		return MediaType.APPLICATION_JSON;
	}

	/** {@inheritDoc} */
	@Override
	public String formatName() {
		return "json";
	}
}
