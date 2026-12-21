package com.managementcustomerservice;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

class ArchitectureTest {
    @Test
    void coreDependenciesPointInwards() {
        String root = ManagementCustomerServiceApplication.class.getPackageName();
        var types = new ClassFileImporter().importPackages(root);
        String domain = root + ".domain..";
        String application = root + ".application..";
        classes().that().resideInAPackage(domain).should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", domain).allowEmptyShould(true).check(types);
        classes().that().resideInAPackage(application).should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", domain, application).allowEmptyShould(true).check(types);
    }
}
