package attendance;

import attendance.ui.*;
import attendance.util.UIUtil;

public class Main {

    public static void main(String[] args) {
        UIUtil.clearScreen();
        UIUtil.printBanner();
        UIUtil.printInfo("System initialized with sample data.");
        UIUtil.pressEnter();

        while (true) {
            UIUtil.clearScreen();
            UIUtil.printBanner();

            String[] mainMenu = {
                "Dashboard (Overview)",
                "Student Management",
                "Teacher Management",
                "Reports & Analytics"
            };
            UIUtil.printHeader("MAIN MENU");
            UIUtil.printMenu(mainMenu);
            System.out.println();

            int choice = UIUtil.promptInt("Select an option", 0, mainMenu.length);
            switch (choice) {
                case 0 -> {
                    UIUtil.printInfo("Thank you for using Attendance Monitoring System. Goodbye!");
                    System.exit(0);
                }
                case 1 -> {
                    DashboardPanel dash = new DashboardPanel();
                    dash.show();
                    UIUtil.pressEnter();
                }
                case 2 -> new StudentPanel().show();
                case 3 -> new TeacherPanel().show();
                case 4 -> new ReportsPanel().show();
            }
        }
    }
}
