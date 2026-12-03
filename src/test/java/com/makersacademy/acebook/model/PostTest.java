package com.makersacademy.acebook.model;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class PostTest {




    final private User user = new User("testuser123");
	final private Post post = new Post("hello", user, LocalDateTime.of(2025,11,14, 14, 14));


	@Test
	public void postHasContent() {
		assertThat(post.getContent(), containsString("hello"));
	}
}
