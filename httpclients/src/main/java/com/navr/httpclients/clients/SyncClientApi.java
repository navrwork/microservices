package com.navr.httpclients.clients;

import com.navr.httpclients.dto.PostDto;

import java.util.List;

/**
 * Blocking CRUD operations supported by a post HTTP client.
 */
public interface SyncClientApi {

	/**
	 * Retrieves one post.
	 *
	 * @param postId identifier of the post to retrieve
	 * @return the requested post
	 */
	PostDto getPost(int postId);

	/**
	 * Retrieves all posts.
	 *
	 * @return all available posts
	 */
	List<PostDto> getPosts();

	/**
	 * Creates a post.
	 *
	 * @param post post data to send
	 * @return the created post as returned by the remote API
	 */
	PostDto createPost(PostDto post);

	/**
	 * Replaces an existing post.
	 *
	 * @param postId identifier of the post to replace
	 * @param post replacement post data
	 * @return the updated post as returned by the remote API
	 */
	PostDto updatePost(int postId, PostDto post);

	/**
	 * Deletes a post.
	 *
	 * @param postId identifier of the post to delete
	 */
	void deletePost(int postId);
}
