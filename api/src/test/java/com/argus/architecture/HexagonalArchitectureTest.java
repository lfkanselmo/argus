package com.argus.architecture;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class HexagonalArchitectureTest {

    private static final JavaClasses CLASSES = new ClassFileImporter().importPackages("com.argus");

    @Test
    void elDominioNoDependeDeApplicationNiInfrastructure() {
        ArchRule rule = noClasses()
                .that()
                .resideInAPackage("com.argus.domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("com.argus.application..", "com.argus.infrastructure..");

        rule.check(CLASSES);
    }

    @Test
    void applicationNoDependeDeInfrastructure() {
        ArchRule rule = noClasses()
                .that()
                .resideInAPackage("com.argus.application..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("com.argus.infrastructure..");

        rule.check(CLASSES);
    }

    @Test
    void losPuertosSonInterfaces() {
        ArchRule rule = classes()
                .that()
                .resideInAPackage("com.argus.domain.port..")
                .should()
                .beInterfaces();

        rule.check(CLASSES);
    }
}
