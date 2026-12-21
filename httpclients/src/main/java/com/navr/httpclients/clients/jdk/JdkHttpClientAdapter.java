package com.navr.httpclients.clients.jdk;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.dto.PostDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Implements {@link SyncClientApi} with the JDK's synchronous {@link HttpClient}.
 */
@Component
@ConditionalOnProperty(prefix = "http.clients", name = "sync-client", havingValue = "jdk")
public class JdkHttpClientAdapter implements SyncClientApi {

	private final HttpClient httpClient;
	private final URI baseUri;
	private final ObjectMapper objectMapper;

	/**
	 * Creates the client using the configured JSONPlaceholder base URL.
	 *
	 * @param baseUrl base URL configured by {@code clients.jsonplaceholder.base-url}
	 * @param objectMapper mapper used to encode and decode JSON
	 */
	public JdkHttpClientAdapter(
			@Value("${clients.jsonplaceholder.base-url}") String baseUrl,
			ObjectMapper objectMapper) {
		this.httpClient = HttpClient.newHttpClient();
		this.baseUri = URI.create(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
		this.objectMapper = objectMapper;
	}

	/** {@inheritDoc} */
	@Override
	public PostDto getPost(int postId) {
		return readPost(send(request("posts/" + postId).GET().build()));
	}

	/** {@inheritDoc} */
	@Override
	public List<PostDto> getPosts() {
		try {
			String body = send(request("posts").GET().build());
			return objectMapper.readValue(body, new TypeReference<>() {
			});
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize posts response", exception);
		}
	}

	/** {@inheritDoc} */
	@Override
	public PostDto createPost(PostDto post) {
		return sendPost("posts", "POST", post);
	}

	/** {@inheritDoc} */
	@Override
	public PostDto updatePost(int postId, PostDto post) {
		return sendPost("posts/" + postId, "PUT", post);
	}

	/** {@inheritDoc} */
	@Override
	public void deletePost(int postId) {
		send(request("posts/" + postId).DELETE().build());
	}

	private HttpRequest.Builder request(String path) {
		return HttpRequest.newBuilder(baseUri.resolve(path))
				.header("Accept", "application/json");
	}

	private PostDto sendPost(String path, String method, PostDto post) {
		try {
			String body = objectMapper.writeValueAsString(post);
			HttpRequest request = request(path)
					.header("Content-Type", "application/json")
					.method(method, HttpRequest.BodyPublishers.ofString(body))
					.build();
			return readPost(send(request));
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not serialize post request", exception);
		}
	}

	private PostDto readPost(String body) {
		try {
			return objectMapper.readValue(body, PostDto.class);
		} catch (JacksonException exception) {
			throw new IllegalStateException("Could not deserialize post response", exception);
		}
	}

	private String send(HttpRequest request) {
		try {
			HttpResponse<String> response = httpClient.send(
					request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new IllegalStateException(
						"JSONPlaceholder returned HTTP status " + response.statusCode());
			}
			return response.body();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while calling JSONPlaceholder", exception);
		} catch (IOException exception) {
			throw new IllegalStateException("Could not call JSONPlaceholder", exception);
		}
	}
}
