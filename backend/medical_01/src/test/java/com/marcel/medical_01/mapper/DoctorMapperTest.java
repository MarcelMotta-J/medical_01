package com.marcel.medical_01.mapper;

import com.marcel.medical_01.dto.doctor.DoctorResponse;
import com.marcel.medical_01.model.Doctor;
import com.marcel.medical_01.model.User;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.marcel.medical_01.model.Specialty;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorMapperTest {

    @Test
    void shouldConvertDoctorToDoctorResponse() {

        // 1. Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // 2. Create a doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");

        // 3. Convert Entity to DTO
        DoctorResponse response = DoctorMapper.toResponse(doctor);

        // 4. Verify converted data
        assertEquals(1L, response.id());
        assertEquals(10L, response.userId());
        assertEquals("Dr. Emmett Brown", response.name());
        assertEquals("123456", response.crm());
        assertEquals("SP", response.crmUf());

        // 5. Print result
        System.out.println(
                "[DoctorMapperTest] Doctor converted => "
                        + response.name()
                        + " | CRM: " + response.crm()
                        + "/" + response.crmUf()
        );
    }

    @Test
    void shouldConvertDoctorWithSpecialtyToDoctorResponse() {

        // ARRANGE

        // Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // Create a specialty
        Specialty specialty = new Specialty();
        specialty.setId(1L);
        specialty.setName("Cardiologia");

        // Create a doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        // Associate the specialty with the doctor
        doctor.setSpecialties(
                new HashSet<>(Set.of(specialty))
        );

        // ACT

        // Convert the doctor entity to a response DTO
        DoctorResponse response = DoctorMapper.toResponse(doctor);

        // ASSERT

        // Verify the converted doctor data
        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(10L, response.userId());
        assertEquals("Dr. Emmett Brown", response.name());
        assertEquals("123456", response.crm());
        assertEquals("SP", response.crmUf());
        assertTrue(response.active());

        // Verify the converted specialty data
        assertNotNull(response.specialties());
        assertEquals(1, response.specialties().size());
        assertEquals(1L, response.specialties().get(0).id());
        assertEquals("Cardiologia",
                response.specialties().get(0).name());

        // Print the converted data
        System.out.println(
                "\n[DoctorMapperTest] Doctor with specialty converted"
        );

        System.out.println("Doctor ID: " + response.id());
        System.out.println("Doctor name: " + response.name());
        System.out.println("CRM: " + response.crm());
        System.out.println("CRM UF: " + response.crmUf());
        System.out.println("Active: " + response.active());

        System.out.println(
                "Total specialties: " + response.specialties().size()
        );

        response.specialties().forEach(item -> {
            System.out.println("Specialty ID: " + item.id());
            System.out.println("Specialty name: " + item.name());
        });
    }

    @Test
    void shouldConvertDoctorWithMultipleSpecialtiesToDoctorResponse() {

        // ARRANGE

        // Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // Create the first specialty
        Specialty cardiology = new Specialty();
        cardiology.setId(1L);
        cardiology.setName("Cardiologia");

        // Create the second specialty
        Specialty neurology = new Specialty();
        neurology.setId(2L);
        neurology.setName("Neurologia");

        // Create a doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        // Associate both specialties with the doctor
        doctor.setSpecialties(
                new HashSet<>(Set.of(cardiology, neurology))
        );

        // ACT

        // Convert the doctor entity to a response DTO
        DoctorResponse response = DoctorMapper.toResponse(doctor);

        // ASSERT

        // Verify the number of converted specialties
        assertNotNull(response);
        assertNotNull(response.specialties());
        assertEquals(2, response.specialties().size());

        // Verify that cardiology was correctly converted
        assertTrue(
                response.specialties().stream()
                        .anyMatch(item ->
                                item.id().equals(1L)
                                        && item.name().equals("Cardiologia"))
        );

        // Verify that neurology was correctly converted
        assertTrue(
                response.specialties().stream()
                        .anyMatch(item ->
                                item.id().equals(2L)
                                        && item.name().equals("Neurologia"))
        );

        // Print the converted data
        System.out.println(
                "\n[DoctorMapperTest] Doctor with multiple specialties converted"
        );

        System.out.println("Doctor name: " + response.name());

        System.out.println(
                "Total specialties: " + response.specialties().size()
        );

        response.specialties().forEach(item -> {
            System.out.println(
                    "Specialty ID: " + item.id()
                            + " | Name: " + item.name()
            );
        });
    }

    @Test
    void shouldConvertDoctorWithoutSpecialtiesToDoctorResponse() {

        // ARRANGE

        // Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // Create a doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        // Assign an empty set of specialties
        doctor.setSpecialties(new HashSet<>());

        // ACT

        // Convert the doctor entity to a response DTO
        DoctorResponse response = DoctorMapper.toResponse(doctor);

        // ASSERT

        // Verify that the response is not null
        assertNotNull(response);

        // Verify that the specialty list is not null
        assertNotNull(response.specialties());

        // Verify that the specialty list is empty
        assertTrue(response.specialties().isEmpty());
        assertEquals(0, response.specialties().size());

        // Print the converted data
        System.out.println(
                "\n[DoctorMapperTest] Doctor without specialties converted"
        );

        System.out.println("Doctor name: " + response.name());

        System.out.println(
                "Total specialties: " + response.specialties().size()
        );

        System.out.println(
                "Empty list: " + response.specialties().isEmpty()
        );

        System.out.println(
                "Specialties: " + response.specialties()
        );
    }
}
