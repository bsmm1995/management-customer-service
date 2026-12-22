package com.managementcustomerservice;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@AnalyzeClasses(packages = "com.managementcustomerservice", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
    private static final String ROOT = "com.managementcustomerservice.";
    private static final String DOMAIN = "..domain..";
    private static final String APPLICATION = "..application..";
    private static final String INFRASTRUCTURE = "..infrastructure..";
    private static final String PERSISTENCE = "..infrastructure.adapter.out.persistence.";

    @ArchTest
    static final ArchRule layersPointInwards = layeredArchitecture().consideringOnlyDependenciesInLayers()
        .layer("Domain").definedBy(DOMAIN).layer("Application").definedBy(APPLICATION)
        .layer("Infrastructure").definedBy(INFRASTRUCTURE)
        .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
        .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure");

    @ArchTest
    static final ArchRule domainIsPlainJava = classes().that().resideInAPackage(DOMAIN).should().onlyDependOnClassesThat()
        .resideInAnyPackage("java..", "lombok..", DOMAIN);

    @ArchTest
    static final ArchRule applicationIgnoresTechnology = classes().that().resideInAPackage(APPLICATION).should()
        .onlyDependOnClassesThat().resideInAnyPackage("java..", "lombok..", DOMAIN, APPLICATION,
            "org.springframework.stereotype..", "org.springframework.transaction.annotation..");

    @ArchTest
    static final ArchRule portsAreInterfaces = classes().that().resideInAPackage("..application.port..")
        .should().beInterfaces();

    @ArchTest
    static final ArchRule servicesAreHiddenBehindPorts = classes().that().resideInAPackage("..application.service..")
        .should().notBePublic();

    @ArchTest
    static final ArchRule controllersImplementTheContract = classes().that().areAnnotatedWith(RestController.class)
        .and().areNotAssignableTo(ErrorController.class)
        .should().resideInAPackage("..infrastructure.adapter.in.rest.controller").andShould().notBePublic()
        .andShould().dependOnClassesThat().resideInAPackage("..generated.api..");

    @ArchTest
    static final ArchRule inboundAdaptersOnlyUseInboundPorts = noClasses().that()
        .resideInAPackage("..infrastructure.adapter.in..").should().dependOnClassesThat()
        .resideInAnyPackage("..infrastructure.adapter.out..", "..application.port.out..", "..application.service..");

    @ArchTest
    static final ArchRule entitiesHaveTheirPackage = classes().that().areAnnotatedWith(Entity.class)
        .should().resideInAPackage(PERSISTENCE + "entity");

    @ArchTest
    static final ArchRule identifiersAreUuids = fields().that().areAnnotatedWith(Id.class).should().haveRawType(UUID.class);

    @ArchTest
    static final ArchRule repositoriesHaveTheirPackage = classes().that().areAssignableTo(JpaRepository.class)
        .should().resideInAPackage(PERSISTENCE + "repository");

    @ArchTest
    static final ArchRule mappersHaveTheirPackage = classes().that().areInterfaces().and().haveSimpleNameEndingWith("Mapper")
        .should().resideInAnyPackage("..infrastructure.adapter.in.rest.mapper", PERSISTENCE + "mapper");

    @ArchTest
    static final ArchRule outboundPortsAreImplementedByHiddenAdapters = classes().that()
        .implement(resideInAPackage("..application.port.out..")).should().resideInAPackage("..infrastructure.adapter.out..")
        .andShould().notBePublic();

    @ArchTest
    static final ArchRule persistenceDetailsStayInside = noClasses().that()
        .resideOutsideOfPackage("..infrastructure.adapter.out.persistence..").should().dependOnClassesThat()
        .resideInAnyPackage(PERSISTENCE + "entity", PERSISTENCE + "repository", PERSISTENCE + "mapper");

    @ArchTest
    static final ArchRule mappersAndEntitiesIgnoreRepositories = noClasses().that()
        .resideInAnyPackage(PERSISTENCE + "entity", PERSISTENCE + "mapper").should().dependOnClassesThat()
        .resideInAnyPackage(PERSISTENCE + "repository", PERSISTENCE + "adapter");

    @ArchTest
    static final ArchRule modulesHaveNoCycles = slices().matching(ROOT + "(*)..").should().beFreeOfCycles();

    @ArchTest
    static void modulesKeepTheirInfrastructurePrivate(JavaClasses types) {
        for (String module : List.of("identity", "customer", "queue", "billing", "reporting")) {
            noClasses().that().resideOutsideOfPackage(ROOT + module + "..").should().dependOnClassesThat()
                .resideInAnyPackage(ROOT + module + ".infrastructure..", ROOT + module + ".application.service..")
                .check(types);
        }
    }
}
