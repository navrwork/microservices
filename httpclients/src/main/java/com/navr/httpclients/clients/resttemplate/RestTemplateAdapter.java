package com.navr.httpclients.clients.resttemplate;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.clients.formatter.PayloadFormatter;
import com.navr.httpclients.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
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
public class RestTemplateAdapter implements SyncClientApi {

	private final RestTemplate restTemplate;
	private final PayloadFormatter payloadFormatter;

	/**
	 * Creates the client using the configured JSONPlaceholder base URL.
	 *
	 * @param baseUrl base URL configured by {@code clients.jsonplaceholder.base-url}
	 * @param payloadFormatter formatter selected by {@code http.clients.format}
	 */
	public RestTemplateAdapter(
			@Value("${clients.jsonplaceholder.base-url}") String baseUrl,
			PayloadFormatter payloadFormatter) {
		this.restTemplate = new RestTemplate();
		this.restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory(baseUrl));
		this.payloadFormatter = payloadFormatter;
	}

	/** {@inheritDoc} */
	@Override
	public PostDto getPost(int postId) {
		String payload = restTemplate.exchange(
				"/posts/{postId}", HttpMethod.GET,
				new HttpEntity<>(headers(false)), String.class, postId).getBody();
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> getPosts() {
		String payload = restTemplate.exchange(
				"/posts",
				HttpMethod.GET,
				new HttpEntity<>(headers(false)),
				String.class).getBody();
		return payloadFormatter.decodeList(payload);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto createPost(PostDto post) {
		String payload = restTemplate.exchange(
				"/posts", HttpMethod.POST,
				new HttpEntity<>(payloadFormatter.encode(post), headers(true)),
				String.class).getBody();
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto updatePost(int postId, PostDto post) {
		String payload = restTemplate.exchange(
				"/posts/{postId}",
				HttpMethod.PUT,
				new HttpEntity<>(payloadFormatter.encode(post), headers(true)),
				String.class,
				postId).getBody();
		return payloadFormatter.decode(payload);
	}

	/** {@inheritDoc} */
	@Override
	public void deletePost(int postId) {
		restTemplate.delete("/posts/{postId}", postId);
	}

	private HttpHeaders headers(boolean contentType) {
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(List.of(payloadFormatter.mediaType()));
		if (contentType) {
			headers.setContentType(payloadFormatter.mediaType());
		}
		return headers;
	}
}
