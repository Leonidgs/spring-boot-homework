package ru.diasoft.spring.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import ru.diasoft.spring.domain.Question;
import ru.diasoft.spring.runner.QuizRunner;
import ru.diasoft.spring.service.IOService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class QuestionDaoCsvTest {

    @Autowired
    private QuestionDao questionDao;

    @MockBean
    private IOService ioService;

    @MockBean
    private QuizRunner quizRunner;

    @Test
    void findAll_returnsCorrectNumberOfQuestions() {
        List<Question> questions = questionDao.findAll();
        assertEquals(5, questions.size());
    }

    @Test
    void findAll_firstQuestion_hasCorrectText() {
        Question first = questionDao.findAll().get(0);
        assertEquals("What is the capital of France?", first.getText());
    }

    @Test
    void findAll_firstQuestion_hasCorrectAnswers() {
        Question first = questionDao.findAll().get(0);
        List<String> answers = first.getAnswers();
        assertEquals(4, answers.size());
        assertEquals("Paris", answers.get(0));
        assertEquals("London", answers.get(1));
        assertEquals("Berlin", answers.get(2));
        assertEquals("Madrid", answers.get(3));
    }

    @Test
    void findAll_allQuestionsHaveCorrectAnswerIndexZero() {
        questionDao.findAll().forEach(q -> assertEquals(0, q.getCorrectAnswerIndex()));
    }

    @Test
    void findAll_skipsEmptyLines() {
        QuestionDaoCsv dao = new QuestionDaoCsv("questions-edge.csv", "en");
        List<Question> questions = dao.findAll();
        assertEquals(2, questions.size());
        assertEquals("Question A?", questions.get(0).getText());
        assertEquals("Answer A1", questions.get(0).getAnswers().get(0));
        assertEquals("Question B?", questions.get(1).getText());
        assertEquals("Answer B1", questions.get(1).getAnswers().get(0));
    }

    @Test
    void findAll_throwsRuntimeException_whenFileNotFound() {
        QuestionDaoCsv dao = new QuestionDaoCsv("nonexistent.csv", "en");
        assertThrows(RuntimeException.class, dao::findAll);
    }
}
