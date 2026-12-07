package com.example.placement.service;

import com.example.placement.dto.Dtos.*;
import com.example.placement.entity.*;
import com.example.placement.exception.ApiException;
import com.example.placement.repository.*;
import com.example.placement.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final StudentProfileRepository students;
    private final RecruiterProfileRepository recruiters;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, StudentProfileRepository students, RecruiterProfileRepository recruiters,
                       PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.students = students;
        this.recruiters = recruiters;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (r.role() == Role.ADMIN) throw ApiException.forbidden("Admin accounts cannot be self-registered");
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw ApiException.conflict("Email is already registered");

        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(r.role());
        users.save(u);

        if (r.role() == Role.STUDENT) {
            StudentProfile p = new StudentProfile();
            p.setUser(u);
            p.setPhone(r.phone());
            p.setCollege(r.college());
            p.setDegree(r.degree());
            p.setGraduationYear(r.graduationYear());
            p.setSkills(r.skills());
            students.save(p);
        } else {
            RecruiterProfile p = new RecruiterProfile();
            p.setUser(u);
            p.setCompanyName(r.companyName());
            p.setContactPhone(r.phone());
            recruiters.save(p);
        }
        return new AuthResponse(jwt.generateToken(u), UserResponse.from(u));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        if (!u.isActive()) throw ApiException.forbidden("This account has been deactivated");
        return new AuthResponse(jwt.generateToken(u), UserResponse.from(u));
    }
}
