package ru.diasoft.spring.shell;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.spring.dao.QuestionDao;
import ru.diasoft.spring.domain.Question;

import java.util.List;
import java.util.Locale;

@ShellComponent
public class QuizCommands {

    private final QuestionDao questionDao;
    private final MessageSource messageSource;
    private final QuizState quizState;
    private final Locale locale;

    public QuizCommands(QuestionDao questionDao, MessageSource messageSource, QuizState quizState,
                        @Value("${application.locale}") String locale) {
        this.questionDao = questionDao;
        this.messageSource = messageSource;
        this.quizState = quizState;
        this.locale = Locale.forLanguageTag(locale);
    }

    @ShellMethod(key = "login", value = "Log in with your first and last name")
    public String login(
            @ShellOption(value = "first-name", help = "Your first name") String firstName,
            @ShellOption(value = "last-name", help = "Your last name") String lastName) {
        quizState.setStudentName(firstName, lastName);
        return msg("prompt.welcome", firstName + " " + lastName);
    }

    @ShellMethod(key = "start", value = "Start the quiz")
    public String start() {
        quizState.setQuestions(questionDao.findAll());
        return formatCurrentQuestion();
    }

    @ShellMethod(key = "answer", value = "Answer the current question")
    public String answer(
            @ShellOption(value = "number", help = "Answer number") int number) {
        if (!quizState.isStarted()) {
            return msg("quiz.not-started");
        }
        if (quizState.isFinished()) {
            return formatResult();
        }
        Question current = quizState.getCurrentQuestion();
        if (number - 1 == current.getCorrectAnswerIndex()) {
            quizState.incrementCorrectCount();
        }
        quizState.moveToNext();
        if (quizState.isFinished()) {
            return formatResult();
        }
        return formatCurrentQuestion();
    }

    @ShellMethod(key = "result", value = "Show the current quiz result")
    public String result() {
        if (!quizState.isStarted()) {
            return msg("quiz.not-started");
        }
        return formatResult();
    }

    private String formatCurrentQuestion() {
        Question question = quizState.getCurrentQuestion();
        int number = quizState.getCurrentQuestionNumber();
        StringBuilder sb = new StringBuilder();
        sb.append(msg("question.header", number, question.getText())).append("\n");
        List<String> answers = question.getAnswers();
        for (int i = 0; i < answers.size(); i++) {
            sb.append("  ").append(i + 1).append(". ").append(answers.get(i)).append("\n");
        }
        sb.append(msg("prompt.your-answer"));
        return sb.toString();
    }

    private String formatResult() {
        int total = quizState.getTotalQuestions();
        int correct = quizState.getCorrectCount();
        String fullName = quizState.getStudentFullName();
        StringBuilder sb = new StringBuilder();
        sb.append(msg("result.completed")).append("\n");
        sb.append(msg("result.score", fullName, correct, total)).append("\n");
        if (correct >= quizState.getPassingScore()) {
            sb.append(msg("result.passed"));
        } else {
            sb.append(msg("result.failed", quizState.getPassingScore()));
        }
        return sb.toString();
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, key, locale);
    }
}
