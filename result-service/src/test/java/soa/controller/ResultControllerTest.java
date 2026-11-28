
package soa.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import soa.entity.Result;
import soa.service.ResultService;

@ExtendWith(MockitoExtension.class)
class ResultControllerTest {

    @Mock
    private ResultService resultService;

    @InjectMocks
    private ResultController resultController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Result result;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(resultController)
                .build();

        objectMapper = new ObjectMapper();

        result = new Result(
                1L,
                10L,
                "Cloud Computing",
                90.0,
                "A+"
        );
    }

    // 1. Get all results
    @Test
    void testGetAllResults() throws Exception {

        when(resultService.getAllResults())
                .thenReturn(List.of(result));

        mockMvc.perform(get("/results"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject")
                        .value("Cloud Computing"));
    }

    // 2. Get result by ID
    @Test
    void testGetResultById() throws Exception {

        when(resultService.getResultById(1L))
                .thenReturn(result);

        mockMvc.perform(get("/results/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(90.0));
    }

    // 3. Add result
    @Test
    void testAddResult() throws Exception {

        when(resultService.addResult(any(Result.class)))
                .thenReturn(result);

        mockMvc.perform(post("/results")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(result)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value("A+"));
    }

    // 4. Update result
    @Test
    void testUpdateResult() throws Exception {

        when(resultService.updateResult(
                eq(1L), any(Result.class)))
                .thenReturn(result);

        mockMvc.perform(put("/results/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(result)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(90.0));
    }

    // 5. Delete result
    @Test
    void testDeleteResult() throws Exception {

        doNothing().when(resultService).deleteResult(1L);

        mockMvc.perform(delete("/results/1"))
                .andExpect(status().isNoContent());

        verify(resultService).deleteResult(1L);
    }

    // 6. Get results by student ID
    @Test
    void testGetResultsByStudentId() throws Exception {

        when(resultService.getResultsByStudentId(10L))
                .thenReturn(List.of(result));

        mockMvc.perform(get("/results/student/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(10));
    }
}
