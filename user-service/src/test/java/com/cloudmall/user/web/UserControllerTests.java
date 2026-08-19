package com.cloudmall.user.web;

import com.cloudmall.user.dto.UserLoginDTO;
import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.service.UserService;
import com.cloudmall.user.vo.LoginVO;
import com.cloudmall.user.vo.UserVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void shouldRegisterUser() throws Exception {
        when(userService.register(any(UserRegisterDTO.class)))
                .thenReturn(new UserVO(1L, "alice", "Alice", "13800138000", 1));

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "alice",
                                  "password": "password123",
                                  "nickname": "Alice",
                                  "phone": "13800138000"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.nickname").value("Alice"))
                .andExpect(jsonPath("$.displayName").value("Alice"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRejectInvalidRegistration() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"a","password":"short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void shouldLoginAndReturnToken() throws Exception {
        when(userService.login(any(UserLoginDTO.class))).thenReturn(new LoginVO("signed-jwt"));

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"alice","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("signed-jwt"));
    }

    @Test
    void shouldReturnPersistedUser() throws Exception {
        when(userService.getById(7L))
                .thenReturn(new UserVO(7L, "user-7", "演示用户7", null, 1));

        mockMvc.perform(get("/users/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.username").value("user-7"))
                .andExpect(jsonPath("$.nickname").value("演示用户7"))
                .andExpect(jsonPath("$.displayName").value("演示用户7"));
    }
}
