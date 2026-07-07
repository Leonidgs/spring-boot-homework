package ru.diasoft.spring.shell;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.diasoft.spring.domain.Question;

import java.util.List;

@Component
public class QuizState {

    private String firstName;
    private String lastName;
    private List<Question> questions;
    private int currentIndex;
    private int correctCount;
    private final int passingScore;

    public QuizState(@Value("${application.passing-score}") int passingScore) {
        this.passingScore = passingScore;
        reset();
    }

    public void reset() {
        this.firstName = null;
        this.lastName = null;
        this.questions = List.of();
        this.currentIndex = 0;
        this.correctCount = 0;
    }

    public void setStudentName(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
        this.currentIndex = 0;
        this.correctCount = 0;
    }

    public String getStudentFullName() {
        return firstName + " " + lastName;
    }

    public int getPassingScore() {
        return passingScore;
    }

    public boolean isStarted() {
        return questions != null && !questions.isEmpty();
    }

    public boolean isFinished() {
        return isStarted() && currentIndex >= questions.size();
    }

    public Question getCurrentQuestion() {
        return questions.get(currentIndex);
    }

    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public void moveToNext() {
        currentIndex++;
    }

    public void incrementCorrectCount() {
        correctCount++;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalQuestions() {
        return questions.size();
    }
}
