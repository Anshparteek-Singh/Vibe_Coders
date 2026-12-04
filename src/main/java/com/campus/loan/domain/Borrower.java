package com.campus.loan.domain;

import java.util.Objects;

/** A campus member who may borrow equipment. */
public class Borrower {
    private final String id;
    private final String name;
    private final String email;
    private final BorrowerType type;

    public Borrower(String id, String name, String email, BorrowerType type) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.email = email == null ? "" : email.trim();
        this.type = Objects.requireNonNull(type, "type");
    }

    public static Borrower register(String name, String email, BorrowerType type) {
        return new Borrower(Ids.next("BR"), name, email, type);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public BorrowerType getType() { return type; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("Borrower " + field + " must not be empty");
        }
        return value.trim();
    }

    @Override
    public String toString() { return id + " " + name + " (" + type + ")"; }
}
