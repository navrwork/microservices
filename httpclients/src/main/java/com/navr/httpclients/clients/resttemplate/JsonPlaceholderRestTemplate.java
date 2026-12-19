package com.navr.httpclients.clients.resttemplate;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;

import java.util.List;

/**
 * Implements {@link SyncClientApi} with Spring's synchronous {@link RestTemplate}.
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "resttemplate")
public class JsonPlaceholderRestTemplate implements SyncClientApi {

	private final RestTemplate restTemplate;

	/**
	 * Creates the client using the configured JSONPlaceholder base URL.
	 *
	 * @param baseUrl base URL configured by {@code clients.jsonplaceholder.base-url}
	 */
	public JsonPlaceholderRestTemplate(@Value("${clients.jsonplaceholder.base-url}") String baseUrl) {
		this.restTemplate = new RestTemplate();
		this.restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory(baseUrl));
	}

	/** {@inheritDoc} */
	@Override
	public PostDto getPost(int postId) {
		return restTemplate.getForObject("/posts/{postId}", PostDto.class, postId);
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> getPosts() {
		return restTemplate.exchange(
				"/posts",
				HttpMethod.GET,
				HttpEntity.EMPTY,
				new ParameterizedTypeReference<List<PostDto>>() {
				}).getBody();
	}

	/** {@inheritDoc} */
	@Override
	public PostDto createPost(PostDto post) {
		return restTemplate.postForObject("/posts", post, PostDto.class);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto updatePost(int postId, PostDto post) {
		return restTemplate.exchange(
				"/posts/{postId}",
				HttpMethod.PUT,
				new HttpEntity<>(post),
				PostDto.class,
				postId).getBody();
	}

	/** {@inheritDoc} */
	@Override
	public void deletePost(int postId) {
		restTemplate.delete("/posts/{postId}", postId);
	}
}
