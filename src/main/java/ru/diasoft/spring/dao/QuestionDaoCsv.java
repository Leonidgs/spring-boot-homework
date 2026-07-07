package ru.diasoft.spring.dao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import ru.diasoft.spring.domain.Question;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Repository
public class QuestionDaoCsv implements QuestionDao {

    private final String csvResourceName;

    public QuestionDaoCsv(@Value("${application.questions-file}") String csvResourceName,
                          @Value("${application.locale}") String locale) {
        String localizedName = csvResourceName.replaceFirst("(\\.[^.]+)$", "_" + locale + "$1");
        boolean localized = getClass().getClassLoader().getResource(localizedName) != null;
        this.csvResourceName = localized ? localizedName : csvResourceName;
    }

    @Override
    public List<Question> findAll() {
        List<Question> questions = new ArrayList<>();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(csvResourceName);
        if (inputStream == null) {
            throw new RuntimeException("CSV resource not found: " + csvResourceName);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                String text = parts[0].trim();
                int correctAnswerIndex = Integer.parseInt(parts[parts.length - 1].trim());
                List<String> answers = new ArrayList<>();
                for (int i = 1; i < parts.length - 1; i++) {
                    answers.add(parts[i].trim());
                }
                questions.add(new Question(text, answers, correctAnswerIndex));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read CSV resource: " + csvResourceName, e);
        }
        return questions;
    }
}
