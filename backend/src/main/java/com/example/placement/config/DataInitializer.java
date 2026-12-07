package com.example.placement.config;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.Role;
import com.example.placement.entity.User;
import com.example.placement.repository.QuestionRepository;
import com.example.placement.repository.UserRepository;
import com.example.placement.service.TestService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/** Seeds an admin account and a small sample aptitude test on first start. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(UserRepository users, QuestionRepository questions, TestService tests, PasswordEncoder encoder,
                           @Value("${app.admin.email}") String adminEmail, @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (!users.existsByEmail(adminEmail)) {
                User a = new User();
                a.setFullName("System Admin");
                a.setEmail(adminEmail);
                a.setPasswordHash(encoder.encode(adminPassword));
                a.setRole(Role.ADMIN);
                users.save(a);
            }
            if (questions.count() == 0) {
                List<QuestionRequest> qs = List.of(
                        q("If A:B = 2:3 and B:C = 4:5, find A:C.", "8:15", "2:5", "4:15", "6:5", "A", "Quantitative", "MEDIUM"),
                        q("What is 15% of 200?", "20", "25", "30", "35", "C", "Quantitative", "EASY"),
                        q("Find the next number: 2, 6, 12, 20, ?", "28", "30", "32", "36", "B", "Logical Reasoning", "MEDIUM"),
                        q("Choose the synonym of 'Rapid'.", "Slow", "Quick", "Late", "Weak", "B", "Verbal", "EASY"),
                        q("Which keyword is used to inherit a class in Java?", "implements", "inherits", "extends", "super", "C", "Java", "EASY"),
                        q("Which SQL clause filters grouped records?", "WHERE", "HAVING", "ORDER BY", "LIMIT", "B", "SQL", "EASY"));
                List<TestQuestionRef> refs = qs.stream()
                        .map(r -> new TestQuestionRef(tests.createQuestion(r).id(), 1)).toList();
                tests.createTest(new TestRequest("General Aptitude Test",
                        "Quantitative, reasoning, verbal, Java and SQL basics", 15, true, refs));
            }
        };
    }

    private static QuestionRequest q(String t, String a, String b, String c, String d, String ans, String cat, String diff) {
        return new QuestionRequest(t, a, b, c, d, ans, cat, diff);
    }
}
