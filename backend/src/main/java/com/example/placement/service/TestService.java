package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestService {
    private static final long GRACE_SECONDS = 60;

    private final QuestionRepository questions;
    private final TestRepository tests;
    private final TestQuestionRepository testQuestions;
    private final TestAttemptRepository attempts;
    private final TestAnswerRepository answers;
    private final NotificationService notifications;

    public TestService(QuestionRepository questions, TestRepository tests, TestQuestionRepository testQuestions,
                       TestAttemptRepository attempts, TestAnswerRepository answers, NotificationService notifications) {
        this.questions = questions;
        this.tests = tests;
        this.testQuestions = testQuestions;
        this.attempts = attempts;
        this.answers = answers;
        this.notifications = notifications;
    }

    // ---------- question bank (admin / recruiter) ----------
    @Transactional(readOnly = true)
    public List<QuestionResponse> listQuestions(String category) {
        List<Question> list = (category == null || category.isBlank()) ? questions.findAll() : questions.findByCategoryIgnoreCase(category);
        return list.stream().map(QuestionResponse::from).toList();
    }

    @Transactional
    public QuestionResponse createQuestion(QuestionRequest r) { return QuestionResponse.from(questions.save(apply(new Question(), r))); }

    @Transactional
    public QuestionResponse updateQuestion(Long id, QuestionRequest r) {
        Question q = questions.findById(id).orElseThrow(() -> ApiException.notFound("Question"));
        return QuestionResponse.from(apply(q, r));
    }

    @Transactional
    public void deleteQuestion(Long id) {
        if (!questions.existsById(id)) throw ApiException.notFound("Question");
        if (testQuestions.existsByQuestionId(id)) throw ApiException.conflict("Question is used by a test and cannot be deleted");
        questions.deleteById(id);
    }

    private Question apply(Question q, QuestionRequest r) {
        q.setQuestionText(r.questionText());
        q.setOptionA(r.optionA());
        q.setOptionB(r.optionB());
        q.setOptionC(r.optionC());
        q.setOptionD(r.optionD());
        q.setCorrectOption(r.correctOption().toUpperCase());
        q.setCategory(r.category());
        q.setDifficulty(r.difficulty());
        return q;
    }

    // ---------- tests ----------
    @Transactional
    public TestResponse createTest(TestRequest r) { return saveTest(new Test(), r); }

    @Transactional
    public TestResponse updateTest(Long id, TestRequest r) {
        Test t = tests.findById(id).orElseThrow(() -> ApiException.notFound("Test"));
        testQuestions.deleteByTestId(id);
        testQuestions.flush();
        return saveTest(t, r);
    }

    private TestResponse saveTest(Test t, TestRequest r) {
        t.setTitle(r.title());
        t.setDescription(r.description());
        t.setDurationMinutes(r.durationMinutes());
        t.setActive(r.active());
        tests.save(t);
        for (TestQuestionRef ref : r.questions()) {
            Question q = questions.findById(ref.questionId())
                    .orElseThrow(() -> ApiException.badRequest("Question " + ref.questionId() + " does not exist"));
            TestQuestion tq = new TestQuestion();
            tq.setTest(t);
            tq.setQuestion(q);
            tq.setMarks(ref.marks());
            testQuestions.save(tq);
        }
        return toResponse(t);
    }

    @Transactional(readOnly = true)
    public List<TestResponse> list(User user) {
        List<Test> list = user.getRole() == Role.STUDENT ? tests.findByActiveTrue() : tests.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    private TestResponse toResponse(Test t) {
        List<TestQuestion> tqs = testQuestions.findByTestId(t.getId());
        return new TestResponse(t.getId(), t.getTitle(), t.getDescription(), t.getDurationMinutes(), t.isActive(),
                tqs.size(), tqs.stream().mapToInt(TestQuestion::getMarks).sum());
    }

    // ---------- attempts ----------
    @Transactional
    public AttemptStartResponse start(User student, Long testId) {
        Test t = tests.findById(testId).orElseThrow(() -> ApiException.notFound("Test"));
        if (!t.isActive()) throw ApiException.badRequest("This test is not active");

        TestAttempt attempt = attempts.findFirstByTestIdAndStudentIdAndStatus(testId, student.getId(), AttemptStatus.IN_PROGRESS)
                .orElse(null);
        // an expired in-progress attempt is abandoned and a new one starts
        if (attempt != null && expired(attempt)) {
            attempt.setStatus(AttemptStatus.SUBMITTED);
            attempt.setSubmittedAt(Instant.now());
            attempt = null;
        }
        List<TestQuestion> tqs = testQuestions.findByTestId(testId);
        if (tqs.isEmpty()) throw ApiException.badRequest("This test has no questions");
        if (attempt == null) {
            attempt = new TestAttempt();
            attempt.setTest(t);
            attempt.setStudent(student);
            attempt.setTotalMarks(tqs.stream().mapToInt(TestQuestion::getMarks).sum());
            attempts.save(attempt);
        }
        return new AttemptStartResponse(attempt.getId(), t.getId(), t.getTitle(), t.getDurationMinutes(),
                attempt.getStartedAt(), tqs.stream().map(QuestionPublic::from).toList());
    }

    private boolean expired(TestAttempt a) {
        return Duration.between(a.getStartedAt(), Instant.now()).getSeconds()
                > a.getTest().getDurationMinutes() * 60L + GRACE_SECONDS;
    }

    @Transactional
    public AttemptResult submit(User student, Long attemptId, SubmitRequest req) {
        TestAttempt attempt = attempts.findById(attemptId).orElseThrow(() -> ApiException.notFound("Attempt"));
        if (!attempt.getStudent().getId().equals(student.getId())) throw ApiException.forbidden("Not your attempt");
        if (attempt.getStatus() == AttemptStatus.SUBMITTED) throw ApiException.conflict("Attempt already submitted");

        Map<Long, String> chosen = new HashMap<>();
        for (AnswerDto a : req.answers()) chosen.put(a.questionId(), a.selectedOption());

        // If the time limit has passed (plus grace), the attempt is closed with score 0.
        boolean late = expired(attempt);
        int score = 0;
        for (TestQuestion tq : testQuestions.findByTestId(attempt.getTest().getId())) {
            String sel = chosen.get(tq.getQuestion().getId());
            boolean correct = !late && sel != null && sel.equalsIgnoreCase(tq.getQuestion().getCorrectOption());
            if (correct) score += tq.getMarks();
            TestAnswer ans = new TestAnswer();
            ans.setAttempt(attempt);
            ans.setQuestion(tq.getQuestion());
            ans.setSelectedOption(sel == null ? null : sel.toUpperCase());
            ans.setCorrect(correct);
            answers.save(ans);
        }
        attempt.setScore(score);
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setSubmittedAt(Instant.now());
        notifications.notify(student, "You scored " + score + "/" + attempt.getTotalMarks() + " in " + attempt.getTest().getTitle() + ".", "TEST_RESULT");
        return AttemptResult.from(attempt);
    }

    @Transactional(readOnly = true)
    public List<AttemptResult> myAttempts(User student) {
        return attempts.findByStudentIdOrderByStartedAtDesc(student.getId()).stream().map(AttemptResult::from).toList();
    }
}
