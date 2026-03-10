package com.example.ecommerce.domain;

/**
 * Value Object representing Money with currency support.
 * Demonstrates immutability and value object pattern.
 * DDD (Domain-Driven Design) concept.
 */
public class Money {
    public static final Money ZERO = new Money(0.0, Currency.USD);

    private final double amount;
    private final Currency currency;

    public Money(double amount, Currency currency) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        this.amount = amount;
        this.currency = currency;
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount + other.amount, this.currency);
    }

    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot subtract different currencies");
        }
        if (other.amount > this.amount) {
            throw new IllegalArgumentException("Result would be negative");
        }
        return new Money(this.amount - other.amount, this.currency);
    }

    public Money multiply(double factor) {
        if (factor < 0) {
            throw new IllegalArgumentException("Multiply factor cannot be negative");
        }
        return new Money(this.amount * factor, this.currency);
    }

    public boolean isGreaterThan(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot compare different currencies");
        }
        return this.amount > other.amount;
    }

    public boolean isGreaterThanOrEqual(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot compare different currencies");
        }
        return this.amount >= other.amount;
    }

    public double getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return Double.compare(money.amount, amount) == 0 && currency == money.currency;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(amount) * 31 + currency.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s %.2f", currency, amount);
    }

    public enum Currency {
        USD("$"),
        EUR("€"),
        INR("₹");

        private final String symbol;

        Currency(String symbol) {
            this.symbol = symbol;
        }

        public String getSymbol() {
            return symbol;
        }
    }
}
