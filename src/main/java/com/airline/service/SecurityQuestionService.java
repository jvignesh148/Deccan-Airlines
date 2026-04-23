package com.airline.service;

import com.airline.dto.request.*;
import com.airline.dto.response.SecurityQuestionResponse;
import com.airline.entity.*;
import com.airline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class SecurityQuestionService {
    private final SecurityQuestionRepository questionRepo;
    private final UserSecurityAnswerRepository answerRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final ConcurrentHashMap<String, Integer> failedAttempts = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public List<SecurityQuestionResponse> getAllQuestions() {
        return questionRepo.findByIsActiveTrue().stream()
                .map(q -> SecurityQuestionResponse.builder().questionId(q.getQuestionId()).questionText(q.getQuestionText()).build())
                .collect(Collectors.toList());
    }

    public void setSecurityAnswer(Long userId, SetSecurityQuestionRequest req) {
        userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        SecurityQuestion q = questionRepo.findById(req.getQuestionId()).orElseThrow(() -> new RuntimeException("Question not found"));
        if (answerRepo.existsByUserId(userId)) answerRepo.deleteByUserId(userId);
        answerRepo.save(UserSecurityAnswer.builder().userId(userId).question(q)
                .answerHash(encoder.encode(req.getAnswer().trim().toLowerCase())).build());
    }

    @Transactional(readOnly = true)
    public SecurityQuestionResponse getUserQuestion(String email) {
        User user = userRepo.findByEmail(email.toLowerCase().trim()).orElseThrow(() -> new RuntimeException("No account found"));
        UserSecurityAnswer a = answerRepo.findByUserId(user.getUserId()).orElseThrow(() -> new RuntimeException("No security question set"));
        return SecurityQuestionResponse.builder().questionId(a.getQuestion().getQuestionId()).questionText(a.getQuestion().getQuestionText()).build();
    }

    public boolean verifyAnswer(VerifySecurityAnswerRequest req) {
        String email = req.getEmail().toLowerCase().trim();
        int attempts = failedAttempts.getOrDefault(email, 0);
        if (attempts >= 5) throw new RuntimeException("Too many failed attempts. Try again later.");
        User user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("No account found"));
        UserSecurityAnswer stored = answerRepo.findByUserIdAndQuestionQuestionId(user.getUserId(), req.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Invalid security question"));
        if (!encoder.matches(req.getAnswer().trim().toLowerCase(), stored.getAnswerHash())) {
            failedAttempts.merge(email, 1, Integer::sum);
            throw new RuntimeException("Incorrect answer. " + (5 - failedAttempts.get(email)) + " attempts remaining.");
        }
        failedAttempts.remove(email);
        return true;
    }

    public void resetPassword(ResetPasswordWithAnswerRequest req) {
        VerifySecurityAnswerRequest v = new VerifySecurityAnswerRequest();
        v.setEmail(req.getEmail()); v.setQuestionId(req.getQuestionId()); v.setAnswer(req.getAnswer());
        verifyAnswer(v);
        User user = userRepo.findByEmail(req.getEmail().toLowerCase().trim()).orElseThrow(() -> new RuntimeException("User not found"));
        user.setPasswordHash(encoder.encode(req.getNewPassword())); userRepo.save(user);
    }
}
