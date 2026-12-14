package com.querybuilder;

import com.querybuilder.core.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IdentifierTest {

    @Test
    void unsafeNamesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new InsertQueryBuilder().into("users; DROP TABLE users"));
        assertThrows(IllegalArgumentException.class,
                () -> new UpdateQueryBuilder().set("name = 'x', age", 1));
        assertThrows(IllegalArgumentException.class,
                () -> new SelectQueryBuilder().orderBy("name; --", "ASC"));
    }
}