package com.interview.exceptions;

import static com.interview.util.Printer.*;

/**
 * Topic: writing custom checked & unchecked exceptions, best practices.
 */
public class CustomExceptions {

    // custom CHECKED exception
    static class InsufficientBalanceException extends Exception {
        private final double shortfall;

        InsufficientBalanceException(String message, double shortfall) {
            super(message);
            this.shortfall = shortfall;
        }

        double getShortfall() { return shortfall; }
    }

    // custom UNCHECKED exception with error code
    static class AccountNotFoundException extends RuntimeException {
        private final String errorCode;

        AccountNotFoundException(String accountId) {
            super("Account not found: " + accountId);
            this.errorCode = "ACC-404";
        }

        String getErrorCode() { return errorCode; }
    }

    static class BankService {
        private double balance = 1000;

        void withdraw(String accountId, double amount) throws InsufficientBalanceException {
            if (!"ACC1".equals(accountId)) throw new AccountNotFoundException(accountId);
            if (amount > balance) {
                throw new InsufficientBalanceException("Balance too low", amount - balance);
            }
            balance -= amount;
            line("Withdrawn " + amount + ", remaining " + balance);
        }
    }

    public static void main(String[] args) {
        title("Custom Exceptions");

        BankService bank = new BankService();
        try {
            bank.withdraw("ACC1", 300);
            bank.withdraw("ACC1", 5000);
        } catch (InsufficientBalanceException e) {
            show("checked", e.getMessage() + ", short by " + e.getShortfall());
        }

        try {
            bank.withdraw("ACC9", 10);
        } catch (AccountNotFoundException e) {
            show("unchecked", e.getMessage() + " [" + e.getErrorCode() + "]");
        } catch (InsufficientBalanceException e) {
            line("not reached");
        }

        section("Interview questions");
        qa("How do you create a custom exception?",
                "Extend Exception (checked) or RuntimeException (unchecked), provide constructors with\n"
                        + "message and cause (super(message, cause)), optionally extra fields like error codes.");
        qa("When to create checked vs unchecked custom exception?",
                "Checked: caller can reasonably recover (e.g. InsufficientBalance).\n"
                        + "Unchecked: programming errors / unrecoverable (invalid argument, not found in REST APIs).\n"
                        + "Modern frameworks (Spring) mostly use unchecked exceptions.");
        qa("Exception handling best practices?",
                "Catch specific exceptions; never swallow silently; don't catch Throwable/Error;\n"
                        + "keep the cause when wrapping; use try-with-resources; log OR rethrow (not both);\n"
                        + "don't use exceptions for normal control flow; throw early, catch late.");
        qa("Should custom exceptions be serializable?",
                "Throwable implements Serializable, so declare a serialVersionUID if you add fields.");
    }
}
