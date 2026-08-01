package com.tabish.quiz_service.service;

import com.tabish.quiz_service.dao.QuizDao;
import com.tabish.quiz_service.feign.QuizInterface;
import com.tabish.quiz_service.model.QuestionWrapper;
import com.tabish.quiz_service.model.Quiz;
import com.tabish.quiz_service.model.Response;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;

    @Autowired
    QuizInterface quizInterface;
    public ResponseEntity<String> createQuiz(String categoryName, Integer numQuestions, String title) {
        List<Integer>questions=quizInterface.getQuestionsForQuiz(categoryName,numQuestions).getBody();
        Quiz quiz=new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizDao.save(quiz);
        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }


    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {
        try {
            Quiz quiz = quizDao.findById(id)
                    .orElseThrow(() -> new RuntimeException("Quiz not found with id " + id));

            List<Integer> questionIds = quiz.getQuestionIds();

            ResponseEntity<List<QuestionWrapper>> questions = quizInterface.getQuestionsFromId(questionIds);
            return questions;

        } catch (FeignException e) {
            // Feign specific error (400, 404, etc.)
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(List.of()); // empty list return karo
        } catch (Exception e) {
            // General error handling
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(List.of());
        }
    }


    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {
        try {
            ResponseEntity<Integer> score = quizInterface.getScore(responses);
            return score;

        } catch (FeignException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(0);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0);
        }
    }

}
