package com.sc.datastore.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sc.datastore.dto.Post;
import com.sc.datastore.persistence.PostRepository;
import com.sc.datastore.service.PostService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class PostController implements HttpHandler {

	private final PostService postService;

	private final PostRepository postRepository;
	private final ObjectMapper mapper = new ObjectMapper();

	public PostController(PostService postService, PostRepository postRepository) {
		this.postService = postService;
		this.postRepository = postRepository;
	}

	@Override
	public void handle(HttpExchange exchange) throws IOException {
		if ("GET".equals(exchange.getRequestMethod())) {

			String path = exchange.getRequestURI().getPath();
			String[] parts = path.split("/");

			String query = exchange.getRequestURI().getQuery();

			Map<String, String> params = parseQuery(query);
			int page = Integer.parseInt(params.getOrDefault("page", "1"));
			int size = Integer.parseInt(params.getOrDefault("size", "10"));

			List<Post> posts = postRepository.getPosts(page, size);
			String response = mapper.writeValueAsString(posts);

			exchange.sendResponseHeaders(200, response.getBytes().length);

			try(OutputStream os = exchange.getResponseBody()) {
				os.write(response.getBytes());
			}

		} else {
			exchange.sendResponseHeaders(405, -1);
		}
	}

//	private void handleList(HttpExchange exchange){
//		CompletableFuture.supplyAsync(() -> postService.)
//	}

	private Map<String, String> parseQuery (String query){
		if (query == null || query.isEmpty()) return Map.of();
		return Arrays.stream(query.split("&"))
				.map(s->s.split("="))
				.collect(Collectors.toMap(a -> a[0], a-> a.length > 1 ? a[1]: ""));
	}
}
