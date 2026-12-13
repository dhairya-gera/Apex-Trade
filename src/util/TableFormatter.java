package util;

import java.util.ArrayList;
import model.Displayable;

public class TableFormatter {

    private static String generateLine(int length) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < length; i++) {
            line.append('-');
        }
        return line.toString();
    }

    public static void printTable(ArrayList<Displayable> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("  (No records found)");
            return;
        }

        String header = items.get(0).getDisplayHeader();
        String line = generateLine(header.length());

        System.out.println(line);
        System.out.println(header);
        System.out.println(line);

        for (Displayable item : items) {
            System.out.println(item.getDisplayRow());
        }

        System.out.println(line);
    }

    public static void printGrid(String[] headers, String[][] rows) {
        String line = generateLine(headers.length * 19);

        System.out.println(line);
        for (String header : headers) {
            System.out.printf(" %-16s |", header);
        }
        System.out.println();
        System.out.println(line);

        for (String[] row : rows) {
            for (String value : row) {
                System.out.printf(" %-16s |", value);
            }
            System.out.println();
        }

        System.out.println(line);
    }

    public static void printDetails(String sectionTitle, String[] labels, String[] values) {
        System.out.println("\n=== " + sectionTitle + " ===");

        for (int i = 0; i < labels.length; i++) {
            System.out.printf("  %-22s : %s%n", labels[i], values[i]);
        }

        System.out.println();
    }
}