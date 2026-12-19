package com.navr.httpclients.dto;

/**
 * A post exchanged with the JSONPlaceholder API.
 *
 * @param userId identifier of the user who created the post
 * @param id identifier of the post; may be absent when creating a post
 * @param title post title
 * @param body post content
 */
public record PostDto(Integer userId, Integer id, String title, String body) {
}
