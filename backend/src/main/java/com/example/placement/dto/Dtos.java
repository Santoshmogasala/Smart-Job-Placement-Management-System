package com.example.placement.dto;

import com.example.placement.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** All request/response models, grouped for readability. */
public final class Dtos {
    private Dtos() {}

    // ---------- auth ----------
    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password,
            @NotNull Role role,
            String phone, String college, String degree, Integer graduationYear, String skills,
            String companyName) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record UserResponse(Long id, String fullName, String email, Role role, boolean active, Instant createdAt) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isActive(), u.getCreatedAt());
        }
    }

    public record AuthResponse(String token, UserResponse user) {}

    // ---------- profiles ----------
    public record StudentProfileDto(String phone, String college, String degree, Integer graduationYear,
                                    String skills, String resumePath) {
        public static StudentProfileDto from(StudentProfile p) {
            return new StudentProfileDto(p.getPhone(), p.getCollege(), p.getDegree(), p.getGraduationYear(),
                    p.getSkills(), p.getResumePath());
        }
    }

    public record RecruiterProfileDto(String companyName, String contactPhone) {
        public static RecruiterProfileDto from(RecruiterProfile p) {
            return new RecruiterProfileDto(p.getCompanyName(), p.getContactPhone());
        }
    }

    // ---------- jobs ----------
    public record JobRequest(
            @NotBlank String title,
            String companyName,
            @NotBlank String description,
            String location,
            @PositiveOrZero Double salaryMin,
            @PositiveOrZero Double salaryMax,
            String experienceLevel,
            JobType jobType,
            String skills,
            LocalDate lastDate) {}

    public record JobResponse(Long id, String title, String company, String description, String location,
                              Double salaryMin, Double salaryMax, String experienceLevel, JobType jobType,
                              String skills, LocalDate lastDate, JobStatus status, Instant createdAt,
                              Long recruiterId) {
        public static JobResponse from(Job j) {
            return new JobResponse(j.getId(), j.getTitle(), j.getCompanyName(), j.getDescription(), j.getLocation(),
                    j.getSalaryMin(), j.getSalaryMax(), j.getExperienceLevel(), j.getJobType(), j.getSkills(),
                    j.getLastDate(), j.getStatus(), j.getCreatedAt(), j.getRecruiter().getId());
        }
    }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}

    // ---------- applications ----------
    public record ApplyRequest(String resumePath) {}

    public record StatusRequest(@NotNull ApplicationStatus status) {}

    public record ApplicationResponse(Long id, Long jobId, String jobTitle, String company, Long studentId,
                                      String studentName, String studentEmail, String college, String skills,
                                      ApplicationStatus status, Instant appliedAt, String resumePath) {
        public static ApplicationResponse from(Application a, StudentProfile sp) {
            return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(),
                    a.getJob().getCompanyName(), a.getStudent().getId(), a.getStudent().getFullName(),
                    a.getStudent().getEmail(), sp == null ? null : sp.getCollege(), sp == null ? null : sp.getSkills(),
                    a.getStatus(), a.getAppliedAt(), a.getResumePath());
        }
    }

    // ---------- aptitude tests ----------
    public record QuestionRequest(
            @NotBlank String questionText,
            @NotBlank String optionA, @NotBlank String optionB, @NotBlank String optionC, @NotBlank String optionD,
            @NotBlank @Pattern(regexp = "[ABCDabcd]", message = "correctOption must be A, B, C or D") String correctOption,
            String category, String difficulty) {}

    /** Admin/recruiter view (includes the correct answer). */
    public record QuestionResponse(Long id, String questionText, String optionA, String optionB, String optionC,
                                   String optionD, String correctOption, String category, String difficulty) {
        public static QuestionResponse from(Question q) {
            return new QuestionResponse(q.getId(), q.getQuestionText(), q.getOptionA(), q.getOptionB(), q.getOptionC(),
                    q.getOptionD(), q.getCorrectOption(), q.getCategory(), q.getDifficulty());
        }
    }

    /** Student view: no correct answer. */
    public record QuestionPublic(Long id, String questionText, String optionA, String optionB, String optionC,
                                 String optionD, String category, int marks) {
        public static QuestionPublic from(TestQuestion tq) {
            Question q = tq.getQuestion();
            return new QuestionPublic(q.getId(), q.getQuestionText(), q.getOptionA(), q.getOptionB(), q.getOptionC(),
                    q.getOptionD(), q.getCategory(), tq.getMarks());
        }
    }

    public record TestQuestionRef(@NotNull Long questionId, @Min(1) int marks) {}

    public record TestRequest(@NotBlank String title, String description, @Min(1) int durationMinutes,
                              boolean active, @NotEmpty @Valid List<TestQuestionRef> questions) {}

    public record TestResponse(Long id, String title, String description, int durationMinutes, boolean active,
                               int questionCount, int totalMarks) {}

    public record AttemptStartResponse(Long attemptId, Long testId, String title, int durationMinutes,
                                       Instant startedAt, List<QuestionPublic> questions) {}

    public record AnswerDto(@NotNull Long questionId, String selectedOption) {}

    public record SubmitRequest(@NotNull @Valid List<AnswerDto> answers) {}

    public record AttemptResult(Long id, Long testId, String testTitle, int score, int totalMarks,
                                AttemptStatus status, Instant startedAt, Instant submittedAt) {
        public static AttemptResult from(TestAttempt a) {
            return new AttemptResult(a.getId(), a.getTest().getId(), a.getTest().getTitle(), a.getScore(),
                    a.getTotalMarks(), a.getStatus(), a.getStartedAt(), a.getSubmittedAt());
        }
    }

    // ---------- interviews ----------
    public record InterviewRequest(@NotNull LocalDateTime scheduledAt, @NotBlank String interviewType,
                                   String meetingLink) {}

    public record InterviewResponse(Long id, Long applicationId, String jobTitle, String company,
                                    String studentName, LocalDateTime scheduledAt, String interviewType,
                                    String meetingLink, InterviewStatus status) {
        public static InterviewResponse from(Interview i) {
            Application a = i.getApplication();
            return new InterviewResponse(i.getId(), a.getId(), a.getJob().getTitle(), a.getJob().getCompanyName(),
                    a.getStudent().getFullName(), i.getScheduledAt(), i.getInterviewType(), i.getMeetingLink(),
                    i.getStatus());
        }
    }

    // ---------- notifications ----------
    public record NotificationResponse(Long id, String message, String type, boolean read, Instant createdAt) {
        public static NotificationResponse from(Notification n) {
            return new NotificationResponse(n.getId(), n.getMessage(), n.getType(), n.getReadAt() != null,
                    n.getCreatedAt());
        }
    }

    public record ActiveRequest(boolean active) {}
}
