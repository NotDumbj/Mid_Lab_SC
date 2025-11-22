// File: WeatherComfortSystem.java
// Main application. Advanced version: autosave versioning, multi-records per day, trend analysis, streaks.

import java.util.*;
        import java.io.*;
        import java.time.*;
        import java.time.format.DateTimeFormatter;

public class WeatherComfortSystem {

    static ArrayList<WeatherData> list = new ArrayList<>();
    static HashMap<Integer, ArrayList<WeatherData>> map = new HashMap<>();
    static Scanner sc = new Scanner(System.in);

    // File base names
    static final String TXT_FILE = "weather_data";
    static final String JSON_BASE = "weather_data";

    public static void main(String[] args) {
        loadFromFile();

        System.out.println("==========================================");
        System.out.println("   🌤 WEATHER COMFORT SYSTEM 3.0 — ADVANCED");
        System.out.println("  Multi-Record • Autosave Versioning • Insights");
        System.out.println("==========================================\n");

        int choice;
        do {
            showMenu();
            choice = safeIntInput("Enter choice: ");
            switch (choice) {
                case 1 -> addRecord();
                case 2 -> viewAll();
                case 3 -> searchRecordsByDay();
                case 4 -> groupByCategory();
                case 5 -> highestComfort();
                case 6 -> lowestComfort();
                case 7 -> averageComfort();
                case 8 -> deleteRecord();
                case 9 -> updateRecord();
                case 11 -> showTrendsAndStreaks();
                case 10 -> System.out.println("Saving and exiting... Goodbye!");
                default -> System.out.println("Invalid choice — try again.");
            }
        } while (choice != 10);

        saveToVersionedFiles();
    }

    static void showMenu() {
        System.out.println();
        System.out.println("1. Add Weather Record");
        System.out.println("2. View All Records");
        System.out.println("3. Search Records by Day");
        System.out.println("4. Group Records by Comfort Category");
        System.out.println("5. Highest Comfort Day");
        System.out.println("6. Lowest Comfort Day");
        System.out.println("7. Average Comfort Index");
        System.out.println("8. Delete a Record");
        System.out.println("9. Update a Record");
        System.out.println("11. Trends & Streaks (Insights)");
        System.out.println("10. Exit");
    }

    // Safe inputs
    public static int safeIntInput(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine();
            try { return Integer.parseInt(input.trim()); }
            catch (Exception e) { System.out.println("❌ Enter an integer!"); }
        }
    }

    public static double safeDoubleInput(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine();
            try { return Double.parseDouble(input.trim()); }
            catch (Exception e) { System.out.println("❌ Enter a number!"); }
        }
    }

    // Add record
    static void addRecord() {
        int day = safeIntInput("Enter day number (integer): ");
        double temp = safeDoubleInput("Enter temperature (°C): ");
        int humidity = safeIntInput("Enter humidity (%): ");
        double wind = safeDoubleInput("Enter wind speed (km/hr): ");

        int index = ComfortCalculator.calculateIndex(temp, humidity, wind);
        String label = ComfortCalculator.label(index);

        WeatherData w = new WeatherData(day, temp, humidity, wind, index, label);
        list.add(w);
        map.putIfAbsent(day, new ArrayList<>());
        map.get(day).add(w);

        System.out.println("\nAdded: Day " + day + " — " + label);
        System.out.println(ComfortCalculator.asciiMeter(index, 28));

        saveToVersionedFiles();
    }

    // View all
    static void viewAll() {
        if (list.isEmpty()) { System.out.println("No records yet."); return; }
        System.out.printf("\n%-5s | %-6s | %-7s | %-6s | %-6s | %-20s\n", "DAY", "TEMP", "HUMID", "WIND", "INDEX", "LABEL");
        System.out.println("---------------------------------------------------------------------");
        for (WeatherData w : list) {
            System.out.printf("%-5d | %-6.1f | %-7d | %-6.1f | %-6d | %-20s\n", w.day, w.temp, w.humidity, w.wind, w.comfortIndex, w.label);
        }
    }

    // Search by day (shows all entries + day summary)
    static void searchRecordsByDay() {
        int d = safeIntInput("Enter day to search: ");
        if (!map.containsKey(d)) { System.out.println("No records for day " + d); return; }
        ArrayList<WeatherData> dayList = map.get(d);
        System.out.println("\nRecords for day " + d + ":");
        for (int i = 0; i < dayList.size(); i++) {
            WeatherData w = dayList.get(i);
            System.out.printf("%d) Temp: %.1f°C | Hum: %d%% | Wind: %.1f km/h | Index: %d | %s\n", i+1, w.temp, w.humidity, w.wind, w.comfortIndex, w.label);
            System.out.println(ComfortCalculator.asciiMeter(w.comfortIndex, 24));
        }
        daySummary(d, dayList);
    }

    // Day summary
    static void daySummary(int d, ArrayList<WeatherData> dayList) {
        int best = Integer.MIN_VALUE;
        int worst = Integer.MAX_VALUE;
        int sum = 0;
        for (WeatherData w : dayList) {
            best = Math.max(best, w.comfortIndex);
            worst = Math.min(worst, w.comfortIndex);
            sum += w.comfortIndex;
        }
        double avg = sum / (double) dayList.size();
        System.out.println("\nDay " + d + " Summary:");
        System.out.println("→ Best: " + best + " — " + ComfortCalculator.label(best));
        System.out.println("→ Worst: " + worst + " — " + ComfortCalculator.label(worst));
        System.out.printf("→ Average: %.2f — %s\n", avg, ComfortCalculator.label((int)Math.round(avg)));
    }

    // Group by category
    static void groupByCategory() {
        if (list.isEmpty()) { System.out.println("No data."); return; }
        HashMap<String, ArrayList<WeatherData>> groups = new HashMap<>();
        for (WeatherData w : list) {
            groups.putIfAbsent(w.label, new ArrayList<>());
            groups.get(w.label).add(w);
        }
        System.out.println("\n===== Grouped by Category =====");
        for (String cat : groups.keySet()) {
            System.out.println("\n" + cat + ":");
            for (WeatherData w : groups.get(cat)) {
                System.out.println("- Day " + w.day + " | Index: " + w.comfortIndex + " | " + w.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            }
        }
    }

    // Highest comfort across all records
    static void highestComfort() {
        if (list.isEmpty()) { System.out.println("No data."); return; }
        WeatherData max = Collections.max(list, Comparator.comparingInt(a -> a.comfortIndex));
        System.out.println("\nHighest Comfort Record -> Day " + max.day + " | Index: " + max.comfortIndex + " | " + max.label);
        System.out.println(ComfortCalculator.asciiMeter(max.comfortIndex, 30));
    }

    static void lowestComfort() {
        if (list.isEmpty()) { System.out.println("No data."); return; }
        WeatherData min = Collections.min(list, Comparator.comparingInt(a -> a.comfortIndex));
        System.out.println("\nLowest Comfort Record -> Day " + min.day + " | Index: " + min.comfortIndex + " | " + min.label);
        System.out.println(ComfortCalculator.asciiMeter(min.comfortIndex, 30));
    }

    static void averageComfort() {
        if (list.isEmpty()) { System.out.println("No data."); return; }
        double avg = list.stream().mapToInt(w -> w.comfortIndex).average().orElse(0);
        System.out.printf("\nAverage Comfort Index over all records: %.2f — %s\n", avg, ComfortCalculator.label((int)Math.round(avg)));
    }

    // Delete record (select by day and index)
    static void deleteRecord() {
        int d = safeIntInput("Enter day to delete from: ");
        if (!map.containsKey(d)) { System.out.println("No such day."); return; }
        ArrayList<WeatherData> dayList = map.get(d);
        for (int i = 0; i < dayList.size(); i++) {
            WeatherData w = dayList.get(i);
            System.out.printf("%d) Temp: %.1f | Hum: %d | Wind: %.1f | Index: %d\n", i+1, w.temp, w.humidity, w.wind, w.comfortIndex);
        }
        int pick = safeIntInput("Choose record number to delete: ") - 1;
        if (pick < 0 || pick >= dayList.size()) { System.out.println("Invalid."); return; }
        WeatherData removed = dayList.remove(pick);
        list.remove(removed);
        if (dayList.isEmpty()) map.remove(d);
        System.out.println("Deleted record.");
        saveToVersionedFiles();
    }

    // Update
    static void updateRecord() {
        int d = safeIntInput("Enter day to update: ");
        if (!map.containsKey(d)) { System.out.println("No such day."); return; }
        ArrayList<WeatherData> dayList = map.get(d);
        for (int i = 0; i < dayList.size(); i++) {
            WeatherData w = dayList.get(i);
            System.out.printf("%d) Temp: %.1f | Hum: %d | Wind: %.1f | Index: %d\n", i+1, w.temp, w.humidity, w.wind, w.comfortIndex);
        }
        int pick = safeIntInput("Choose record number to update: ") - 1;
        if (pick < 0 || pick >= dayList.size()) { System.out.println("Invalid."); return; }
        WeatherData w = dayList.get(pick);
        w.temp = safeDoubleInput("New temp: ");
        w.humidity = safeIntInput("New humidity: ");
        w.wind = safeDoubleInput("New wind: ");
        w.comfortIndex = ComfortCalculator.calculateIndex(w.temp, w.humidity, w.wind);
        w.label = ComfortCalculator.label(w.comfortIndex);
        System.out.println("Updated.");
        System.out.println(ComfortCalculator.asciiMeter(w.comfortIndex, 28));
        saveToVersionedFiles();
    }

    // Trends & streaks
    static void showTrendsAndStreaks() {
        if (list.isEmpty()) { System.out.println("No data."); return; }

        // Trend using last up to 7 records
        int window = Math.min(7, list.size());
        List<WeatherData> recent = list.subList(list.size()-window, list.size());
        double firstAvg = recent.get(0).comfortIndex;
        double lastAvg = recent.get(recent.size()-1).comfortIndex;

        System.out.println("\n=== Trends & Streaks ===");
        if (lastAvg > firstAvg) System.out.println("Trend: Weather seems to be IMPROVING (recent records). 👍");
        else if (lastAvg < firstAvg) System.out.println("Trend: Weather seems to be WORSENING. ⚠️");
        else System.out.println("Trend: No clear change.");

        // Day-level streaks: compute average index per day in chronological day order
        TreeMap<Integer, Double> dayAverages = new TreeMap<>();
        for (Integer day : map.keySet()) {
            ArrayList<WeatherData> ds = map.get(day);
            double avg = ds.stream().mapToInt(w -> w.comfortIndex).average().orElse(0);
            dayAverages.put(day, avg);
        }

        int longestGood = 0, currentGood = 0;
        int longestBad = 0, currentBad = 0;
        for (double avg : dayAverages.values()) {
            if (avg >= 60) { currentGood++; longestGood = Math.max(longestGood, currentGood); currentBad = 0; }
            else if (avg <= 40) { currentBad++; longestBad = Math.max(longestBad, currentBad); currentGood = 0; }
            else { currentGood = 0; currentBad = 0; }
        }

        System.out.println("Longest comfortable-day streak (avg >=60): " + longestGood);
        System.out.println("Longest bad-day streak (avg <=40): " + longestBad);

        // Show last 5-day mini report
        System.out.println("\nLast up to 5 day averages:");
        List<Integer> days = new ArrayList<>(dayAverages.keySet());
        int start = Math.max(0, days.size()-5);
        for (int i = start; i < days.size(); i++) {
            int day = days.get(i);
            double avg = dayAverages.get(day);
            System.out.printf("Day %d -> Avg: %.2f | %s\n", day, avg, ComfortCalculator.label((int)Math.round(avg)));
        }
    }

    // ================= File IO: versioned saving and loading =================

    static void saveToVersionedFiles() {
        // Find next version number
        int v = nextVersionNumber(TXT_FILE, "txt");
        String txtName = TXT_FILE + "_v" + v + ".txt";
        String jsonName = JSON_BASE + "_v" + v + ".json";

        try (PrintWriter txt = new PrintWriter(new FileWriter(txtName))) {
            for (WeatherData w : list) txt.println(w.toTextLine());
        } catch (Exception e) { System.out.println("Failed to write TXT: " + e.getMessage()); }

        try (PrintWriter json = new PrintWriter(new FileWriter(jsonName))) {
            json.println("[");
            for (int i = 0; i < list.size(); i++) {
                json.println(list.get(i).toJsonFragment() + (i == list.size()-1 ? "" : ","));
            }
            json.println("]");
        } catch (Exception e) { System.out.println("Failed to write JSON: " + e.getMessage()); }

        System.out.println("Saved to: " + txtName + " and " + jsonName);
    }

    // Determine next available version number by scanning existing files
    static int nextVersionNumber(String base, String ext) {
        int max = 0;
        File cwd = new File(".");
        String prefix = base + "_v";
        File[] files = cwd.listFiles();
        if (files == null) return 1;
        for (File f : files) {
            String n = f.getName();
            if (n.startsWith(prefix) && n.endsWith("." + ext)) {
                try {
                    String mid = n.substring(prefix.length(), n.lastIndexOf('.'));
                    int num = Integer.parseInt(mid);
                    max = Math.max(max, num);
                } catch (Exception ignored) {}
            }
        }
        return max + 1;
    }

    // Load from latest versioned TXT if present
    static void loadFromFile() {
        // find latest txt version
        File cwd = new File(".");
        File[] files = cwd.listFiles();
        if (files == null) return;
        int latest = 0;
        String latestName = null;
        for (File f : files) {
            String n = f.getName();
            if (n.startsWith(TXT_FILE + "_v") && n.endsWith(".txt")) {
                try {
                    String mid = n.substring((TXT_FILE + "_v").length(), n.lastIndexOf('.'));
                    int num = Integer.parseInt(mid);
                    if (num > latest) { latest = num; latestName = n; }
                } catch (Exception ignored) {}
            }
        }
        if (latestName == null) return; // nothing to load

        try (Scanner fs = new Scanner(new File(latestName))) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine();
                String[] p = line.split(",");
                if (p.length < 6) continue;
                int d = Integer.parseInt(p[0]);
                double t = Double.parseDouble(p[1]);
                int h = Integer.parseInt(p[2]);
                double w = Double.parseDouble(p[3]);
                int idx = Integer.parseInt(p[4]);
                String label = p[5];
                WeatherData wd = new WeatherData(d, t, h, w, idx, label);
                list.add(wd);
                map.putIfAbsent(d, new ArrayList<>());
                map.get(d).add(wd);
            }
            System.out.println("Loaded " + list.size() + " records from " + latestName);
        } catch (Exception e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }
    }
}
