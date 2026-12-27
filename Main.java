
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Application {
    String company, role, status;
    LocalDate deadline;

    Application(String company, String role, LocalDate deadline, String status) {
        this.company = company;
        this.role = role;
        this.deadline = deadline;
        this.status = status;
    }

    public String toString() {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);

        String flag = days < 0 ? " [OVERDUE]" :
                      days <= 7 ? " [DUE SOON]" : "";

        return company + " | " + role +
               " | Deadline: " + deadline +
               " (" + days + " days left)" +
               " | Status: " + status + flag;
    }
}

public class Main {

    static final Path FILE = Path.of("applications.csv");
    static List<Application> apps = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    static final List<String> VALID_STATUSES = Arrays.asList(
        "Not Applied", "Applied", "OA",
        "Interview", "Offer", "Rejected"
    );

    // Escape CSV values
    static String escapeCSV(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Parse CSV values safely
    static List<String> parseCSV(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (ch == ',' && !insideQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Invalid CSV quotes");
        }

        values.add(current.toString());
        return values;
    }

    // Load applications
    static void load() throws IOException {
        if (!Files.exists(FILE)) return;

        int skipped = 0;

        for (String line : Files.readAllLines(FILE)) {
            if (line.isBlank()) continue;

            try {
                List<String> p = parseCSV(line);

                if (p.size() != 4) {
                    skipped++;
                    continue;
                }

                LocalDate date = LocalDate.parse(p.get(2).trim());

                if (p.get(0).isBlank() || p.get(1).isBlank()
                        || !VALID_STATUSES.contains(p.get(3).trim())) {
                    skipped++;
                    continue;
                }

                apps.add(new Application(
                    p.get(0),
                    p.get(1),
                    date,
                    p.get(3).trim()
                ));

            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            System.out.println(skipped + " invalid CSV record(s) skipped.");
        }
    }

    // Save applications
    static void save() throws IOException {
        List<String> lines = new ArrayList<>();

        for (Application a : apps) {
            lines.add(
                escapeCSV(a.company) + "," +
                escapeCSV(a.role) + "," +
                a.deadline + "," +
                escapeCSV(a.status)
            );
        }

        Files.write(FILE, lines);
    }

    // Add application
    static void add() throws IOException {
        System.out.print("Company: ");
        String company = sc.nextLine().trim();

        if (company.isEmpty()) {
            System.out.println("Company name cannot be empty.");
            return;
        }

        System.out.print("Role: ");
        String role = sc.nextLine().trim();

        if (role.isEmpty()) {
            System.out.println("Role cannot be empty.");
            return;
        }

        System.out.print("Deadline (yyyy-mm-dd): ");
        LocalDate deadline;

        try {
            deadline = LocalDate.parse(sc.nextLine().trim());

            if (deadline.isBefore(LocalDate.now())) {
                System.out.println("Deadline cannot be in the past.");
                return;
            }
        } catch (Exception e) {
            System.out.println("Invalid date. Use yyyy-mm-dd.");
            return;
        }

        System.out.print(
            "Status (Not Applied/Applied/OA/Interview/Offer/Rejected): "
        );

        String status = sc.nextLine().trim();

        if (!VALID_STATUSES.contains(status)) {
            System.out.println("Invalid status.");
            return;
        }

        apps.add(new Application(company, role, deadline, status));
        save();

        System.out.println("Application added successfully!");
    }

    // List applications
    static void list(boolean upcomingOnly) {
        List<Application> sorted = new ArrayList<>(apps);
        sorted.sort(Comparator.comparing(a -> a.deadline));

        boolean found = false;

        for (Application a : sorted) {
            long days = ChronoUnit.DAYS.between(
                LocalDate.now(), a.deadline
            );

            if (upcomingOnly && (days < 0 || days > 7)) {
                continue;
            }

            System.out.println(a);
            found = true;
        }

        if (!found) {
            System.out.println("No applications found.");
        }
    }

    // Search application
    static void search() {
        System.out.print("Enter company name or role: ");
        String keyword = sc.nextLine().trim().toLowerCase();

        if (keyword.isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }

        boolean found = false;

        for (Application a : apps) {
            if (a.company.toLowerCase().contains(keyword) ||
                a.role.toLowerCase().contains(keyword)) {

                System.out.println(a);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching applications found.");
        }
    }

    // Update application status
    static void update() throws IOException {
        if (apps.isEmpty()) {
            System.out.println("No applications available.");
            return;
        }

        list(false);

        System.out.print("Enter company name to update: ");
        String company = sc.nextLine().trim();

        for (Application a : apps) {
            if (a.company.equalsIgnoreCase(company)) {

                System.out.println("Valid statuses: " + VALID_STATUSES);
                System.out.print("Enter new status: ");

                String status = sc.nextLine().trim();

                if (!VALID_STATUSES.contains(status)) {
                    System.out.println("Invalid status.");
                    return;
                }

                a.status = status;
                save();

                System.out.println("Status updated successfully!");
                return;
            }
        }

        System.out.println("Application not found.");
    }

    // Delete application
    static void delete() throws IOException {
        if (apps.isEmpty()) {
            System.out.println("No applications available.");
            return;
        }

        list(false);

        System.out.print("Enter company name to delete: ");
        String company = sc.nextLine().trim();

        Iterator<Application> iterator = apps.iterator();

        while (iterator.hasNext()) {
            Application a = iterator.next();

            if (a.company.equalsIgnoreCase(company)) {
                iterator.remove();
                save();

                System.out.println("Application deleted successfully!");
                return;
            }
        }

        System.out.println("Application not found.");
    }

    // Main menu
    public static void main(String[] args) {
        try {
            load();

            while (true) {
                System.out.println("\n===== PLACEMENT DEADLINE TRACKER =====");
                System.out.println("1. Add Application");
                System.out.println("2. List All Applications");
                System.out.println("3. Applications Due in 7 Days");
                System.out.println("4. Search Application");
                System.out.println("5. Update Application Status");
                System.out.println("6. Delete Application");
                System.out.println("7. Exit");

                System.out.print("Choose an option: ");
                String choice = sc.nextLine().trim();

                switch (choice) {
                    case "1":
                        add();
                        break;
                    case "2":
                        list(false);
                        break;
                    case "3":
                        list(true);
                        break;
                    case "4":
                        search();
                        break;
                    case "5":
                        update();
                        break;
                    case "6":
                        delete();
                        break;
                    case "7":
                        System.out.println("Thank you for using the tracker!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            }

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
