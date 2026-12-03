package com.makersacademy.acebook.model;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class PostTest {

<<<<<<< HEAD
	private final Post post = new Post("hello");
=======
    final private User user = new User("testuser123");
	final private Post post = new Post("hello", user, LocalDateTime.of(2025,11,14, 14, 14));
>>>>>>> aa0bc7ae6fff218512b235b7978d955ddba9eadb

	@Test
	public void postHasContent() {
		assertThat(post.getContent(), containsString("hello"));
	}
}
