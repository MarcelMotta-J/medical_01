package com.marcel.medical_01.controller;

import com.marcel.medical_01.dto.doctor.DoctorRequest;
import com.marcel.medical_01.dto.doctor.DoctorResponse;
import com.marcel.medical_01.model.Doctor;
import com.marcel.medical_01.model.User;
import com.marcel.medical_01.service.DoctorService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;

import com.marcel.medical_01.dto.doctor.DoctorUpdateRequest;

import java.util.Set;

import com.marcel.medical_01.model.Specialty;

import java.util.HashSet;


class DoctorControllerTest {

    @Test
    void shouldCreateDoctorAndReturnCreated() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Prepare test data
        DoctorRequest request =
                new DoctorRequest(10L, "123456", "SP", Set.of(1L));

        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");

        // 3. Configure the mock
        Mockito.when(doctorService.create(request))
                .thenReturn(doctor);

        // 4. Call the controller
        ResponseEntity<DoctorResponse> result =
                controller.create(request);

        // 5. Verify HTTP status and response
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(1L, result.getBody().id());
        assertEquals(10L, result.getBody().userId());
        assertEquals("Dr. Emmett Brown", result.getBody().name());
        assertEquals("123456", result.getBody().crm());
        assertEquals("SP", result.getBody().crmUf());

        Mockito.verify(doctorService).create(request);

        System.out.println(
                "[DoctorControllerTest] HTTP 201 => "
                        + result.getBody().name()
        );
    }

    @Test
    void shouldFindAllDoctors() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Create users
        User user1 = new User();
        user1.setId(10L);
        user1.setName("Dr. Emmett Brown");

        User user2 = new User();
        user2.setId(20L);
        user2.setName("Dr. Stephen Strange");

        // 3. Create doctors
        Doctor doctor1 = new Doctor();
        doctor1.setId(1L);
        doctor1.setUser(user1);
        doctor1.setCrm("123456");
        doctor1.setCrmUf("SP");

        Doctor doctor2 = new Doctor();
        doctor2.setId(2L);
        doctor2.setUser(user2);
        doctor2.setCrm("654321");
        doctor2.setCrmUf("RJ");

        // 4. Configure the mock
        Mockito.when(doctorService.findAll())
                .thenReturn(List.of(doctor1, doctor2));

        // 5. Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findAll();

        // 6. Verify HTTP status and response
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(2, result.getBody().size());

        assertEquals("Dr. Emmett Brown",
                result.getBody().get(0).name());

        assertEquals("Dr. Stephen Strange",
                result.getBody().get(1).name());

        Mockito.verify(doctorService).findAll();

        // 7. Print results
        result.getBody().forEach(doctor ->
                System.out.println(
                        "[DoctorControllerTest] Doctor => "
                                + doctor.name()
                                + " | CRM: "
                                + doctor.crm()
                                + "/" + doctor.crmUf()
                )
        );
    }

    @Test
    void shouldReturnEmptyListWhenNoDoctorsExist() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Configure an empty list
        Mockito.when(doctorService.findAll())
                .thenReturn(List.of());

        // 3. Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findAll();

        // 4. Verify HTTP status and empty list
        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertNotNull(result.getBody());

        assertTrue(result.getBody().isEmpty());

        // 5. Verify service interaction
        Mockito.verify(doctorService).findAll();

        System.out.println(
                "[DoctorControllerTest] HTTP 200 => Empty doctor list"
        );
    }

    @Test
    void shouldFindDoctorById() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // 3. Create a doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");

        // 4. Configure the mock
        Mockito.when(doctorService.findById(1L))
                .thenReturn(Optional.of(doctor));

        // 5. Call the controller
        ResponseEntity<DoctorResponse> result =
                controller.findById(1L);

        // 6. Verify HTTP status and response
        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertNotNull(result.getBody());

        assertEquals(1L, result.getBody().id());
        assertEquals(10L, result.getBody().userId());
        assertEquals("Dr. Emmett Brown", result.getBody().name());
        assertEquals("123456", result.getBody().crm());
        assertEquals("SP", result.getBody().crmUf());

        // 7. Verify service interaction
        Mockito.verify(doctorService).findById(1L);

        System.out.println(
                "[DoctorControllerTest] HTTP 200 => "
                        + result.getBody().name()
        );
    }

    @Test
    void shouldReturnNotFoundWhenDoctorDoesNotExist() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Configure doctor not found
        Mockito.when(doctorService.findById(99L))
                .thenReturn(Optional.empty());

        // 3. Call the controller
        ResponseEntity<DoctorResponse> result =
                controller.findById(99L);

        // 4. Verify HTTP 404
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());

        // 5. Verify empty response body
        assertNull(result.getBody());

        // 6. Verify service interaction
        Mockito.verify(doctorService).findById(99L);

        System.out.println(
                "[DoctorControllerTest] HTTP 404 => Doctor not found"
        );
    }

    @Test
    void shouldUpdateExistingDoctor() {

        // 1. Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        DoctorController controller =
                new DoctorController(doctorService);

        // 2. Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // 3. Prepare updated doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("987654");
        doctor.setCrmUf("RJ");

        // 4. Prepare update request
        DoctorUpdateRequest request =
                new DoctorUpdateRequest("987654", "RJ");

        // 5. Configure the mock
        Mockito.when(doctorService.update(1L, request))
                .thenReturn(doctor);

        // 6. Call the controller
        ResponseEntity<DoctorResponse> result =
                controller.update(1L, request);

        // 7. Verify HTTP status and response
        assertEquals(HttpStatus.OK, result.getStatusCode());

        assertNotNull(result.getBody());

        assertEquals(1L, result.getBody().id());
        assertEquals(10L, result.getBody().userId());
        assertEquals("Dr. Emmett Brown", result.getBody().name());
        assertEquals("987654", result.getBody().crm());
        assertEquals("RJ", result.getBody().crmUf());

        // 8. Verify service interaction
        Mockito.verify(doctorService, Mockito.times(1))
                .update(1L, request);

        System.out.println(
                "[DoctorControllerTest] HTTP 200 => "
                        + result.getBody().name()
                        + " | CRM: " + result.getBody().crm()
                        + " | UF: " + result.getBody().crmUf()
        );
    }

    @Test
    void shouldFindActiveDoctorsByName() {

        // ARRANGE

        // Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        // Create the controller
        DoctorController controller =
                new DoctorController(doctorService);

        // Create a user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // Create a specialty
        Specialty specialty = new Specialty();
        specialty.setId(1L);
        specialty.setName("Cardiologia");

        // Create an active doctor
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

        // Define the search term
        String name = "bRoWn";

        // Configure the mock
        Mockito.when(
                doctorService.findActiveDoctorsByName(name)
        ).thenReturn(List.of(doctor));

        // ACT

        // Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findActiveDoctorsByName(name);

        // ASSERT

        // Verify HTTP status
        assertEquals(HttpStatus.OK, result.getStatusCode());

        // Verify the response body
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());

        // Retrieve the converted doctor
        DoctorResponse response = result.getBody().get(0);

        // Verify the doctor data
        assertEquals(1L, response.id());
        assertEquals(10L, response.userId());
        assertEquals("Dr. Emmett Brown", response.name());
        assertEquals("123456", response.crm());
        assertEquals("SP", response.crmUf());
        assertTrue(response.active());

        // Verify the specialty data
        assertNotNull(response.specialties());
        assertEquals(1, response.specialties().size());
        assertEquals(1L, response.specialties().get(0).id());
        assertEquals(
                "Cardiologia",
                response.specialties().get(0).name()
        );

        // Verify service interaction
        Mockito.verify(doctorService)
                .findActiveDoctorsByName(name);

        // Print the search results
        System.out.println(
                "\n[DoctorControllerTest] Doctors found by name"
        );

        System.out.println("Search term: " + name);
        System.out.println("HTTP Status: " + result.getStatusCode());
        System.out.println("Total doctors: " + result.getBody().size());
        System.out.println("Doctor ID: " + response.id());
        System.out.println("Doctor name: " + response.name());
        System.out.println("CRM: " + response.crm());
        System.out.println("CRM UF: " + response.crmUf());
        System.out.println("Active: " + response.active());

        response.specialties().forEach(item -> {
            System.out.println(
                    "Specialty ID: " + item.id()
                            + " | Name: " + item.name()
            );
        });
    }

    @Test
    void shouldReturnEmptyListWhenDoctorNameDoesNotMatch() {

        // ARRANGE

        // Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        // Create the controller
        DoctorController controller =
                new DoctorController(doctorService);

        // Define a search term with no matching doctors
        String name = "McFly";

        // Configure the mock to return an empty list
        Mockito.when(
                doctorService.findActiveDoctorsByName(name)
        ).thenReturn(List.of());

        // ACT

        // Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findActiveDoctorsByName(name);

        // ASSERT

        // Verify HTTP status
        assertEquals(HttpStatus.OK, result.getStatusCode());

        // Verify that the response body is not null
        assertNotNull(result.getBody());

        // Verify that the doctor list is empty
        assertTrue(result.getBody().isEmpty());

        assertEquals(0, result.getBody().size());

        // Verify service interaction
        Mockito.verify(doctorService)
                .findActiveDoctorsByName(name);

        // Print the search results
        System.out.println(
                "\n[DoctorControllerTest] No doctors found by name"
        );

        System.out.println("Search term: " + name);

        System.out.println(
                "HTTP Status: " + result.getStatusCode()
        );

        System.out.println(
                "Total doctors: " + result.getBody().size()
        );

        System.out.println(
                "Empty list: " + result.getBody().isEmpty()
        );

        System.out.println(
                "Doctors: " + result.getBody()
        );
    }

    @Test
    void shouldFindActiveDoctorsBySpecialty() {

        // ARRANGE

        // Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        // Create the controller
        DoctorController controller =
                new DoctorController(doctorService);

        // Create the first specialty
        Specialty cardiology = new Specialty();
        cardiology.setId(1L);
        cardiology.setName("Cardiologia");

        // Create the second specialty
        Specialty neurology = new Specialty();
        neurology.setId(2L);
        neurology.setName("Neurologia");

        // Create the first user
        User user1 = new User();
        user1.setId(10L);
        user1.setName("Dr. Emmett Brown");

        // Create the second user
        User user2 = new User();
        user2.setId(20L);
        user2.setName("Dr. Stephen Strange");

        // Create the first active doctor
        Doctor doctor1 = new Doctor();
        doctor1.setId(1L);
        doctor1.setUser(user1);
        doctor1.setCrm("123456");
        doctor1.setCrmUf("SP");
        doctor1.setActive(true);

        // Associate cardiology with the first doctor
        doctor1.setSpecialties(
                new HashSet<>(Set.of(cardiology))
        );

        // Create the second active doctor
        Doctor doctor2 = new Doctor();
        doctor2.setId(2L);
        doctor2.setUser(user2);
        doctor2.setCrm("654321");
        doctor2.setCrmUf("RJ");
        doctor2.setActive(true);

        // Associate both specialties with the second doctor
        doctor2.setSpecialties(
                new HashSet<>(Set.of(cardiology, neurology))
        );

        // Define the specialty ID used in the search
        Long specialtyId = 1L;

        // Configure the mock
        Mockito.when(
                doctorService.findActiveDoctorsBySpecialty(specialtyId)
        ).thenReturn(List.of(doctor1, doctor2));

        // ACT

        // Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findActiveDoctorsBySpecialty(specialtyId);

        // ASSERT

        // Verify HTTP status
        assertEquals(HttpStatus.OK, result.getStatusCode());

        // Verify the response body
        assertNotNull(result.getBody());
        assertEquals(2, result.getBody().size());

        // Retrieve the converted doctors
        DoctorResponse response1 = result.getBody().get(0);
        DoctorResponse response2 = result.getBody().get(1);

        // Verify the first doctor
        assertEquals(1L, response1.id());
        assertEquals(10L, response1.userId());
        assertEquals("Dr. Emmett Brown", response1.name());
        assertEquals("123456", response1.crm());
        assertEquals("SP", response1.crmUf());
        assertTrue(response1.active());

        // Verify the second doctor
        assertEquals(2L, response2.id());
        assertEquals(20L, response2.userId());
        assertEquals("Dr. Stephen Strange", response2.name());
        assertEquals("654321", response2.crm());
        assertEquals("RJ", response2.crmUf());
        assertTrue(response2.active());

        // Verify the first doctor's specialties
        assertNotNull(response1.specialties());
        assertEquals(1, response1.specialties().size());

        assertTrue(
                response1.specialties().stream()
                        .anyMatch(item ->
                                item.id().equals(1L)
                                        && item.name().equals("Cardiologia"))
        );

        // Verify the second doctor's specialties
        assertNotNull(response2.specialties());
        assertEquals(2, response2.specialties().size());

        assertTrue(
                response2.specialties().stream()
                        .anyMatch(item ->
                                item.id().equals(1L)
                                        && item.name().equals("Cardiologia"))
        );

        assertTrue(
                response2.specialties().stream()
                        .anyMatch(item ->
                                item.id().equals(2L)
                                        && item.name().equals("Neurologia"))
        );

        // Verify service interaction
        Mockito.verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);

        // Print the search results
        System.out.println(
                "\n[DoctorControllerTest] Doctors found by specialty"
        );

        System.out.println("Search specialty ID: " + specialtyId);

        System.out.println(
                "HTTP Status: " + result.getStatusCode()
        );

        System.out.println(
                "Total doctors: " + result.getBody().size()
        );

        result.getBody().forEach(response -> {

            System.out.println("\nDoctor ID: " + response.id());
            System.out.println("Doctor name: " + response.name());
            System.out.println("CRM: " + response.crm());
            System.out.println("CRM UF: " + response.crmUf());
            System.out.println("Active: " + response.active());

            System.out.println(
                    "Total specialties: " + response.specialties().size()
            );

            response.specialties().forEach(item -> {
                System.out.println(
                        "Specialty ID: " + item.id()
                                + " | Name: " + item.name()
                );
            });
        });
    }

    @Test
    void shouldReturnEmptyListWhenSpecialtyHasNoActiveDoctors() {

        // ARRANGE

        // Mock the service
        DoctorService doctorService =
                Mockito.mock(DoctorService.class);

        // Create the controller
        DoctorController controller =
                new DoctorController(doctorService);

        // Define a specialty ID with no active doctors
        Long specialtyId = 3L;

        // Configure the mock to return an empty list
        Mockito.when(
                doctorService.findActiveDoctorsBySpecialty(specialtyId)
        ).thenReturn(List.of());

        // ACT

        // Call the controller
        ResponseEntity<List<DoctorResponse>> result =
                controller.findActiveDoctorsBySpecialty(specialtyId);

        // ASSERT

        // Verify HTTP status
        assertEquals(HttpStatus.OK, result.getStatusCode());

        // Verify that the response body is not null
        assertNotNull(result.getBody());

        // Verify that the doctor list is empty
        assertTrue(result.getBody().isEmpty());

        assertEquals(0, result.getBody().size());

        // Verify service interaction
        Mockito.verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);

        // Print the search results
        System.out.println(
                "\n[DoctorControllerTest] No doctors found by specialty"
        );

        System.out.println(
                "Search specialty ID: " + specialtyId
        );

        System.out.println(
                "HTTP Status: " + result.getStatusCode()
        );

        System.out.println(
                "Total doctors: " + result.getBody().size()
        );

        System.out.println(
                "Empty list: " + result.getBody().isEmpty()
        );

        System.out.println(
                "Doctors: " + result.getBody()
        );
    }
}
