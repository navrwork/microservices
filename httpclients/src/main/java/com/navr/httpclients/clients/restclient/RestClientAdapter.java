package com.navr.httpclients.clients.restclient;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.clients.formatter.PayloadFormatter;
import com.navr.httpclients.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Implements {@link SyncClientApi} with Spring's synchronous {@link RestClient}.
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "restclient")
public class RestClientAdapter implements SyncClientApi {

	private final RestClient restClient;
	private final PayloadFormatter payloadFormatter;

	/**
	 * Creates the client using the configured JSONPlaceholder base URL.
	 *
	 * @param baseUrl base URL configured by {@code clients.jsonplaceholder.base-url}
	 * @param payloadFormatter formatter selected by {@code http.clients.format}
	 */
	public RestClientAdapter(
			@Value("${clients.jsonplaceholder.base-url}") String baseUrl,
			PayloadFormatter payloadFormatter) {
		this.restClient = RestClient.builder().baseUrl(baseUrl).build();
		this.payloadFormatter = payloadFormatter;
	}

	/** {@inheritDoc} */
	@Override
	public PostDto getPost(int postId) {
		String payload = restClient.get()
				.uri("/posts/{postId}", postId)
				.accept(payloadFormatter.mediaType())
				.retrieve()
				.body(String.class);
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> getPosts() {
		String payload = restClient.get()
				.uri("/posts")
				.accept(payloadFormatter.mediaType())
				.retrieve()
				.body(String.class);
		return payloadFormatter.decodeList(payload);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto createPost(PostDto post) {
		String payload = restClient.post()
				.uri("/posts")
				.contentType(payloadFormatter.mediaType())
				.accept(payloadFormatter.mediaType())
				.body(payloadFormatter.encode(post))
				.retrieve()
				.body(String.class);
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto updatePost(int postId, PostDto post) {
		String payload = restClient.put()
				.uri("/posts/{postId}", postId)
				.contentType(payloadFormatter.mediaType())
				.accept(payloadFormatter.mediaType())
				.body(payloadFormatter.encode(post))
				.retrieve()
				.body(String.class);
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public void deletePost(int postId) {
		restClient.delete()
				.uri("/posts/{postId}", postId)
				.retrieve()
				.toBodilessEntity();
	}
}
