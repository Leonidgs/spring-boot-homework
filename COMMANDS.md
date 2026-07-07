# Список команд Spring Shell

- `help` — показать список команд
- `login --first-name <ИМЯ> --last-name <ФАМИЛИЯ>` — ввести имя и фамилию
- `start` — начать опрос
- `answer --number <НОМЕР>` — ответить на текущий вопрос
- `result` — показать результат
- `exit` — выйти из шелла

---

## Сборка и тесты

```powershell
# Сборка проекта
mvn clean package -DskipTests

# Запуск юнит-тестов
mvn test

# Сборка + тесты
mvn clean verify
```

## Запуск приложения

```powershell
# Интерактивный режим (ввод команд вручную в шелл)
java -jar target\spring-boot-homework-1.0-SNAPSHOT.jar
```

## Сценарии проверки (PowerShell)

Правильные ответы (questions_ru.csv): 2, 3, 4, 2, 4

```powershell
# Сценарий 1: Успешное прохождение (все ответы верные, 5/5 — зачтено)
login --first-name Иван --last-name Иванов
start
answer --number 2
answer --number 3
answer --number 4
answer --number 2
answer --number 4
result
exit