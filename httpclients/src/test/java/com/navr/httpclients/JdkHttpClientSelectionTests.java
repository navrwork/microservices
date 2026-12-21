package com.navr.httpclients;

import com.navr.httpclients.clients.SyncClientApi;
import com.navr.httpclients.clients.jdk.JdkHttpClientAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@SpringBootTest(properties = "http.clients.sync-client=jdk")
class JdkHttpClientSelectionTests {

	@Autowired
	private SyncClientApi clientApi;

	@Test
	void selectsJdkHttpClientImplementation() {
		assertInstanceOf(JdkHttpClientAdapter.class, clientApi);
	}
}
