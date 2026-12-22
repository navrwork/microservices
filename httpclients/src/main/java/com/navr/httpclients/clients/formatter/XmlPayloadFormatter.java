package com.navr.httpclients.clients.formatter;

import com.navr.httpclients.dto.PostDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.dataformat.xml.XmlMapper;

import java.util.List;

/**
 * Encodes and decodes posts using XML.
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "format", havingValue = "xml")
public class XmlPayloadFormatter implements PayloadFormatter {

	private final XmlMapper xmlMapper;

	/**
	 * Creates an XML payload formatter.
	 */
	public XmlPayloadFormatter() {
		this.xmlMapper = XmlMapper.builder().build();
	}

	/** {@inheritDoc} */
	@Override
	public String encode(PostDto post) {
		try {
			return xmlMapper.writeValueAsString(post);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not serialize post as XML", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public String encodeList(List<PostDto> posts) {
		try {
			return xmlMapper.writeValueAsString(posts);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not serialize posts as XML", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public PostDto decode(String payload) {
		try {
			return xmlMapper.readValue(payload, PostDto.class);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize post from XML", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> decodeList(String payload) {
		try {
			return xmlMapper.readValue(payload, new TypeReference<>() {
			});
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize posts from XML", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public MediaType mediaType() {
		return MediaType.APPLICATION_XML;
	}

	/** {@inheritDoc} */
	@Override
	public String formatName() {
		return "xml";
	}
}
