package com.example.placement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PlacementFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private JsonNode call(MockHttpServletRequestBuilder b, String token, String body, int expected) throws Exception {
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (body != null) b.contentType(MediaType.APPLICATION_JSON).content(body);
        MvcResult r = mvc.perform(b).andExpect(status().is(expected)).andReturn();
        String s = r.getResponse().getContentAsString();
        return s.isBlank() ? null : om.readTree(s);
    }

    @Test
    void fullPlacementFlow() throws Exception {
        // unauthenticated access is rejected
        call(get("/api/jobs"), null, null, 401);

        String rec = call(post("/api/auth/register"), null,
                "{\"fullName\":\"Rita Recruiter\",\"email\":\"rita@acme.com\",\"password\":\"secret1\",\"role\":\"RECRUITER\",\"companyName\":\"Acme\"}", 201)
                .get("token").asText();
        String stu = call(post("/api/auth/register"), null,
                "{\"fullName\":\"Sam Student\",\"email\":\"sam@mail.com\",\"password\":\"secret1\",\"role\":\"STUDENT\",\"college\":\"ABC\",\"skills\":\"Java\"}", 201)
                .get("token").asText();

        // duplicate email + admin self-registration blocked
        call(post("/api/auth/register"), null, "{\"fullName\":\"X\",\"email\":\"sam@mail.com\",\"password\":\"secret1\",\"role\":\"STUDENT\"}", 409);
        call(post("/api/auth/register"), null, "{\"fullName\":\"X\",\"email\":\"x@mail.com\",\"password\":\"secret1\",\"role\":\"ADMIN\"}", 403);

        // students cannot create jobs
        String job = "{\"title\":\"Java Developer\",\"description\":\"Build APIs\",\"location\":\"Hyderabad\",\"salaryMin\":4,\"salaryMax\":6,\"experienceLevel\":\"Fresher\",\"jobType\":\"FULL_TIME\",\"skills\":\"Java,Spring\"}";
        call(post("/api/jobs"), stu, job, 403);
        long jobId = call(post("/api/jobs"), rec, job, 201).get("id").asLong();

        // search / filter
        assertEquals(1, call(get("/api/jobs?q=java&location=hyd"), stu, null, 200).get("totalElements").asInt());
        assertEquals(0, call(get("/api/jobs?q=python"), stu, null, 200).get("totalElements").asInt());

        // apply once only
        long appId = call(post("/api/jobs/" + jobId + "/applications"), stu, "{}", 201).get("id").asLong();
        call(post("/api/jobs/" + jobId + "/applications"), stu, "{}", 409);
        assertEquals(1, call(get("/api/applications/me"), stu, null, 200).size());
        call(get("/api/jobs/" + jobId + "/applications"), stu, null, 403);
        assertEquals(1, call(get("/api/jobs/" + jobId + "/applications"), rec, null, 200).size());

        // status workflow: APPLIED -> SELECTED is illegal, APPLIED -> SHORTLISTED is fine
        call(patch("/api/applications/" + appId + "/status"), rec, "{\"status\":\"SELECTED\"}", 400);
        call(patch("/api/applications/" + appId + "/status"), rec, "{\"status\":\"SHORTLISTED\"}", 200);

        // interview scheduling
        String when = LocalDateTime.now().plusDays(2).withNano(0).toString();
        call(post("/api/applications/" + appId + "/interviews"), rec,
                "{\"scheduledAt\":\"" + when + "\",\"interviewType\":\"Technical\",\"meetingLink\":\"https://meet.example/abc\"}", 201);
        assertEquals("INTERVIEW", call(get("/api/applications/me"), stu, null, 200).get(0).get("status").asText());
        assertEquals(1, call(get("/api/interviews/me"), stu, null, 200).size());

        // notifications were created
        assertEquals(true, call(get("/api/notifications/me"), stu, null, 200).size() >= 3);

        // aptitude test: no correct answers leaked, scoring works
        long testId = call(get("/api/tests"), stu, null, 200).get(0).get("id").asLong();
        JsonNode attempt = call(post("/api/tests/" + testId + "/attempts"), stu, null, 201);
        assertEquals(false, attempt.get("questions").get(0).has("correctOption"));
        StringBuilder answers = new StringBuilder("{\"answers\":[");
        for (int i = 0; i < attempt.get("questions").size(); i++) {
            if (i > 0) answers.append(',');
            answers.append("{\"questionId\":").append(attempt.get("questions").get(i).get("id").asLong()).append(",\"selectedOption\":\"B\"}");
        }
        answers.append("]}");
        JsonNode result = call(post("/api/attempts/" + attempt.get("attemptId").asLong() + "/submit"), stu, answers.toString(), 200);
        assertEquals("SUBMITTED", result.get("status").asText());
        assertEquals(3, result.get("score").asInt()); // seeded answers: B is correct for 3 of 6 questions
        call(post("/api/attempts/" + attempt.get("attemptId").asLong() + "/submit"), stu, answers.toString(), 409);

        // dashboard + admin
        assertEquals(1, call(get("/api/dashboard/me"), stu, null, 200).get("applied").asInt());
        String admin = call(post("/api/auth/login"), null, "{\"email\":\"admin@placement.com\",\"password\":\"Admin@123\"}", 200).get("token").asText();
        call(get("/api/admin/users"), admin, null, 200);
        call(get("/api/admin/users"), stu, null, 403);
        call(post("/api/auth/login"), null, "{\"email\":\"sam@mail.com\",\"password\":\"wrong\"}", 401);
    }
}
