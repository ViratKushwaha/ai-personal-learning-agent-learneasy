package com.kaggle.capstone.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "topic_content")
@Data
@NoArgsConstructor
public class TopicContent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne
    @JoinColumn(name = "topic_id", nullable = false)
    private CourseTopic topic;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String contentMarkdown;

    private double qualityScore;
}
