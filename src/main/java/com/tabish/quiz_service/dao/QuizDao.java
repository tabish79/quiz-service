package com.tabish.quiz_service.dao;

import com.tabish.quiz_service.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Controller
@Repository
public interface QuizDao extends JpaRepository<Quiz,Integer> {
    Optional<Quiz> findById(Integer id);
}
