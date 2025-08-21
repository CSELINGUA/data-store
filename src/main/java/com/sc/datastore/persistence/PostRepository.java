package com.sc.datastore.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.sc.datastore.dto.Post;

public class PostRepository {
	private final String dbUrl = "jdbc:sqlite:posts.db";
//	public PostRepository(String dbUrl){
//		this.dbUrl = dbUrl;
//	}

	public PostRepository() throws Exception {
		setUpDatabase();
	}

	public void setUpDatabase() throws Exception {
		System.out.println("about to setup database");
		try (Connection conn = DriverManager.getConnection(dbUrl);
		Statement statement = conn.createStatement()){
			statement.execute(
					"CREATE TABLE IF NOT EXISTS posts (id INTEGER PRIMARY KEY AUTOINCREMENT, userId INTEGER, title TEXT, body TEXT)");

		}
	}

	public void insertPosts(List<Post> posts, int size) throws Exception{
		System.out.println("size of posts received: "+ posts.size());
		try (Connection conn = DriverManager.getConnection(dbUrl)) {
			String sql = "INSERT INTO posts (title, body) values (?, ?)";

			try (PreparedStatement preparedStatement = conn.prepareStatement(sql)){
				for (int i = 0; i< Math.min(size, posts.size()); i++) {
					Post post = posts.get(i);
//					preparedStatement.setInt(1, post.getId());
//					preparedStatement.setInt(2, post.getUserId());
					preparedStatement.setString(1, post.getTitle());
					preparedStatement.setString(2, post.getBody());
					preparedStatement.addBatch();

				}
				preparedStatement.executeBatch();
			}
		}
	}

	public List<Post> getPosts(int page, int size){
		List<Post> posts = new ArrayList<>();
		String sql = "SELECT * FROM posts LIMIT ? OFFSET ?";
		int offset = (page - 1) * size;

		try (Connection conn = DriverManager.getConnection(dbUrl);
		     PreparedStatement preparedStatement = conn.prepareStatement(sql)){
			preparedStatement.setInt(1, size);
			preparedStatement.setInt(2, offset);

			ResultSet rs = preparedStatement.executeQuery();
			while(rs.next()){
				Post post = new Post();
				post.setId(rs.getInt("id"));
				post.setTitle(rs.getString("title"));
				post.setBody(rs.getString("body"));
				posts.add(post);
			}
		} catch (Exception e){
			e.printStackTrace();

		}

		return posts;
	}

}
