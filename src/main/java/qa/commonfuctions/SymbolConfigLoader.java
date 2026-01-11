package qa.commonfuctions;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.LinkedHashMap;
import java.util.Map;

public class SymbolConfigLoader {

    public static Map<String, Long> loadSymbolMap(String classpathFile) {

        Map<String, Long> symbolMap = new LinkedHashMap<>();

        try (InputStream is = SymbolConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(classpathFile)) {

            if (is == null) {
                throw new RuntimeException(
                        "❌ Config file not found in classpath: " + classpathFile);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();

                    // Skip comments & empty lines
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    String[] parts = line.split("=");
                    if (parts.length != 2) {
                        throw new RuntimeException("Invalid config line: " + line);
                    }

                    String symbol = parts[0].trim();
                    long symbolId = Long.parseLong(parts[1].trim());

                    if (symbol.contains("NIFTY_")) {
                        symbol = symbol.replace("_", " ");
                    }

                    symbolMap.put(symbol, symbolId);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("❌ Failed to load symbol config", e);
        }

        return symbolMap;
    }
}
