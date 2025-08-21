package com.sc.datastore.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sc.datastore.persistence.PostRepository;
import com.sc.datastore.dto.Post;

public class PostService {

	private final HttpClient client = HttpClient.newHttpClient();
	private final ExecutorService executorService = Executors.newFixedThreadPool(5);
	private final PostRepository postRepository;

	private final ObjectMapper mapper = new ObjectMapper();
	private final String BASE_URL = "https://jsonplaceholder.typicode.com/";

	public PostService(PostRepository postRepository) {
		this.postRepository = postRepository;
	}

	public void fetchAndStorePosts(int size) {
		System.out.println("fetching posts");
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL+"posts"))
				.timeout(Duration.of(2, ChronoUnit.MINUTES))
				.GET()
				.build();


		CompletableFuture.supplyAsync(() -> {
					try {

						HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
						return response.body();
					} catch (Exception e){

						throw new RuntimeException(e);
					}
				}).thenApply(this::parsePosts)
				.thenAccept(posts -> {
					try {
						posts.forEach(post-> {
							System.out.println(post.getTitle());
						});
						postRepository.insertPosts(posts, size);
					}
					catch (Exception e) {
						e.printStackTrace();
						throw new RuntimeException(e);
					}
				});

	}

	private List<Post> parsePosts(String json){
		try {
			return mapper.readValue(json, new TypeReference<List<Post>>() {});
		} catch (Exception e){
			e.printStackTrace();
			throw new RuntimeException("Error while reading results", e);
		}
	}

}
