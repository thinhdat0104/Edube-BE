package com.edube.backend.model;

import com.edube.backend.enums.AvailableStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "mentor")
public class Mentor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mentor_id", nullable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Lob
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Lob
    @Column(name = "expertise_areas", columnDefinition = "LONGTEXT")
    private String expertiseAreas;

    @Lob
    @Column(name = "qualification", columnDefinition = "TEXT")
    private String qualification;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "total_students")
    private Integer totalStudents = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AvailableStatus status = AvailableStatus.inactive;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    // Relationships
    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Course> courses;

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Quiz> quizzes;

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ChatConversation> chatConversations;

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LearningPath> learningPaths;

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MentorAnalytic> analytics;

}