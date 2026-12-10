package lab;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public final class Fees {
    public static BigDecimal charge(Duration elapsed, BigDecimal hourlyRate) {
        if (elapsed.isNegative() || hourlyRate.signum() < 0) {
            throw new IllegalArgumentException("Negative duration or rate");
        }
        long seconds = elapsed.getSeconds();
        long hours = seconds / 3600;
        if (seconds % 3600 != 0 || elapsed.getNano() != 0) {
            hours++;
        }
        return hourlyRate.multiply(BigDecimal.valueOf(hours))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
