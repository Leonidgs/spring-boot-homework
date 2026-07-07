package ru.diasoft.spring.runner;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import ru.diasoft.spring.service.QuestionService;

public class QuizRunner implements ApplicationRunner {

    private final QuestionService questionService;

    public QuizRunner(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Override
    public void run(ApplicationArguments args) {
        questionService.executeTest();
    }
}
