import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public class Demo07 {
    public static void main(String[] args) {
        var tariff = new BigDecimal("1.005");
        var amount = tariff.multiply(BigDecimal.valueOf(2));
        System.out.println(amount.setScale(2, RoundingMode.HALF_UP));
        System.out.println(Duration.ofHours(1).plusNanos(1).toHours());
        System.out.println(new BigDecimal("2.0").equals(new BigDecimal("2.00")));
    }
}
