package ru.diasoft.spring.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class QuestionServiceImplTest {

    private static final Question Q1 = new Question("What is 2+2?", List.of("4", "3", "5"), 0);
    private static final Question Q2 = new Question("What is 3+3?", List.of("6", "5", "7"), 0);

    @org.junit.jupiter.api.BeforeAll
    static void setLocale() {
        Locale.setDefault(Locale.ENGLISH);
    }

    @MockBean
    private QuestionDao mockDao;

    @MockBean
    private IOService mockIO;

    @MockBean
    private ru.diasoft.spring.runner.QuizRunner quizRunner;

    @Autowired
    private QuestionServiceImpl questionService;

    private String runAndCaptureOutput() {
        questionService.executeTest();
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockIO, atLeastOnce()).println(captor.capture());
        return captor.getAllValues().stream().collect(Collectors.joining("\n"));
    }

    @Test
    void executeTest_studentPassesWhenScoreReachesPassingScore() {
        when(mockDao.findAll()).thenReturn(List.of(Q1, Q2));
        when(mockIO.readLine()).thenReturn("John", "Doe", "1", "1");

        String output = runAndCaptureOutput();

        assertTrue(output.contains("PASSED"), "Expected PASSED when all answers are correct");
    }

    @Test
    void executeTest_studentFailsWhenScoreBelowPassingScore() {
        when(mockDao.findAll()).thenReturn(List.of(Q1, Q2));
        when(mockIO.readLine()).thenReturn("Jane", "Doe", "2", "2");

        String output = runAndCaptureOutput();

        assertTrue(output.contains("FAILED"), "Expected FAILED when all answers are wrong");
    }

    @Test
    void executeTest_outputContainsStudentFullName() {
        when(mockDao.findAll()).thenReturn(List.of(Q1));
        when(mockIO.readLine()).thenReturn("Alice", "Smith", "1");

        String output = runAndCaptureOutput();

        assertTrue(output.contains("Alice Smith"), "Output should contain student's full name");
    }

    @Test
    void executeTest_nonNumericInputCountsAsWrongAnswer() {
        when(mockDao.findAll()).thenReturn(List.of(Q1));
        when(mockIO.readLine()).thenReturn("Bob", "Jones", "abc");

        String output = runAndCaptureOutput();

        assertTrue(output.contains("Incorrect"), "Non-numeric input should be treated as wrong answer");
        assertTrue(output.contains("FAILED"), "Student should fail with a non-numeric answer");
    }

    @Test
    void executeTest_wrongAnswerFeedbackShowsCorrectAnswerText() {
        when(mockDao.findAll()).thenReturn(List.of(Q1));
        when(mockIO.readLine()).thenReturn("Tom", "Brown", "2");

        String output = runAndCaptureOutput();

        assertTrue(output.contains("The correct answer was: 1. 4"), "Feedback should show the correct answer number and text");
    }
}
