package com.kaggle.capstone.repository;

import com.kaggle.capstone.model.CourseTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseTopicRepository extends JpaRepository<CourseTopic, String> {
    List<CourseTopic> findByCourseIdOrderBySequenceOrderAsc(String courseId);
}
