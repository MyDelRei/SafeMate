package com.aub.smd;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Tests the module boundaries (CLAUDE.md §4 rule 5): a module may use another module only through the folders
 * that module exposes ({@code @NamedInterface}), and only if it lists them in {@code allowedDependencies}.
 */
class ModularityTests {

    @Test
    void verifiesModuleStructure() {
        ApplicationModules.of(SmdApplication.class).verify();
    }
}
