package com.querybuilder.core;

import java.util.regex.Pattern;

final class Identifiers {
    // name or alias.name
    private static final Pattern VALID =
            Pattern.compile("[A-Za-z_]\\w*(\\.[A-Za-z_]\\w*)?");

    static String require(String name) {
        if (name == null || !VALID.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid identifier: " + name);
        }
        return name;
    }
}