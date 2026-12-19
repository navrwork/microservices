package com.navr.httpclients;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.clients.resttemplate.JsonPlaceholderRestTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest(properties = "http.clients.sync-client=resttemplate")
class RestTemplateClientSelectionTests {

	@Autowired
	private SyncClientApi clientApi;

	@Test
	void selectsRestTemplateImplementation() {
		assertInstanceOf(JsonPlaceholderRestTemplate.class, clientApi);
	}
}
