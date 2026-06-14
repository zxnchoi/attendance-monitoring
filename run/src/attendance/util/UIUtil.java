package attendance.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class UIUtil {
    public static final String RESET  = "\u001B[0m";
    public static final String BOLD   = "\u001B[1m";
    public static final String RED    = "\u001B[31m";
    public static final String GREEN  = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE   = "\u001B[34m";
    public static final String CYAN   = "\u001B[36m";
    public static final String WHITE  = "\u001B[37m";
    public static final String BG_BLUE   = "\u001B[44m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_RED    = "\u001B[41m";
    public static final String MAGENTA   = "\u001B[35m";

    private static final Scanner sc = new Scanner(System.in);

    public static void printHeader(String title) {
        int width = 60;
        String line = "═".repeat(width);
        System.out.println(CYAN + BOLD);
        System.out.println("╔" + line + "╗");
        int pad = (width - title.length()) / 2;
        String padded = " ".repeat(Math.max(0, pad)) + title;
        padded = padded + " ".repeat(Math.max(0, width - padded.length()));
        System.out.println("║" + padded + "║");
        System.out.println("╚" + line + "╝" + RESET);
    }

    public static void printSectionTitle(String title) {
        System.out.println(BLUE + BOLD + "\n━━━ " + title + " ━━━" + RESET);
    }

    public static void printSuccess(String msg) {
        System.out.println(GREEN + BOLD + "  ✔  " + msg + RESET);
    }

    public static void printError(String msg) {
        System.out.println(RED + BOLD + "  ✘  ERROR: " + msg + RESET);
    }

    public static void printWarning(String msg) {
        System.out.println(YELLOW + BOLD + "  ⚠  " + msg + RESET);
    }

    public static void printInfo(String msg) {
        System.out.println(CYAN + "  ℹ  " + msg + RESET);
    }

    public static void printTableRow(String... cols) {
        StringBuilder sb = new StringBuilder("  ");
        for (String col : cols) {
            sb.append(String.format("%-22s", col));
        }
        System.out.println(sb);
    }

    public static void printDivider() {
        System.out.println(CYAN + "  " + "─".repeat(56) + RESET);
    }

    public static void printMenu(String[] options) {
        for (int i = 0; i < options.length; i++) {
            System.out.printf(CYAN + "  [%d] " + RESET + "%s%n", i + 1, options[i]);
        }
        System.out.printf(CYAN + "  [0] " + RESET + "Back / Exit%n");
    }

    public static String prompt(String label) {
        System.out.print(YELLOW + "  → " + label + ": " + RESET);
        return sc.nextLine().trim();
    }

    public static int promptInt(String label, int min, int max) {
        while (true) {
            System.out.print(YELLOW + "  → " + label + " (" + min + "-" + max + "): " + RESET);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                printError("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                printError("Invalid input. Please enter a number.");
            }
        }
    }

    public static LocalDate promptDate(String label) {
        while (true) {
            String input = prompt(label + " (YYYY-MM-DD, or press ENTER for today)");
            if (input.isEmpty()) return LocalDate.now();
            try {
                return LocalDate.parse(input, DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (DateTimeParseException e) {
                printError("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    public static void pressEnter() {
        System.out.print(CYAN + "\n  Press ENTER to continue..." + RESET);
        sc.nextLine();
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║     📋  ATTENDANCE MONITORING SYSTEM  📋                ║");
        System.out.println("  ║          Students & Teachers Management                  ║");
        System.out.println("  ║                  Version 1.0                             ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    public static String colorStatus(String status) {
        if (status.contains("Present")) return GREEN + status + RESET;
        if (status.contains("Absent"))  return RED + status + RESET;
        if (status.contains("Late"))    return YELLOW + status + RESET;
        if (status.contains("Excused")) return MAGENTA + status + RESET;
        return status;
    }
}
