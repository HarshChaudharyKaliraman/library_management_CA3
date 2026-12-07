package com.library.borrow;

import com.library.borrow.dto.BookDTO;
import com.library.borrow.dto.UserDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BorrowRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestTemplate restTemplate;

    @Test
    void shouldBorrowAndReturnBook() throws Exception {
        UserDTO user = new UserDTO();
        user.setId(1L);
        user.setName("Alice");
        user.setEmail("alice@example.com");

        BookDTO book = new BookDTO();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setAvailableCopies(2);

        when(restTemplate.getForObject("http://localhost:8082/users/1", UserDTO.class)).thenReturn(user);
        when(restTemplate.getForObject("http://localhost:8081/books/1", BookDTO.class)).thenReturn(book);

        mockMvc.perform(post("/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\": 1, \"userId\": 1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.userId").value(1));

        mockMvc.perform(get("/borrow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookId").value(1));

        mockMvc.perform(put("/borrow/return/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnDate").isNotEmpty());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
