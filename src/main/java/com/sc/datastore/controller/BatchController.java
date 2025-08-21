package com.sc.datastore.controller;

import java.io.IOException;
import java.io.OutputStream;

import com.sc.datastore.service.PostService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class BatchController implements HttpHandler {

	private final PostService postService;

	public BatchController(PostService postService) {
		this.postService = postService;
	}

	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if ("GET".equals(exchange.getRequestMethod())){

			String path = exchange.getRequestURI().getPath();

			postService.fetchAndStorePosts(100);

			String response = "Fetching and inserting posts asynchronously...";
			exchange.sendResponseHeaders(200, response.length());

			try(OutputStream os = exchange.getResponseBody()) {
				os.write(response.getBytes());
			}

		} else {
			exchange.sendResponseHeaders(405, -1);
		}
	}
}
