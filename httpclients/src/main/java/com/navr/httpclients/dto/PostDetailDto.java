package com.navr.httpclients.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAlias;

import java.time.LocalDate;

/**
 * Demonstrates common Jackson annotations for post detail responses.
 *
 * <ul>
 *   <li>{@link JsonProperty}: Defines public JSON names for the record components,
 *       such as {@code creatorId}, {@code postId}, {@code heading}, and {@code content}.</li>
 *   <li>{@link JsonAlias}: Accepts alternate input names; {@code heading} also accepts
 *       {@code title} and {@code subject} when deserializing.</li>
 *   <li>{@link JsonFormat}: Controls the text representation of values, such as
 *       formatting the published date and serializing the rating as a string.</li>
 *   <li>{@link JsonInclude}: Omits properties with {@code null} values from JSON.</li>
 *   <li>{@link JsonIgnoreProperties}: Ignores properties not declared by this DTO
 *       during deserialization.</li>
 *   <li>{@link JsonIgnore}: Excludes the implementation-only {@code internalCode}
 *       from JSON serialization and deserialization.</li>
 * </ul>
 *
 * @param userId identifier of the user who created the post
 * @param id identifier of the post
 * @param title post title
 * @param body post content
 * @param publishedDate date the post was published
 * @param rating post rating
 * @param internalCode implementation detail excluded from serialized responses
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PostDetailDto(
		@JsonProperty("creatorId") Integer userId,
		@JsonProperty("postId") Integer id,
		@JsonProperty("heading")
		@JsonAlias({"title", "subject"})
		String title,
		@JsonProperty("content") String body,
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
		LocalDate publishedDate,
		@JsonFormat(shape = JsonFormat.Shape.STRING)
		Double rating,
		@JsonIgnore String internalCode) {

	/**
	 * Creates a detail view from a basic post and demo-only values.
	 *
	 * @param post basic post returned by the upstream service
	 * @return populated post detail
	 */
	public static PostDetailDto from(PostDto post) {
		int postId = post.id() == null ? 1 : post.id();
		LocalDate publishedDate = LocalDate.of(2024, 1, ((postId - 1) % 28) + 1);
		Double rating = 1.0 + ((postId - 1) % 5);
		String internalCode = "post-" + postId;
		return new PostDetailDto(
				post.userId(),
				post.id(),
				post.title(),
				post.body(),
				publishedDate,
				rating,
				internalCode);
	}
}
