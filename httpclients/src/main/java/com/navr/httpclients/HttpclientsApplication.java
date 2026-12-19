package com.navr.httpclients;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bootstraps the HTTP clients learning application.
 */
@SpringBootApplication
public class HttpclientsApplication {

	/**
	 * Creates the application bootstrap class.
	 */
	public HttpclientsApplication() {
	}

	/**
	 * Starts the Spring application.
	 *
	 * @param args command-line arguments passed to the application
	 */
	public static void main(String[] args) {
		SpringApplication.run(HttpclientsApplication.class, args);
	}

}
