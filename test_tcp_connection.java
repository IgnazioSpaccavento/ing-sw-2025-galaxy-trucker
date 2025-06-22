import java.io.*;
import java.net.*;
import java.util.regex.*;

public class TestTCPConnection {
    private static final Pattern JSON_STRING_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern JSON_NUMBER_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(\\d+)");

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java TestTCPConnection <host> <port>");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to " + host + ":" + port);

            // Test message handling
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("Received: " + message);

                if (message.startsWith("GAME_SNAPSHOT:")) {
                    String snapshotData = message.substring("GAME_SNAPSHOT:".length()).trim();
                    System.out.println("Snapshot length: " + snapshotData.length());

                    // Test JSON parsing
                    String level = extractJsonValue(snapshotData, "level");
                    String stateName = extractJsonValue(snapshotData, "stateName");
                    String numPlayers = extractJsonValue(snapshotData, "numPlayers");

                    System.out.println("Parsed values:");
                    System.out.println("  Level: " + level);
                    System.out.println("  State: " + stateName);
                    System.out.println("  Players: " + numPlayers);
                }
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String extractJsonValue(String json, String key) {
        // Try string pattern first
        Matcher stringMatcher = JSON_STRING_PATTERN.matcher(json);
        while (stringMatcher.find()) {
            if (stringMatcher.group(1).equals(key)) {
                return stringMatcher.group(2);
            }
        }

        // Try number pattern
        Matcher numberMatcher = JSON_NUMBER_PATTERN.matcher(json);
        while (numberMatcher.find()) {
            if (numberMatcher.group(1).equals(key)) {
                return numberMatcher.group(2);
            }
        }

        return null;
    }
}
