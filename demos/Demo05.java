import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Demo05 {
    static int readCount(String text) throws IOException {
        try (var reader = new BufferedReader(new StringReader(text))) {
            String line = reader.readLine();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                throw new IOException("line 1: expected a count", e);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println(readCount("12"));
        try {
            readCount("twelve");
        } catch (IOException e) {
            System.out.println(e.getCause().getClass().getSimpleName());
        }
    }
}
