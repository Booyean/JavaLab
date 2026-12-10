package lab;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public final class Reports {
    public static List<AssetId> overdue(Collection<Loan> loans, Instant cutoff) {
        return loans.stream()
                .filter(loan -> loan.end().isEmpty() && loan.start().isBefore(cutoff))
                .map(Loan::asset)
                .distinct()
                .sorted(java.util.Comparator.comparing(AssetId::value))
                .toList();
    }
}
