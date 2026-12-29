
package model;

import java.util.Currency;
import java.util.Objects;

public record Money(long minorUnits, Currency currency) {

    public Money {
        Objects.requireNonNull(currency);

        if (currency.getDefaultFractionDigits() < 0) {
            throw new IllegalArgumentException(
                    "Invalid currency");
        }
    }

    public static Money ofRupees(long rupees) {
        return new Money(
                Math.multiplyExact(rupees, 100),
                Currency.getInstance("INR"));
    }

    public Money plus(Money other) {
        checkCurrency(other);

        return new Money(
                Math.addExact(minorUnits, other.minorUnits),
                currency);
    }

    public Money minus(Money other) {
        checkCurrency(other);

        return new Money(
                Math.subtractExact(minorUnits, other.minorUnits),
                currency);
    }

    public Money times(long multiplier) {
        return new Money(
                Math.multiplyExact(minorUnits, multiplier),
                currency);
    }

    private void checkCurrency(Money other) {

        Objects.requireNonNull(other);

        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currency mismatch");
        }
    }

    @Override
    public String toString() {
        return currency.getCurrencyCode() + " "
                + String.format("%.2f", minorUnits / 100.0);
    }
}
