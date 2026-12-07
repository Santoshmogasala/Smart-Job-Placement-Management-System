package com.example.placement.controller;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.User;
import com.example.placement.service.TestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TestController {
    private final TestService service;

    public TestController(TestService service) { this.service = service; }

    // ----- question bank (staff only) -----
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/questions")
    public List<QuestionResponse> questions(@RequestParam(required = false) String category) { return service.listQuestions(category); }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponse createQuestion(@Valid @RequestBody QuestionRequest r) { return service.createQuestion(r); }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PutMapping("/questions/{id}")
    public QuestionResponse updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest r) { return service.updateQuestion(id, r); }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id) { service.deleteQuestion(id); }

    // ----- tests -----
    @GetMapping("/tests")
    public List<TestResponse> tests(@AuthenticationPrincipal User u) { return service.list(u); }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PostMapping("/tests")
    @ResponseStatus(HttpStatus.CREATED)
    public TestResponse createTest(@Valid @RequestBody TestRequest r) { return service.createTest(r); }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @PutMapping("/tests/{id}")
    public TestResponse updateTest(@PathVariable Long id, @Valid @RequestBody TestRequest r) { return service.updateTest(id, r); }

    // ----- attempts (student) -----
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/tests/{id}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public AttemptStartResponse start(@AuthenticationPrincipal User u, @PathVariable Long id) { return service.start(u, id); }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/attempts/{id}/submit")
    public AttemptResult submit(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody SubmitRequest r) {
        return service.submit(u, id, r);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/attempts/me")
    public List<AttemptResult> myAttempts(@AuthenticationPrincipal User u) { return service.myAttempts(u); }
}
