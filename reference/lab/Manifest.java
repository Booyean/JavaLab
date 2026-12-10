package lab;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Manifest {
    public static List<AssetId> read(Path path) throws IOException {
        List<AssetId> ids = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    ids.add(new AssetId(line));
                } catch (IllegalArgumentException problem) {
                    throw new IOException("line " + number, problem);
                }
            }
        }
        return List.copyOf(ids);
    }
}
