package com.navr.httpclients;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.controller.HttpClientDemoController;
import com.navr.httpclients.dto.PostDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@SpringBootTest
class HttpclientsApplicationTests {

	private MockMvc mockMvc;
	private SyncClientApi clientApi;

	@BeforeEach
	void setUp() {
		clientApi = mock(SyncClientApi.class);
		mockMvc = standaloneSetup(new HttpClientDemoController(clientApi)).build();
	}

	@Test
	void getPostReturnsPostFromClient() throws Exception {
		when(clientApi.getPost(1)).thenReturn(
				new PostDto(1, 1, "Example post", "Example body"));

		mockMvc.perform(get("/api/posts/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.userId").value(1))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.title").value("Example post"))
				.andExpect(jsonPath("$.body").value("Example body"));
	}
}
