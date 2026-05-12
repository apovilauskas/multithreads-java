import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    private static final String[] SORT_OPTIONS = {
            "by id",
            "a-z by name",
            "z-a by name",
            "a-z by surname",
            "z-a by surname",
            "a-z by email",
            "z-a by email",
            "a-z by country",
            "z-a by country",
            "oldest-youngest",
            "youngest-oldest",
            "a-z by domain",
            "z-a by domain"
    };

    public static void main(String[] args) {
        CsvReadTask task1 = new CsvReadTask(1);
        CsvReadTask task2 = new CsvReadTask(2);
        CsvReadTask task3 = new CsvReadTask(3);

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        Thread t3 = new Thread(task3);

        t1.start();
        t2.start();
        t3.start();

        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            System.out.println("MAIN: join error 1 " + e);
            Thread.currentThread().interrupt();
            return;
        }

        List<Person> personList = new ArrayList<>();
        personList.addAll(task1.getPersonList());
        personList.addAll(task2.getPersonList());
        personList.addAll(task3.getPersonList());

        writePeopleToFile(personList, "output/AllRows.csv");

        try (Scanner terminalScanner = new Scanner(System.in)) {
            printSortOptions();
            int firstSortKey = readSortKey(terminalScanner, "Pick first sorting key: ");
            int secondSortKey = readSortKey(terminalScanner, "Pick second sorting key: ");
            DateRange dateRange = readDateRange(terminalScanner);

            List<Person> sortedPeople = personList.stream()
                    .filter(dateRange::contains)
                    .sorted(comparatorFor(firstSortKey).thenComparing(comparatorFor(secondSortKey)))
                    .collect(Collectors.toList());

            writePeopleToFile(sortedPeople, "output/SortedRows.csv");
            System.out.println("Wrote " + sortedPeople.size() + " rows to output/SortedRows.csv");
        }



    }

    private static void printSortOptions() {
        System.out.println();
        System.out.println("Sorting keys:");
        for (int i = 0; i < SORT_OPTIONS.length; i++) {
            System.out.println(i + ") " + SORT_OPTIONS[i]);
        }
    }

    private static int readSortKey(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                int input = Integer.parseInt(line);
                if (input >= 0 && input < SORT_OPTIONS.length) {
                    return input;
                }
            } catch (NumberFormatException e) {
                // Ask again below.
            }
            System.out.println("Please enter a number from 0 to " + (SORT_OPTIONS.length - 1) + ".");
        }
    }

    private static DateRange readDateRange(Scanner scanner) {
        while (true) {
            System.out.print("Filter by birth date? Enter 1 for all dates, 2 for date range: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }
            if ("1".equals(input)) {
                return DateRange.allDates();
            }
            if ("2".equals(input)) {
                return readCustomDateRange(scanner);
            }
            System.out.println("Please enter 1 or 2.");
        }
    }

    private static DateRange readCustomDateRange(Scanner scanner) {
        while (true) {
            try {
                System.out.print("From date (yyyy-mm-dd): ");
                LocalDate from = LocalDate.parse(scanner.nextLine().trim());
                System.out.print("To date (yyyy-mm-dd): ");
                LocalDate to = LocalDate.parse(scanner.nextLine().trim());
                if (!from.isAfter(to)) {
                    return new DateRange(from, to);
                }
                System.out.println("'From' date must be before or equal the 'to' date.");
            } catch (DateTimeException e) {
                System.out.println("Please use date format yyyy-mm-dd");
            }
        }
    }

    private static Comparator<Person> comparatorFor(int sortKey) {
        switch (sortKey) {
            case 0:
                return Comparator.comparingLong(Person::getId);
            case 1:
                return Comparator.comparing(Person::getFirstName);
            case 2:
                return Comparator.comparing(Person::getFirstName).reversed();
            case 3:
                return Comparator.comparing(Person::getLastName);
            case 4:
                return Comparator.comparing(Person::getLastName).reversed();
            case 5:
                return Comparator.comparing(Person::getEmail);
            case 6:
                return Comparator.comparing(Person::getEmail).reversed();
            case 7:
                return Comparator.comparing(Person::getCountry);
            case 8:
                return Comparator.comparing(Person::getCountry).reversed();
            case 9:
                return Comparator.comparing(Person::getBirthDate);
            case 10:
                return Comparator.comparing(Person::getBirthDate).reversed();
            case 11:
                return Comparator.comparing(Person::getDomain);
            case 12:
                return Comparator.comparing(Person::getDomain).reversed();
            default:
                throw new IllegalArgumentException("Unexpected sort key: " + sortKey);
        }
    }

    private static void writePeopleToFile(List<Person> people, String filePath) {
        File res = new File(filePath);
        try (FileWriter fileWriter = new FileWriter(res)) {
            for (Person p : people) {
                fileWriter.write(p.getId() + "," + p.getFirstName() + "," + p.getLastName() + ","
                        + p.getEmail() + "," + p.getGender() + "," + p.getCountry() + ","
                        + p.getDomain() + "," + p.getBirthDate() + '\n');
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static class DateRange {
        private final LocalDate from;
        private final LocalDate to;

        private DateRange(LocalDate from, LocalDate to) {
            this.from = from;
            this.to = to;
        }

        private static DateRange allDates() {
            return new DateRange(LocalDate.MIN, LocalDate.MAX);
        }

        private boolean contains(Person person) {
            return !person.getBirthDate().isBefore(from) && !person.getBirthDate().isAfter(to);
        }
    }
}
