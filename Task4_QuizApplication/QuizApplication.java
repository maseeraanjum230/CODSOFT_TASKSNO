
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class QuizApplication {

    static final String[] questions = {
        "Which keyword is used to declare a class in Java?",
        "Which method is the starting point of a Java program?",
        "Which data type stores whole numbers?",
        "Which loop executes at least once?",
        "Which operator is used to compare equality?"
    };

    static final String[][] options = {
        {"public", "class", "static", "void"},
        {"main", "start", "run", "execute"},
        {"double", "String", "int", "boolean"},
        {"for", "while", "enhanced for", "do-while"},
        {"==", "=", "!=", "&&"}
    };

    static final int[] correctAnswers = {2, 1, 3, 4, 1};

    static int[] userAnswers = new int[questions.length];

    static final int TIME_LIMIT = 15;

    // Queue to store user input
    static BlockingQueue<String> inputQueue =
            new LinkedBlockingQueue<>();

    // Background thread to read keyboard input
    public static void startInputListener() {

        Thread inputThread = new Thread(() -> {

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(System.in));

            try {
                String input;

                while ((input = reader.readLine()) != null) {
                    inputQueue.offer(input);
                }

            } catch (IOException e) {
                System.out.println("Input error!");
            }

        });

        inputThread.setDaemon(true);
        inputThread.start();
    }

    // Main method
    public static void main(String[] args)
            throws InterruptedException {

        int score = 0;

        startInputListener();

        System.out.println("===== JAVA QUIZ APPLICATION =====");
        System.out.println("You have 15 seconds for each question.");
        System.out.println("Enter your choice (1-4) and press Enter.");

        for (int i = 0; i < questions.length; i++) {

            // Clear previous input
            inputQueue.clear();

            System.out.println("\nQuestion " + (i + 1));
            System.out.println(questions[i]);

            for (int j = 0; j < options[i].length; j++) {
                System.out.println((j + 1) + ". " + options[i][j]);
            }

            System.out.print("Enter your answer (1-4): ");

            String answer = getTimedAnswer(TIME_LIMIT);

            if (answer == null) {

                System.out.println("\nTime's up!");
                userAnswers[i] = 0;

            } else {

                try {
                    int choice = Integer.parseInt(answer.trim());

                    if (choice >= 1 && choice <= 4) {

                        userAnswers[i] = choice;

                        if (choice == correctAnswers[i]) {
                            System.out.println("Correct answer!");
                            score++;
                        } else {
                            System.out.println("Incorrect answer!");
                        }

                    } else {

                        System.out.println("Invalid option!");
                        userAnswers[i] = 0;
                    }

                } catch (NumberFormatException e) {

                    System.out.println("Please enter a valid number!");
                    userAnswers[i] = 0;
                }
            }
        }

        displayResults(score);
    }

    // Method to get an answer within the time limit
    public static String getTimedAnswer(int timeLimit)
            throws InterruptedException {

        long endTime = System.nanoTime()
                + timeLimit * 1_000_000_000L;

        int lastDisplayed = timeLimit;

        while (true) {

            long remainingNanos = endTime - System.nanoTime();

            if (remainingNanos <= 0) {
                return null;
            }

            int remaining = (int) Math.ceil(
                    remainingNanos / 1_000_000_000.0);

            if (remaining < lastDisplayed) {
                System.out.println(
                        "Time remaining: " + remaining + " seconds");

                lastDisplayed = remaining;
            }

            String answer = inputQueue.poll(
                    Math.min(remainingNanos, 1_000_000_000L),
                    TimeUnit.NANOSECONDS);

            if (answer != null) {
                return answer;
            }
        }
    }

    // Method to display final results
    public static void displayResults(int score) {

        System.out.println("\n===== QUIZ RESULTS =====");

        System.out.println("Total Questions: " + questions.length);

        System.out.println("Correct Answers: " + score);

        System.out.println("Incorrect Answers: "
                + (questions.length - score));

        System.out.println("Final Score: "
                + score + "/" + questions.length);

        System.out.println("\n===== ANSWER SUMMARY =====");

        for (int i = 0; i < questions.length; i++) {

            System.out.println("\nQuestion " + (i + 1)
                    + ": " + questions[i]);

            if (userAnswers[i] == 0) {

                System.out.println("Your answer: Not answered");

            } else {

                System.out.println("Your answer: "
                        + options[i][userAnswers[i] - 1]);
            }

            System.out.println("Correct answer: "
                    + options[i][correctAnswers[i] - 1]);
        }
    }
}
