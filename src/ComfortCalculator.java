public class ComfortCalculator {


    // Calculate a creative comfort index (0 - 100)
    public static int calculateIndex(double temp, int humidity, double wind) {
// Temp score: ideal around 24C
        double tempScore = 100 - Math.abs(temp - 24.0) * 2.2; // more sensitive to deviation


// Humidity penalty: too high humidity is worse, but low humidity can also be unpleasant
        double humidityPenalty = 0;
        if (humidity >= 60) humidityPenalty = (humidity - 50) * 0.6; // penalize high humidity more
        else humidityPenalty = (50 - humidity) * 0.15; // slight penalty for very low humidity


// Wind bonus: gentle wind helps, very strong wind may be uncomfortable
        double windBonus = Math.min(8.0, wind) * 1.3; // cap wind bonus at sensible value
        if (wind > 25) windBonus -= (wind - 25) * 0.8; // heavy wind reduces comfort


// Extreme temperature penalty
        double extreme = 0;
        if (temp >= 40) extreme += 30;
        if (temp <= 0) extreme += 25;


// Dying weather detection: combine multiple extremes
        double dyingPenalty = 0;
        if (temp >= 50 || humidity >= 95) dyingPenalty += 25;
        if (temp <= -10 && wind > 15) dyingPenalty += 20;


        double score = tempScore - humidityPenalty + windBonus - extreme - dyingPenalty;


// Small randomness to vary labels slightly (but deterministic feel is nicer) -> keep fixed


        int finalScore = (int) Math.round(Math.max(0, Math.min(100, score)));
        return finalScore;
    }


    // More expressive labels and art-like descriptions
    public static String label(int index) {
        if (index >= 90) return "🌞 Perfect Breeze Bliss";
        if (index >= 75) return "😀 Nice & Fresh";
        if (index >= 60) return "🙂 Mild & Pleasant";
        if (index >= 45) return "😐 Meh — Slightly Off";
        if (index >= 30) return "😣 Sticky & Irritating";
        if (index >= 15) return "🔥 Sweaty Hell Mode";
        if (index >= 5) return "💀 Dying Weather — Stay Indoors";
        return "☠️ Cataclysmic — Take Shelter";
    }


    // ASCII meter generator: returns a string bar of length width
    public static String asciiMeter(int index, int width) {
        int filled = (int) Math.round((index / 100.0) * width);
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < filled; i++) sb.append("█");
        for (int i = filled; i < width; i++) sb.append("-");
        sb.append("] " + index + "%");
        return sb.toString();
    }
}