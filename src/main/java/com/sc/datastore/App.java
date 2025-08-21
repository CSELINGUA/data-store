package com.sc.datastore;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

import com.sc.datastore.controller.BatchController;
import com.sc.datastore.controller.PostController;
import com.sc.datastore.persistence.PostRepository;
import com.sc.datastore.service.PostService;
import com.sun.net.httpserver.HttpServer;

public class App {

	public static void main(String[] args) throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

		PostRepository postRepository = new PostRepository();

		PostService postService = new PostService(postRepository);
		server.createContext("/fetch", new PostController(postService, postRepository));

		server.createContext("/batch_insert", new BatchController(postService));

		server.setExecutor(Executors.newFixedThreadPool(3));
		server.start();

		System.out.println("Server running at http://localhost:8080/fetch");
		System.out.println("Server running at http://localhost:8080/batch_insert");

	}
}
