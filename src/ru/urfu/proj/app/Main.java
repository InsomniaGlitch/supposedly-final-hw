package ru.urfu.proj.app;

import ru.urfu.proj.exception.InvalidCorrelationDataException;
import ru.urfu.proj.exception.InvalidReportNameException;
import ru.urfu.proj.model.CorrelationReport;
import ru.urfu.proj.model.CorrelationReportHistory;
import ru.urfu.proj.service.CorrelationAnalysis;
import ru.urfu.proj.service.CustomPrint;
import ru.urfu.proj.service.PearsonAnalysis;
import ru.urfu.proj.service.SpearmanAnalysis;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        CorrelationReportHistory history = new CorrelationReportHistory();
        System.setOut(new CustomPrint(System.out));

        while (true) {
            System.out.println("1. Calculate Pearson correlation\n2. Calculate Spearman correlation"
                    + "\n3. Compare reports\n4. App info\n5. Devinfo\n0. Exit");
            String choice = readLine();
            if (choice == null) {
                return;
            }
            choice = choice.trim();
            if (isExit(choice)) {
                return;
            }
            switch (choice) {
                case "1":
                    calculate(false, history);
                    break;
                case "2":
                    calculate(true, history);
                    break;
                case "3":
                    compareReports(history);
                    break;
                case "4":
                    System.out.println("\nCalculates Pearson and Spearman correlation coefficients.\n");
                    break;
                case "5":
                    System.out.println("\nRasputin M.A., nothing else you need to know.\n");
                    break;
                default:
                    System.out.println("\nWhatever you've just typed in, don't type it in again, I beg of you.\n");
            }
        }
    }

    private static void calculate(boolean useSpearman, CorrelationReportHistory history) {
        double[] x = readData("X", -1);
        if (x == null) {
            return;
        }
        double[] y = readData("Y", x.length);
        if (y == null) {
            return;
        }
        String reportName;
        try {
            reportName = readReportName(history);
        } catch (InvalidReportNameException e) {
            System.out.println("Report name error: " + e.getMessage());
            return;
        }
        if (reportName == null) {
            return;
        }

        CorrelationReport report;
        try {
            report = calculateReport(useSpearman, x, y, reportName);
        } catch (InvalidCorrelationDataException e) {
            System.out.println("Correlation data error: " + e.getMessage());
            return;
        }
        try {
            history.add(report);
        } catch (IOException e) {
            System.out.println("Could not save report history: " + e.getMessage());
            return;
        }
        System.out.println(report.summary());
        System.out.println("Report saved as: " + report.name());
    }

    private static CorrelationReport calculateReport(
            boolean useSpearman, double[] x, double[] y, String reportName)
            throws InvalidCorrelationDataException {
        try {
            CorrelationAnalysis analysis = useSpearman
                    ? new SpearmanAnalysis("Spearman", x, y, true)
                    : new PearsonAnalysis("Pearson", x, y, true);
            return analysis.evaluate(reportName);
        } catch (IllegalArgumentException e) {
            throw new InvalidCorrelationDataException(
                    "The correlation could not be calculated: " + e.getMessage(), e);
        }
    }

    private static String readReportName(CorrelationReportHistory history) {
        while (true) {
            System.out.println("Name this report; you can always use exit to take a step back.");
            String name = readLine();
            if (name == null) {
                return null;
            }
            name = name.trim();
            if (isExit(name)) {
                return null;
            }
            if (name.isEmpty()) {
                System.out.println("Report name must not be blank.");
            } else if (history.contains(name)) {
                throw new InvalidReportNameException(
                        "The name '" + name + "' is already used by another report.");
            } else {
                return name;
            }
        }
    }

    private static void compareReports(CorrelationReportHistory history) {
        if (history.isEmpty()) {
            System.out.println("There are no reports to compare yet.");
            return;
        }
        System.out.println("Available reports: " + history.reportNames());
        CorrelationReport first = readExistingReport("First", history);
        if (first == null) {
            return;
        }
        CorrelationReport second = readExistingReport("Second", history);
        if (second == null) {
            return;
        }
        System.out.println(first.summary());
        System.out.println(second.summary());
        int comparison = first.compareTo(second);
        if (comparison == 0) {
            System.out.println("The reports have the same ranking.");
        } else if (comparison < 0) {
            System.out.println(first.name() + " ranks higher than " + second.name() + ".");
        } else {
            System.out.println(second.name() + " ranks higher than " + first.name() + ".");
        }
    }

    private static CorrelationReport readExistingReport(
            String label, CorrelationReportHistory history) {
        while (true) {
            System.out.println(label + " report name; you can always use exit to take a step back.");
            String name = readLine();
            if (name == null) {
                return null;
            }
            name = name.trim();
            if (isExit(name)) {
                return null;
            }
            CorrelationReport report = history.get(name);
            if (report != null) {
                return report;
            }
            System.out.println("No report named '" + name + "'. Available reports: "
                    + history.reportNames());
        }
    }

    private static double[] readData(String name, int expectedLength) {
        while (true) {
            System.out.println("Type in your spaced-out " + name + " values"
                    + (expectedLength < 0 ? " (no less than 2)" : " (exactly " + expectedLength + ")")
                    + "; you can always use exit to take a step back.");
            String input = readLine();
            if (input == null) {
                return null;
            }
            input = input.trim();
            if (isExit(input)) {
                return null;
            }
            String[] values = input.isEmpty() ? new String[0] : input.split("\\s+");
            if (values.length < 2 || (expectedLength >= 0 && values.length != expectedLength)) {
                System.out.println("SMH you've got those basic requirements wrong.");
                continue;
            }
            double[] result = new double[values.length];
            try {
                for (int i = 0; i < values.length; i++) {
                    result[i] = Double.parseDouble(values[i]);
                    if (!Double.isFinite(result[i])) {
                        throw new NumberFormatException();
                    }
                }
                return result;
            } catch (NumberFormatException e) {
                System.out.println("SMH you can't even type proper values in, what a bum.");
            }
        }
    }

    private static boolean isExit(String input) {
        return input.equalsIgnoreCase("выход") || input.equalsIgnoreCase("exit")
                || input.equalsIgnoreCase("q") || input.equals("0");
    }

    private static String readLine() {
        try {
            return in.hasNextLine() ? in.nextLine() : null;
        } catch (NoSuchElementException | IllegalStateException e) {
            return null;
        }
    }
}