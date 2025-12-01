package com.kaggle.capstone.repository;

import com.kaggle.capstone.model.TopicContent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicContentRepository extends JpaRepository<TopicContent, String> {
}
