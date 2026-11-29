package com.marcel.medical_01.dto.doctor;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Set.of() does not allow null elements
import java.util.Set;

// HashSet allows null elements
import java.util.HashSet;

class DoctorRequestTest {

    @Test
    void shouldAcceptValidDoctorRequest() {

        DoctorRequest request =
                new DoctorRequest(10L, "123456", "SP", Set.of(1L));

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            var violations = validator.validate(request);

            assertTrue(violations.isEmpty());

            System.out.println(
                    "[DoctorRequestTest] Valid doctor request => "
                            + "CRM: " + request.crm()
                            + " | UF: " + request.crmUf()
            );
        }
    }

    @Test
    void shouldRejectBlankCrm() {

        // 1. Create a request with a blank CRM
        DoctorRequest request =
                new DoctorRequest(10L, "", "SP", Set.of(1L));

        // 2. Create the validator
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // 3. Validate the request
            var violations = validator.validate(request);

            // 4. Verify that validation failed
            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("crm")
                    ));

            // 5. Print validation messages
            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectLowercaseCrmUf() {

        // 1. Create a request with lowercase UF
        DoctorRequest request =
                new DoctorRequest(10L, "123456", "sp", Set.of(1L));

        // 2. Create the validator
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // 3. Validate the request
            var violations = validator.validate(request);

            // 4. Verify that crmUf was rejected
            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("crmUf")
                    ));

            // 5. Print validation messages
            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectCrmUfWithThreeLetters() {

        // 1. Create a request with three letters
        DoctorRequest request =
                new DoctorRequest(10L, "123456", "SPP", Set.of(1L));

        // 2. Create the validator
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // 3. Validate the request
            var violations = validator.validate(request);

            // 4. Verify that crmUf was rejected
            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("crmUf")
                    ));

            // 5. Print validation messages
            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectNullUserId() {

        // 1. Create a request without userId
        DoctorRequest request =
                new DoctorRequest(null, "123456", "SP", Set.of(1L));

        // 2. Create the validator
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // 3. Validate the request
            var violations = validator.validate(request);

            // 4. Verify that userId was rejected
            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("userId")
                    ));

            // 5. Print validation messages
            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectCrmLongerThan20Characters() {

        // 1. Create a request with 21 characters in CRM
        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456789012345678901",
                        "SP",
                        Set.of(1L)
                );

        // 2. Create the validator
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // 3. Validate the request
            var violations = validator.validate(request);

            // 4. Verify that CRM size was rejected
            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("crm")
                    ));

            // 5. Print validation messages
            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectEmptySpecialtyIds() {

        // ARRANGE

        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        Set.of()
                );

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // ACT

            var violations = validator.validate(request);

            // ASSERT

            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("specialtyIds")
                    ));

            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectNullSpecialtyIds() {

        // ARRANGE

        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        null
                );

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // ACT

            var violations = validator.validate(request);

            // ASSERT

            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().equals("specialtyIds")
                    ));

            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }

    @Test
    void shouldRejectNullElementInSpecialtyIds() {

        // ARRANGE

        Set<Long> specialtyIds = new HashSet<>();

        specialtyIds.add(1L);
        specialtyIds.add(null);

        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        specialtyIds
                );

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            // ACT

            var violations = validator.validate(request);

            // ASSERT

            assertTrue(violations.stream()
                    .anyMatch(violation ->
                            violation.getPropertyPath()
                                    .toString().startsWith("specialtyIds")
                    ));

            violations.forEach(violation ->
                    System.out.println(
                            "[DoctorRequestTest] Invalid field: "
                                    + violation.getPropertyPath()
                                    + " | Message: "
                                    + violation.getMessage()
                    )
            );
        }
    }
}
