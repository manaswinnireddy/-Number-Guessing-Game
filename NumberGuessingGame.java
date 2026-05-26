import java.util.Random;
import java.util.Scanner;
import java.io.*;
import javax.sound.sampled.*;
import java.util.ArrayList;

public class NumberGuessingGame {

    static Scanner sc = new Scanner(System.in);
    static Random rand = new Random();

    static int totalScore = 0;
    static String username;

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("      NUMBER GUESSING GAME");
        System.out.println("====================================");
        playSound("start.wav");
        boolean loggedIn = false;

        while (!loggedIn) {

            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    registerUser();
                    break;

                case 2:
                    loggedIn = loginUser();
                    break;

                case 3:
                    System.out.println("Exiting Game...");
                    return;

                default:
                    System.out.println("Invalid Choice!");
            }
        }

        char playAgain = 'Y';

        do {

            int maxRange = chooseRange();
            int attempts = chooseDifficulty();

            int randomNumber = rand.nextInt(maxRange) + 1;

            boolean guessedCorrectly = false;

            long startTime = System.currentTimeMillis();

            System.out.println("\nWelcome " + username + "!");
            System.out.println("I have generated a number between 1 and " + maxRange);
            System.out.println("Try to guess it!");

            while (attempts > 0) {

                System.out.print("\nEnter your guess: ");
                int guess = sc.nextInt();

                if (guess == randomNumber) {

                    long endTime = System.currentTimeMillis();

                    int timeTaken = (int)((endTime - startTime) / 1000);

                    System.out.println("\nCongratulations " + username + "!");
                    System.out.println("You guessed the correct number.");

                    guessedCorrectly = true;

                    int score = attempts * 10;

                    if (timeTaken <= 30) {

                        score += 20;
                        System.out.println("Quick Bonus: +20 points");
                    }

                    totalScore += score;

                    System.out.println("Time Taken: " + timeTaken + " seconds");
                    System.out.println("You earned " + score + " points.");

                    saveScore(username, totalScore);

                    playSound("win.wav");

                    break;
                }

                else if (guess > randomNumber) {

                    System.out.println("Too High!");
                    playSound("alert.wav");
                }

                else {

                    System.out.println("Too Low!");
                    playSound("alert.wav");
                }

                attempts--;

                if (attempts > 0) {

                    System.out.println("Remaining Attempts: " + attempts);
                }
            }

            if (!guessedCorrectly) {

                System.out.println("\nGame Over!");
                System.out.println("The correct number was: " + randomNumber);

                playSound("Game over.wav");
                playSound("lose.wav");
            }

            System.out.println("\nTotal Score: " + totalScore);

            showLeaderboard();

            System.out.print("\nDo you want to play again? (Y/N): ");
            playAgain = sc.next().charAt(0);

        } while (playAgain == 'Y' || playAgain == 'y');
        playSound("exit.wav");

        try {

            Thread.sleep(1000);

        } catch (Exception e) {

        }

        System.out.println("\n====================================");
        System.out.println("Thank you for playing, " + username + "!");
        System.out.println("Final Score: " + totalScore);
        System.out.println("====================================");

        sc.close();
        }

    // REGISTER USER
    public static void registerUser() {

        try {

            FileWriter fw = new FileWriter("users.txt", true);

            System.out.print("Create Username: ");
            String newUsername = sc.nextLine();

            System.out.print("Create Password: ");
            String newPassword = sc.nextLine();

            fw.write(newUsername + "," + newPassword + "\n");

            fw.close();

            System.out.println("Registration Successful!");

        } catch (IOException e) {

            System.out.println("Error registering user.");
        }
    }

    // LOGIN USER
    public static boolean loginUser() {

        System.out.print("Enter Username: ");
        String enteredUsername = sc.nextLine();

        System.out.print("Enter Password: ");
        String enteredPassword = sc.nextLine();

        try {

            File file = new File("users.txt");

            if (!file.exists()) {

                System.out.println("No registered users found.");
                return false;
            }

            Scanner fileReader = new Scanner(file);

            while (fileReader.hasNextLine()) {

                String data = fileReader.nextLine();

                String[] parts = data.split(",");

                if (parts[0].equals(enteredUsername)
                        && parts[1].equals(enteredPassword)) {

                    username = enteredUsername;

                    System.out.println("Login Successful!");

                    fileReader.close();

                    return true;
                }
            }

            fileReader.close();

        } catch (Exception e) {

            System.out.println("Login Error.");
        }

        System.out.println("Invalid Username or Password!");

        return false;
    }

    // CHOOSE RANGE
    public static int chooseRange() {

        System.out.println("\nChoose Number Range:");
        System.out.println("1. 1 - 50");
        System.out.println("2. 1 - 100");
        System.out.println("3. 1 - 500");

        System.out.print("Enter your choice: ");

        int rangeChoice = sc.nextInt();

        switch (rangeChoice) {

            case 1:
                return 50;

            case 2:
                return 100;

            case 3:
                return 500;

            default:
                return 100;
        }
    }

    // CHOOSE DIFFICULTY
    public static int chooseDifficulty() {

        System.out.println("\nChoose Difficulty Level:");
        System.out.println("1. Easy (10 Attempts)");
        System.out.println("2. Moderate (7 Attempts)");
        System.out.println("3. Hard (5 Attempts)");

        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();

        switch (choice) {

            case 1:
                return 10;

            case 2:
                return 7;

            case 3:
                return 5;

            default:
                return 10;
        }
    }

    // SAVE SCORE
    public static void saveScore(String name, int score) {

        try {

            File file = new File("leaderboard.txt");

            ArrayList<String> names = new ArrayList<>();
            ArrayList<Integer> scores = new ArrayList<>();

            if (file.exists()) {

                Scanner fileReader = new Scanner(file);

                while (fileReader.hasNextLine()) {

                    String data = fileReader.nextLine();

                    String[] parts = data.split(" : ");

                    names.add(parts[0]);

                    scores.add(Integer.parseInt(parts[1]));
                }

                fileReader.close();
            }

            boolean userExists = false;

            for (int i = 0; i < names.size(); i++) {

                if (names.get(i).equalsIgnoreCase(name)) {

                    userExists = true;

                    if (score > scores.get(i)) {

                        scores.set(i, score);
                    }

                    break;
                }
            }

            if (!userExists) {

                names.add(name);
                scores.add(score);
            }

            // SORT SCORES
            for (int i = 0; i < scores.size(); i++) {

                for (int j = i + 1; j < scores.size(); j++) {

                    if (scores.get(j) > scores.get(i)) {

                        int tempScore = scores.get(i);
                        scores.set(i, scores.get(j));
                        scores.set(j, tempScore);

                        String tempName = names.get(i);
                        names.set(i, names.get(j));
                        names.set(j, tempName);
                    }
                }
            }

            FileWriter fw = new FileWriter(file);

            for (int i = 0; i < names.size(); i++) {

                fw.write(names.get(i) + " : " + scores.get(i) + "\n");
            }

            fw.close();

        } catch (Exception e) {

            System.out.println("Error saving leaderboard.");
        }
    }

    // SHOW LEADERBOARD
    public static void showLeaderboard() {

        System.out.println("\n========== LEADERBOARD ==========");

        try {

            File file = new File("leaderboard.txt");

            if (!file.exists()) {

                System.out.println("No leaderboard data.");
                return;
            }

            Scanner fileReader = new Scanner(file);

            int rank = 1;

            while (fileReader.hasNextLine()) {

                System.out.println(rank + ". " + fileReader.nextLine());

                rank++;
            }

            fileReader.close();

        } catch (Exception e) {

            System.out.println("Error displaying leaderboard.");
        }
    }

    // SOUND EFFECTS
    public static void playSound(String soundFile) {

        try {

            File file = new File(soundFile);

            if (!file.exists()) {
                return;
            }

            AudioInputStream audioStream =
                    AudioSystem.getAudioInputStream(file);

            Clip clip = AudioSystem.getClip();

            clip.open(audioStream);

            clip.start();

        } catch (Exception e) {

            System.out.println("Sound Error.");
        }
    }
}