package ru.diasoft.spring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionDao dao;
    private final IOService ioService;
    private final MessageSource messageSource;
    private final int passingScore;
    private final Locale locale;

    public QuestionServiceImpl(QuestionDao dao,
                               IOService ioService,
                               MessageSource messageSource,
                               @Value("${application.passing-score}") int passingScore,
                               @Value("${application.locale}") String locale) {
        this.dao = dao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.passingScore = passingScore;
        this.locale = Locale.forLanguageTag(locale);
    }

    @Override
    public void executeTest() {
        String firstName = askName("prompt.first-name");
        String lastName = askName("prompt.last-name");

        ioService.println("");
        ioService.println(msg("prompt.welcome", firstName + " " + lastName));
        ioService.println(msg("prompt.instructions"));
        ioService.println("");

        List<Question> questions = dao.findAll();
        int correctCount = 0;

        for (int i = 0; i < questions.size(); i++) {
            if (askQuestion(i + 1, questions.get(i))) {
                correctCount++;
            }
        }

        printResult(firstName, lastName, questions.size(), correctCount);
    }

    private String askName(String messageKey) {
        ioService.println(msg(messageKey));
        return ioService.readLine().trim();
    }

    private void printQuestion(int number, Question question) {
        ioService.println(msg("question.header", number, question.getText()));
        List<String> answers = question.getAnswers();
        for (int j = 0; j < answers.size(); j++) {
            ioService.println("  " + (j + 1) + ". " + answers.get(j));
        }
    }

    private boolean askQuestion(int number, Question question) {
        printQuestion(number, question);
        ioService.print(msg("prompt.your-answer"));

        int userAnswer;
        try {
            userAnswer = Integer.parseInt(ioService.readLine().trim()) - 1;
        } catch (NumberFormatException e) {
            userAnswer = -1;
        }

        if (userAnswer == question.getCorrectAnswerIndex()) {
            ioService.println(msg("answer.correct"));
            ioService.println("");
            return true;
        } else {
            String correctAnswerText = question.getAnswers().get(question.getCorrectAnswerIndex());
            ioService.println(msg("answer.incorrect",
                    question.getCorrectAnswerIndex() + 1,
                    correctAnswerText));
            ioService.println("");
            return false;
        }
    }

    private void printResult(String firstName, String lastName, int total, int correct) {
        ioService.println(msg("result.completed"));
        ioService.println(msg("result.score", firstName + " " + lastName, correct, total));

        if (correct >= passingScore) {
            ioService.println(msg("result.passed"));
        } else {
            ioService.println(msg("result.failed", passingScore));
        }
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, key, locale);
    }
}
