import java.time.LocalDateTime;


public class WeatherData {
    public int day;
    public double temp;
    public int humidity;
    public double wind;
    public int comfortIndex;
    public String label;
    public LocalDateTime timestamp; // when record was created


    public WeatherData(int day, double temp, int humidity, double wind, int comfortIndex, String label) {
        this.day = day;
        this.temp = temp;
        this.humidity = humidity;
        this.wind = wind;
        this.comfortIndex = comfortIndex;
        this.label = label;
        this.timestamp = LocalDateTime.now();
    }


    // Serialize to CSV-like text line (used for quick-load/save)
    public String toTextLine() {
// Escape label commas by replacing with -
        String safeLabel = label.replace(",", " -");
        return day + "," + temp + "," + humidity + "," + wind + "," + comfortIndex + "," + safeLabel + "," + timestamp.toString();
    }


    // Simple JSON fragment
    public String toJsonFragment() {
        StringBuilder sb = new StringBuilder();
        sb.append(" {");
        sb.append("\n \"day\": " + day + ",");
        sb.append("\n \"temp\": " + temp + ",");
        sb.append("\n \"humidity\": " + humidity + ",");
        sb.append("\n \"wind\": " + wind + ",");
        sb.append("\n \"index\": " + comfortIndex + ",");
        sb.append("\n \"label\": \"" + label.replace("\"", "\\\"") + "\",");
        sb.append("\n \"timestamp\": \"" + timestamp.toString() + "\"");
        sb.append("\n }");
        return sb.toString();
    }
}