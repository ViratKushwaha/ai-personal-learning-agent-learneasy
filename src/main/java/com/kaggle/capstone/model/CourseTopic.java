package com.kaggle.capstone.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "course_topics")
@Data
@NoArgsConstructor
public class CourseTopic {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private String title;

    private int sequenceOrder;

    @OneToOne(mappedBy = "topic", cascade = CascadeType.ALL)
    private TopicContent content;
}
