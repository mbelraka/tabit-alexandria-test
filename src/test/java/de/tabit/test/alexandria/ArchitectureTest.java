package de.tabit.test.alexandria;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Codifies the layering of the Alexandria game so that violations fail the build:
 *
 * <pre>
 *   simulation (console UI)  --->  engine.api  <---  engine implementations (dummy, ...)
 * </pre>
 */
@AnalyzeClasses(packages = "de.tabit.test.alexandria", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule engineApiMustNotDependOnImplementations = classes()
            .that().resideInAPackage("..engine.api..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("..engine.api..", "java..");

    @ArchTest
    static final ArchRule engineMustNotDependOnSimulation = noClasses()
            .that().resideInAPackage("..engine..")
            .should().dependOnClassesThat()
            .resideInAPackage("..simulation..");

    @ArchTest
    static final ArchRule engineImplementationsAreOnlyAccessedViaApi = classes()
            .that().resideInAnyPackage("..engine.dummy..", "..engine.impl..")
            .should().onlyBeAccessed().byClassesThat()
            .resideInAnyPackage("..engine.dummy..", "..engine.impl..", "..simulation..");
}
