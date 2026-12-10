import java.util.HashMap;
import java.util.Locale;

public class Demo01 {
    record Tag(String text) {
        Tag {
            text = text.strip().toUpperCase(Locale.ROOT);
        }
    }

    public static void main(String[] args) {
        var shelf = new HashMap<Tag, String>();
        shelf.put(new Tag(" lab-7 "), "microscope");
        System.out.println(shelf.get(new Tag("LAB-7")));
    }
}
