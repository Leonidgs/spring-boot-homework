package ru.diasoft.spring.shell;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class QuizCommandsTest {

    private static final Question Q1 = new Question("What is 2+2?", List.of("4", "3", "5"), 0);
    private static final Question Q2 = new Question("What is 3+3?", List.of("6", "5", "7"), 0);

    @BeforeAll
    static void setLocale() {
        Locale.setDefault(Locale.ENGLISH);
    }

    @MockBean
    private QuestionDao questionDao;

    @Autowired
    private QuizCommands quizCommands;

    @Autowired
    private QuizState quizState;

    @Autowired
    private MessageSource messageSource;

    @BeforeEach
    void resetState() {
        quizState.reset();
    }

    @Test
    void login_returnsWelcomeMessage() {
        String result = quizCommands.login("John", "Doe");
        assertTrue(result.contains("Welcome, John Doe"));
    }

    @Test
    void start_returnsFirstQuestion() {
        when(questionDao.findAll()).thenReturn(List.of(Q1, Q2));
        quizCommands.login("John", "Doe");
        String result = quizCommands.start();
        assertTrue(result.contains("Question 1: What is 2+2?"));
        assertTrue(result.contains("1. 4"));
    }

    @Test
    void answer_correctAnswer_movesToNextQuestion() {
        when(questionDao.findAll()).thenReturn(List.of(Q1, Q2));
        quizCommands.login("John", "Doe");
        quizCommands.start();
        String result = quizCommands.answer(1);
        assertTrue(result.contains("Question 2: What is 3+3?"));
    }

    @Test
    void answer_lastQuestionCorrect_returnsPassedResult() {
        when(questionDao.findAll()).thenReturn(List.of(Q1, Q2));
        quizCommands.login("John", "Doe");
        quizCommands.start();
        quizCommands.answer(1);
        String result = quizCommands.answer(1);
        assertTrue(result.contains("PASSED"), result);
        assertTrue(result.contains("John Doe"), result);
    }

    @Test
    void answer_lastQuestionWrong_returnsFailedResult() {
        when(questionDao.findAll()).thenReturn(List.of(Q1, Q2));
        quizCommands.login("John", "Doe");
        quizCommands.start();
        quizCommands.answer(1);
        String result = quizCommands.answer(2);
        assertTrue(result.contains("FAILED"), result);
    }

    @Test
    void answer_beforeStart_returnsNotStartedMessage() {
        String result = quizCommands.answer(1);
        assertTrue(result.contains("Quiz has not started yet"));
    }

    @Test
    void result_beforeStart_returnsNotStartedMessage() {
        String result = quizCommands.result();
        assertTrue(result.contains("Quiz has not started yet"));
    }
}
