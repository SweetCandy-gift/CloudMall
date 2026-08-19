package com.cloudmall.order.web;

import com.cloudmall.common.dto.UserDTO;
import com.cloudmall.order.client.UserClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RemoteUserController.class)
class RemoteUserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserClient userClient;

    @Test
    void shouldDelegateUserQueryToFeignClient() throws Exception {
        when(userClient.getUser(9L)).thenReturn(new UserDTO(9L, "user-9", "演示用户9"));

        mockMvc.perform(get("/remote/users/{id}", 9L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.username").value("user-9"))
                .andExpect(jsonPath("$.displayName").value("演示用户9"));

        verify(userClient).getUser(9L);
    }
}
