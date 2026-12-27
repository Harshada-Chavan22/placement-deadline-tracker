import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

class Application {
    String company, role, status;
    LocalDate deadline;
    Application(String c, String r, LocalDate d, String s) {
        company = c; role = r; deadline = d; status = s;
    }
    public String toString() {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        String flag = days < 0 ? " [OVERDUE]" : days <= 7 ? " [DUE SOON]" : "";
        return company + " | " + role + " | Deadline: " + deadline +
               " (" + days + " days left) | Status: " + status + flag;
    }
}

public class Main {
    static final Path FILE = Path.of("applications.csv");
    static List<Application> apps = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    static void load() throws IOException {
        if (!Files.exists(FILE)) return;
        for (String line : Files.readAllLines(FILE)) {
            if (line.isBlank()) continue;
            String[] p = line.split(",", -1);
            if (p.length == 4)
                apps.add(new Application(p[0], p[1], LocalDate.parse(p[2]), p[3]));
        }
    }

    static void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Application a : apps)
            lines.add(a.company + "," + a.role + "," + a.deadline + "," + a.status);
        Files.write(FILE, lines);
    }

    static void add() throws IOException {
        System.out.print("Company: "); String c = sc.nextLine().trim();
        System.out.print("Role: "); String r = sc.nextLine().trim();
        System.out.print("Deadline (yyyy-mm-dd): ");
        LocalDate d;
        try { d = LocalDate.parse(sc.nextLine().trim()); }
        catch (Exception e) { System.out.println("Invalid date. Use yyyy-mm-dd"); return; }
        System.out.print("Status (Not Applied/Applied/OA/Interview/Offer/Rejected): ");
        String s = sc.nextLine().trim();
        apps.add(new Application(c, r, d, s));
        save();
        System.out.println("Added: " + c);
    }

    static void list(boolean upcomingOnly) {
        List<Application> sorted = new ArrayList<>(apps);
        sorted.sort(Comparator.comparing(a -> a.deadline));
        boolean found = false;
        for (Application a : sorted) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), a.deadline);
            if (upcomingOnly && (days < 0 || days > 7)) continue;
            System.out.println(a); found = true;
        }
        if (!found) System.out.println("No applications found.");
    }

    public static void main(String[] args) throws IOException {
        load();
        while (true) {
            System.out.println("\n1. Add  2. List all  3. Due in 7 days  4. Exit");
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();
            if (ch.equals("1")) add();
            else if (ch.equals("2")) list(false);
            else if (ch.equals("3")) list(true);
            else if (ch.equals("4")) break;
            else System.out.println("Invalid choice");
        }
    }
}