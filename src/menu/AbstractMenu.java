package menu;

import java.util.Scanner;

public abstract class AbstractMenu {
    protected Scanner scanner;
    protected String title;
    protected String[] options;

    public AbstractMenu(Scanner scanner, String title, String[] options) {
        this.scanner = scanner;
        this.title = title;
        this.options = options;
    }

    protected abstract boolean handleChoice(int choice);

    public void run() {
        while (true) {
            display();
            int choice = readIntPrompt("Enter your choice: ");

            if (choice > 0 && !handleChoice(choice)) {
                break;
            }
        }
    }

    protected void display() {
        System.out.println("\n==================================================");
        System.out.println("  " + title);
        System.out.println("==================================================");

        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
    }

    protected String readPrompt(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    protected int readIntPrompt(String prompt) {
        try {
            int value = Integer.parseInt(readPrompt(prompt));
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException e) {
            // Show the input error below
        }

        System.out.println("  [!] Enter a valid whole number greater than zero.");
        return -1;
    }

    protected double readDoublePrompt(String prompt) {
        try {
            double value = Double.parseDouble(readPrompt(prompt));
            if (Double.isFinite(value) && value > 0) {
                return value;
            }
        } catch (NumberFormatException e) {
            // Show the input error below
        }

        System.out.println("  [!] Enter a valid decimal number greater than zero.");
        return -1.0;
    }
}
