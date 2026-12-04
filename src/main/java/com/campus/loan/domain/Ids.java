package com.campus.loan.domain;

import java.util.UUID;

/** Generates short, console-friendly identifiers such as EQ-1A2B3C. */
public final class Ids {
    private Ids() { }

    public static String next(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
}
