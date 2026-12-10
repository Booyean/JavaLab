package lab;

import java.math.BigDecimal;

public interface Ledger extends LoanLookup {
    boolean commit(Loan expected, Loan closed, BigDecimal charge);
}
