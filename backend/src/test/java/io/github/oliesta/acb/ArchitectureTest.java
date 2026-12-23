package io.github.oliesta.acb;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ArchitectureTest {

    private static final Set<String> FLOATING_POINT =
            Set.of("float", "double", "java.lang.Float", "java.lang.Double");

    private static final DescribedPredicate<JavaClass> FLOATING_POINT_TYPE =
            DescribedPredicate.describe("a floating-point type", type -> FLOATING_POINT.contains(type.getName()));

    @Test
    @DisplayName("STK-001: modules do not use each other's internal classes")
    void stk001ModuleBoundaries() {
        ApplicationModules.of(AcbApplication.class).verify();
    }

    @Test
    @DisplayName("STK-002: no floating-point fields or return values")
    void stk002NoFloatingPoint() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackagesOf(AcbApplication.class);
        noFields().should().haveRawType(FLOATING_POINT_TYPE).check(classes);
        noMethods().should().haveRawReturnType(FLOATING_POINT_TYPE).check(classes);
    }
}
