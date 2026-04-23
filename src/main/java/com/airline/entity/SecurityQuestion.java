package com.airline.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "security_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecurityQuestion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long questionId;

    @Column(nullable = false, unique = true, length = 300)
    private String questionText;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
