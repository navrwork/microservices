package com.navr.httpclients.clients.restclient;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Implements {@link SyncClientApi} with Spring's synchronous {@link RestClient}.
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "restclient")
public class JsonPlaceholderRestClient implements SyncClientApi {

	private final RestClient restClient;

	/**
	 * Creates the client using the configured JSONPlaceholder base URL.
	 *
	 * @param baseUrl base URL configured by {@code clients.jsonplaceholder.base-url}
	 */
	public JsonPlaceholderRestClient(@Value("${clients.jsonplaceholder.base-url}") String baseUrl) {
		this.restClient = RestClient.builder().baseUrl(baseUrl).build();
	}

	/** {@inheritDoc} */
	@Override
	public PostDto getPost(int postId) {
		return restClient.get()
				.uri("/posts/{postId}", postId)
				.retrieve()
				.body(PostDto.class);
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> getPosts() {
		return restClient.get()
				.uri("/posts")
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
	}

	/** {@inheritDoc} */
	@Override
	public PostDto createPost(PostDto post) {
		return restClient.post()
				.uri("/posts")
				.contentType(MediaType.APPLICATION_JSON)
				.body(post)
				.retrieve()
				.body(PostDto.class);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto updatePost(int postId, PostDto post) {
		return restClient.put()
				.uri("/posts/{postId}", postId)
				.contentType(MediaType.APPLICATION_JSON)
				.body(post)
				.retrieve()
				.body(PostDto.class);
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
