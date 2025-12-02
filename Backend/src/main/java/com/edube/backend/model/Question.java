package com.edube.backend.model;

import com.edube.backend.enums.QuestionTypes;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "question")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Lob
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionTypes questionType;

    @Lob
    @Column(name = "options", columnDefinition = "LONGTEXT")
    private String options;

    @Lob
    @Column(name = "correct_answers", columnDefinition = "LONGTEXT")
    private String correctAnswers;

    @Lob
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "points")
    private Integer points = 1;

    @Column(name = "is_ai_generated")
    private Boolean isAiGenerated = false;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

}