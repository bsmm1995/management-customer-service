package com.managementcustomerservice;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {
    private static final String ROOT = "com.managementcustomerservice";
    private static final JavaClasses TYPES = new ClassFileImporter()
        .withImportOption(new ImportOption.DoNotIncludeTests()).importPackages(ROOT);

    @Test
    void domainIsIndependent() {
        classes().that().resideInAPackage("..domain..").should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "lombok..", "..domain..").check(TYPES);
    }

    @Test
    void applicationDependsOnPortsInsteadOfInfrastructure() {
        noClasses().that().resideInAPackage("..application..").should().dependOnClassesThat()
            .resideInAnyPackage("..adapter..", "..configuration..", "contract..", "jakarta..",
                "org.springframework.web..", "org.springframework.http..", "org.springframework.jdbc..",
                "org.springframework.mail..", "org.springframework.security..").check(TYPES);
    }

    @Test
    void portsAreInterfacesImplementedByOutboundAdapters() {
        classes().that().resideInAPackage("..application.port..").and().areTopLevelClasses()
            .should().beInterfaces().check(TYPES);
        noClasses().that().resideInAPackage("..adapter.inbound..").should().dependOnClassesThat()
            .resideInAnyPackage("..adapter.outbound..", "..application.port..").check(TYPES);
    }

    @ParameterizedTest
    @ValueSource(strings = {"identity", "customer", "queue", "billing"})
    void adaptersArePrivateToTheirModule(String module) {
        noClasses().that().resideOutsideOfPackages(ROOT + "." + module + "..", ROOT + ".configuration..")
            .should().dependOnClassesThat().resideInAPackage(ROOT + "." + module + ".adapter..").check(TYPES);
    }
}
