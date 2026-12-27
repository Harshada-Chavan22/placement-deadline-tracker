
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Application {
    String company, role, status;
    LocalDate deadline;

    Application(String c, String r, LocalDate d, String s) {
        company = c;
        role = r;
        deadline = d;
        status = s;
    }

    public String toString() {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        String flag = days < 0 ? " [OVERDUE]" :
                      days <= 7 ? " [DUE SOON]" : "";

        return company + " | " + role + " | Deadline: " + deadline +
               " (" + days + " days left) | Status: " + status + flag;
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

    static void load() throws IOException {
        if (!Files.exists(FILE)) return;

        int skipped = 0;

        for (String line : Files.readAllLines(FILE)) {
            if (line.isBlank()) continue;

            String[] p = line.split(",", -1);

            try {
                if (p.length != 4) {
                    skipped++;
                    continue;
                }

                LocalDate date = LocalDate.parse(p[2].trim());

                apps.add(new Application(
                    p[0].trim(),
                    p[1].trim(),
                    date,
                    p[3].trim()
                ));

            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            System.out.println(skipped +
                " invalid CSV record(s) skipped.");
        }
    }

    static void save() throws IOException {
        List<String> lines = new ArrayList<>();

        for (Application a : apps) {
            lines.add(a.company + "," + a.role + "," +
                      a.deadline + "," + a.status);
        }

        Files.write(FILE, lines);
    }

    static void add() throws IOException {
        System.out.print("Company: ");
        String c = sc.nextLine().trim();

        if (c.isEmpty()) {
            System.out.println("Company name cannot be empty.");
            return;
        }

        System.out.print("Role: ");
        String r = sc.nextLine().trim();

        if (r.isEmpty()) {
            System.out.println("Role cannot be empty.");
            return;
        }

        System.out.print("Deadline (yyyy-mm-dd): ");
        LocalDate d;

        try {
            d = LocalDate.parse(sc.nextLine().trim());

            if (d.isBefore(LocalDate.now())) {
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

        String s = sc.nextLine().trim();

        if (!VALID_STATUSES.contains(s)) {
            System.out.println("Invalid status. Please enter a valid status.");
            return;
        }

        apps.add(new Application(c, r, d, s));
        save();

        System.out.println("Application added successfully!");
    }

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

    public static void main(String[] args) {
        try {
            load();

            while (true) {
                System.out.println(
                    "\n1. Add  2. List all  3. Due in 7 days  4. Exit"
                );

                System.out.print("Choice: ");
                String ch = sc.nextLine().trim();

                if (ch.equals("1")) {
                    add();
                } else if (ch.equals("2")) {
                    list(false);
                } else if (ch.equals("3")) {
                    list(true);
                } else if (ch.equals("4")) {
                    System.out.println("Thank you for using the tracker!");
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            }

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
