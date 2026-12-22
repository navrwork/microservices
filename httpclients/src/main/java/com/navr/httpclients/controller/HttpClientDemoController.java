package com.navr.httpclients.controller;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.dto.PostDetailDto;
import com.navr.httpclients.dto.PostDto;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes local HTTP endpoints that demonstrate calls to the posts API.
 */
@RestController
@RequestMapping("/api/posts")
public class HttpClientDemoController {

	private final SyncClientApi clientApi;

    /**
     * Creates the controller with the selected post client.
     *
     * @param clientApi client used to call the remote posts API
     */
	public HttpClientDemoController(SyncClientApi clientApi) {
		this.clientApi = clientApi;
	}

    /**
     * Retrieves a post from the configured remote API.
     *
     * @param postId identifier of the post to retrieve
     * @return the requested post
     */
	@GetMapping("/{postId}")
	public PostDto getPost(@PathVariable int postId) {
		return clientApi.getPost(postId);
	}

	/**
	 * Retrieves a post detail view with formatted date and numeric fields.
	 *
	 * @param postId identifier of the post to retrieve
	 * @return post detail with Jackson-formatted additional fields
	 */
	@GetMapping("/detail/{postId}")
	public PostDetailDto getPostDetail(@PathVariable int postId) {
		return PostDetailDto.from(clientApi.getPost(postId));
	}

	/**
	 * Retrieves all posts from the configured remote API.
	 *
	 * @return all posts
	 */
	@GetMapping
	public List<PostDto> getPosts() {
		return clientApi.getPosts();
	}

	/**
	 * Creates a post through the configured remote API.
	 *
	 * @param post post data to create
	 * @return the created post
	 */
	@PostMapping
	public PostDto createPost(@RequestBody PostDto post) {
		return clientApi.createPost(post);
	}

	/**
	 * Updates a post through the configured remote API.
	 *
	 * @param postId identifier of the post to update
	 * @param post replacement post data
	 * @return the updated post
	 */
	@PutMapping("/{postId}")
	public PostDto updatePost(@PathVariable int postId, @RequestBody PostDto post) {
		return clientApi.updatePost(postId, post);
	}

	/**
	 * Deletes a post through the configured remote API.
	 *
	 * @param postId identifier of the post to delete
	 */
	@DeleteMapping("/{postId}")
	public void deletePost(@PathVariable int postId) {
		clientApi.deletePost(postId);
	}
}
