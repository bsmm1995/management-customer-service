package com.managementcustomerservice.shared.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTest {
    @Test
    void escapesWildcardCharacters() {
        assertEquals("%a!%!_!!b%", new Search(0, 10, " a%_!b  ").pattern());
        assertEquals("%%", new Search(0, 10, null).pattern());
    }
}
