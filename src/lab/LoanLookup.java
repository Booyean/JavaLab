package lab;

import java.util.Optional;

@FunctionalInterface
public interface LoanLookup {
    Optional<Loan> find(AssetId asset);
}
