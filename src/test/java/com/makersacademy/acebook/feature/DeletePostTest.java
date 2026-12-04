package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.service.CurrentUserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DeletePostTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private CurrentUserService currentUserService;

    private record CsrfSession(MockHttpSession session, CsrfToken token) {
    }

    private CsrfSession initCsrfSession() throws Exception {
        MvcResult result = mockMvc.perform(get("/posts")).andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        CsrfToken token = (CsrfToken) result.getRequest().getAttribute(CsrfToken.class.getName());
        if (token == null) {
            token = (CsrfToken) result.getRequest().getAttribute("_csrf");
        }
        return new CsrfSession(session, token);
    }

    private User userWithId(long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    @Test
    void ownerCanDeleteOwnPost() throws Exception {
        jdbcTemplate.update(
                "INSERT INTO users (id, username, name, enabled) VALUES (101, 'owner_user', 'Owner', true)"
        );
        jdbcTemplate.update(
                "INSERT INTO posts (id, content, user_id, created_at) VALUES (501, 'Post to delete', 101, NOW())"
        );

        when(currentUserService.getCurrentUser()).thenReturn(userWithId(101L));
        CsrfSession csrf = initCsrfSession();

        mockMvc.perform(post("/posts/501/delete")
                        .session(csrf.session())
                        .param(csrf.token().getParameterName(), csrf.token().getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attribute("postSuccess", "Post deleted."));

        entityManager.flush();

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts WHERE id = 501", Integer.class
        );
        assertThat(count).isZero();
    }

    @Test
    void cannotDeleteAnotherUsersPost() throws Exception {
        jdbcTemplate.update(
                "INSERT INTO users (id, username, name, enabled) VALUES (101, 'owner_user', 'Owner', true), (102, 'other_user', 'Other', true)"
        );
        jdbcTemplate.update(
                "INSERT INTO posts (id, content, user_id, created_at) VALUES (502, 'Other user post', 102, NOW())"
        );

        when(currentUserService.getCurrentUser()).thenReturn(userWithId(101L));
        CsrfSession csrf = initCsrfSession();

        mockMvc.perform(post("/posts/502/delete")
                        .session(csrf.session())
                        .param(csrf.token().getParameterName(), csrf.token().getToken()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attribute("postError", "You can only delete your own posts."));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts WHERE id = 502", Integer.class
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void getRequestToDeleteUrlIsNotAllowed() throws Exception {
        mockMvc.perform(get("/posts/502/delete"))
                .andExpect(status().is4xxClientError());
    }
}