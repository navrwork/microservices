package com.navr.httpclients.clients.formatter;

import com.navr.httpclients.dto.PostDto;
import org.springframework.http.MediaType;

import java.util.List;

/**
 * Converts posts between the application's representation and an HTTP payload format.
 */
public interface PayloadFormatter {

	/**
	 * Encodes one post into an HTTP payload.
	 *
	 * @param post post to encode
	 * @return encoded payload
	 */
	String encode(PostDto post);

	/**
	 * Encodes a list of posts into an HTTP payload.
	 *
	 * @param posts posts to encode
	 * @return encoded payload
	 */
	String encodeList(List<PostDto> posts);

	/**
	 * Decodes one post from an HTTP payload.
	 *
	 * @param payload payload to decode
	 * @return decoded post
	 */
	PostDto decode(String payload);

	/**
	 * Decodes a list of posts from an HTTP payload.
	 *
	 * @param payload payload to decode
	 * @return decoded posts
	 */
	List<PostDto> decodeList(String payload);

	/**
	 * Returns the media type associated with this format.
	 *
	 * @return payload media type
	 */
	MediaType mediaType();

	/**
	 * Returns the configured format name.
	 *
	 * @return format name
	 */
	String formatName();
}
