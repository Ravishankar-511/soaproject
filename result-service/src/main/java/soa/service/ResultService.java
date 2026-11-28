package soa.service;

import java.util.List;

import org.springframework.stereotype.Service;

import soa.entity.Result;
import soa.repository.ResultRepository;
import soa.exception.ResultNotFoundException;

@Service
public class ResultService {

    private final ResultRepository resultRepository;

    public ResultService(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    // Add result
    public Result addResult(Result result) {
        return resultRepository.save(result);
    }

    // Get all results
    public List<Result> getAllResults() {
        return resultRepository.findAll();
    }

    // Get result by ID
    public Result getResultById(Long id) {
        return resultRepository.findById(id)
                .orElseThrow(() -> new ResultNotFoundException(id));
    }

    // Update result
    public Result updateResult(Long id, Result result) {

        Result existingResult = resultRepository.findById(id)
                .orElseThrow(() -> new ResultNotFoundException(id));

        existingResult.setStudentId(result.getStudentId());
        existingResult.setSubject(result.getSubject());
        existingResult.setMarks(result.getMarks());
        existingResult.setGrade(result.getGrade());

        return resultRepository.save(existingResult);
    }

    // Delete result
    public void deleteResult(Long id) {

        if (!resultRepository.existsById(id)) {
            throw new ResultNotFoundException(id);
        }

        resultRepository.deleteById(id);
    }

    // Get results by student ID
    public List<Result> getResultsByStudentId(Long studentId) {
        return resultRepository.findByStudentId(studentId);
    }
}