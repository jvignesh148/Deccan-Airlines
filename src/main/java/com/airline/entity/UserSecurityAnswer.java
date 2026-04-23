package com.airline.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_security_answers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"userId", "questionId"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSecurityAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long answerId;

    @Column(nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "questionId", nullable = false)
    private SecurityQuestion question;

    @Column(nullable = false)
    private String answerHash;
}
