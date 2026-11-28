
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.entity.Result;
import soa.exception.ResultNotFoundException;
import soa.repository.ResultRepository;

@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock
    private ResultRepository resultRepository;

    @InjectMocks
    private ResultService resultService;

    private Result result;

    @BeforeEach
    void setUp() {
        result = new Result(
                1L,
                10L,
                "Cloud Computing",
                90.0,
                "A+"
        );
    }

    // 1. Add result
    @Test
    void testAddResult() {

        when(resultRepository.save(result))
                .thenReturn(result);

        Result response = resultService.addResult(result);

        assertEquals("Cloud Computing", response.getSubject());
        assertEquals(90.0, response.getMarks());
        assertEquals("A+", response.getGrade());

        verify(resultRepository).save(result);
    }

    // 2. Get all results
    @Test
    void testGetAllResults() {

        when(resultRepository.findAll())
                .thenReturn(Arrays.asList(result));

        List<Result> response = resultService.getAllResults();

        assertEquals(1, response.size());
        assertEquals("Cloud Computing", response.get(0).getSubject());
    }

    // 3. Get result by ID
    @Test
    void testGetResultById() {

        when(resultRepository.findById(1L))
                .thenReturn(Optional.of(result));

        Result response = resultService.getResultById(1L);

        assertEquals(10L, response.getStudentId());
        assertEquals("A+", response.getGrade());
    }

    // 4. Result not found
    @Test
    void testResultNotFound() {

        when(resultRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResultNotFoundException.class,
                () -> resultService.getResultById(999L)
        );
    }

    // 5. Update result
    @Test
    void testUpdateResult() {

        Result updatedResult = new Result(
                1L,
                10L,
                "Cloud Computing",
                95.0,
                "A+"
        );

        when(resultRepository.findById(1L))
                .thenReturn(Optional.of(result));

        when(resultRepository.save(any(Result.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Result response = resultService.updateResult(1L, updatedResult);

        assertEquals(95.0, response.getMarks());
        assertEquals("A+", response.getGrade());

        verify(resultRepository).save(any(Result.class));
    }

    // 6. Delete result
    @Test
    void testDeleteResult() {

        when(resultRepository.existsById(1L))
                .thenReturn(true);

        resultService.deleteResult(1L);

        verify(resultRepository).deleteById(1L);
    }

    // 7. Delete result not found
    @Test
    void testDeleteResultNotFound() {

        when(resultRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                ResultNotFoundException.class,
                () -> resultService.deleteResult(999L)
        );
    }

    // 8. Get results by student ID
    @Test
    void testGetResultsByStudentId() {

        when(resultRepository.findByStudentId(10L))
                .thenReturn(Arrays.asList(result));

        List<Result> response = resultService.getResultsByStudentId(10L);

        assertEquals(1, response.size());
        assertEquals(10L, response.get(0).getStudentId());
    }
}
