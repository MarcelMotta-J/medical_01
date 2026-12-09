package com.marcel.medical_01.controller;

import com.marcel.medical_01.dto.doctor.DoctorUpdateRequest;
import org.junit.jupiter.api.Test;

import com.marcel.medical_01.service.DoctorService;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.marcel.medical_01.model.Doctor;
import com.marcel.medical_01.model.User;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.marcel.medical_01.exception.GlobalExceptionHandler;

import com.marcel.medical_01.exception.DoctorNotFoundException;

import static org.mockito.Mockito.doThrow;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.marcel.medical_01.model.Specialty;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.hamcrest.Matchers.containsInAnyOrder;

import com.marcel.medical_01.exception.BusinessValidationException;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;


class DoctorControllerWebTest {

    @Test
    void shouldUpdateDoctorAndReturnOk() throws Exception {

        DoctorService doctorService = mock(DoctorService.class);

        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("987654");
        doctor.setCrmUf("RJ");

        when(doctorService.update(
                eq(1L),
                any(DoctorUpdateRequest.class)
        )).thenReturn(doctor);

        DoctorController doctorController = new DoctorController(doctorService);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        mockMvc.perform(
                        put("/api/doctors/{id}", 1L)
                                .contentType("application/json")
                                .content("""
                                        {
                                            "crm": "987654",
                                            "crmUf": "RJ"
                                        }
                                        """)
                ).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.name").value("Dr. Emmett Brown"))
                .andExpect(jsonPath("$.crm").value("987654"))
                .andExpect(jsonPath("$.crmUf").value("RJ"))
                .andExpect(jsonPath("$.active").value(true))
                .andDo(result -> {

                    System.out.println("[DoctorControllerWebTest] HTTP status: "
                            + result.getResponse().getStatus());

                    System.out.println("[DoctorControllerWebTest] Response: "
                            + result.getResponse().getContentAsString());

                });
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingDoctorWithInvalidData()
            throws Exception {

        DoctorService doctorService = mock(DoctorService.class);

        DoctorController doctorController = new DoctorController(doctorService);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(
                        put("/api/doctors/{id}", 1L)
                                .contentType("application/json")
                                .content("""
                                        {
                                            "crm": "",
                                            "crmUf": "rj"
                                        }
                                        """)
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.crm").value("must not be blank"))
                .andExpect(jsonPath("$.errors.crmUf").value("must match \"[A-Z]{2}\""))
                .andDo(result -> {

                    System.out.println("[DoctorControllerWebTest] Invalid data - HTTP status: "
                            + result.getResponse().getStatus());

                    System.out.println("[DoctorControllerWebTest] Validation errors: "
                            + result.getResponse().getContentAsString());

                });

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldDeactivateDoctorAndReturnNoContent() throws Exception {

        DoctorService doctorService = mock(DoctorService.class);

        DoctorController doctorController =
                new DoctorController(doctorService);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        mockMvc.perform(
                        patch("/api/doctors/{id}/deactivate", 1L)
                )
                .andExpect(status().isNoContent());

        verify(doctorService).deactivate(1L);
    }

    @Test
    void shouldReturnNotFoundWhenDeactivatingNonExistingDoctor()
            throws Exception {

        Long doctorId = 999L;

        DoctorService doctorService = mock(DoctorService.class);

        DoctorController doctorController =
                new DoctorController(doctorService);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        doThrow(new DoctorNotFoundException())
                .when(doctorService)
                .deactivate(doctorId);

        mockMvc.perform(
                        patch("/api/doctors/{id}/deactivate", doctorId)
                )
                .andExpect(status().isNotFound());

        verify(doctorService).deactivate(doctorId);
    }

    @Test
    void shouldReturnInactiveDoctorInJson() throws Exception {

        Long doctorId = 1L;

        DoctorService doctorService = mock(DoctorService.class);

        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setUser(user);
        doctor.setCrm("987654");
        doctor.setCrmUf("RJ");

        doctor.setActive(false);

        when(doctorService.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new DoctorController(doctorService))
                .build();

        mockMvc.perform(
                        get("/api/doctors/{id}", doctorId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        verify(doctorService).findById(doctorId);
    }

    @Test
    void shouldActivateDoctorAndReturnNoContent() throws Exception {

        Long doctorId = 1L;

        DoctorService doctorService =
                mock(DoctorService.class);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new DoctorController(doctorService))
                .build();

        mockMvc.perform(
                        patch("/api/doctors/{id}/activate", doctorId)
                )
                .andExpect(status().isNoContent());

        verify(doctorService).activate(doctorId);
    }

    @Test
    void shouldReturnNotFoundWhenActivatingNonExistingDoctor() throws Exception {

        Long doctorId = 999L;

        DoctorService doctorService =
                mock(DoctorService.class);

        doThrow(new DoctorNotFoundException())
                .when(doctorService)
                .activate(doctorId);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new DoctorController(doctorService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(
                        patch("/api/doctors/{id}/activate", doctorId)
                )
                .andExpect(status().isNotFound());

        verify(doctorService).activate(doctorId);
    }

    @Test
    void shouldFindActiveDoctorsByNameAndReturnOk() throws Exception {

        // ARRANGE

        // Mock the service
        DoctorService doctorService = mock(DoctorService.class);

        // Create the specialty
        Specialty specialty = new Specialty();
        specialty.setId(1L);
        specialty.setName("Cardiologia");

        // Create the user
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Emmett Brown");

        // Create the active doctor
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
        when(doctorService.findActiveDoctorsByName(name))
                .thenReturn(List.of(doctor));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(
                        get("/api/doctors/search")
                                .param("name", name)
                )

                // ASSERT

                // Verify HTTP status
                .andExpect(status().isOk())

                // Verify the number of doctors
                .andExpect(jsonPath("$.length()").value(1))

                // Verify doctor data
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].userId").value(10))
                .andExpect(jsonPath("$[0].name")
                        .value("Dr. Emmett Brown"))
                .andExpect(jsonPath("$[0].crm").value("123456"))
                .andExpect(jsonPath("$[0].crmUf").value("SP"))
                .andExpect(jsonPath("$[0].active").value(true))

                // Verify specialty data
                .andExpect(jsonPath("$[0].specialties.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].specialties[0].id")
                        .value(1))
                .andExpect(jsonPath("$[0].specialties[0].name")
                        .value("Cardiologia"))

                // Print the HTTP response
                .andDo(result -> {

                    System.out.println(
                            "\n[DoctorControllerWebTest] Doctors found by name"
                    );

                    System.out.println("Search term: " + name);

                    System.out.println("HTTP Status: "
                            + result.getResponse().getStatus());

                    System.out.println("Response: "
                            + result.getResponse().getContentAsString());
                });

        // Verify service interaction
        verify(doctorService).findActiveDoctorsByName(name);
    }

    @Test
    void shouldReturnEmptyListWhenDoctorNameDoesNotMatch()
            throws Exception {

        // ARRANGE

        // Mock the service
        DoctorService doctorService = mock(DoctorService.class);

        // Define a search term with no matching doctors
        String name = "McFly";

        // Configure the mock to return an empty list
        when(doctorService.findActiveDoctorsByName(name))
                .thenReturn(List.of());

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(
                        get("/api/doctors/search")
                                .param("name", name)
                )

                // ASSERT

                // Verify HTTP status
                .andExpect(status().isOk())

                // Verify that the JSON response is an array
                .andExpect(jsonPath("$").isArray())

                // Verify that the array is empty
                .andExpect(jsonPath("$").isEmpty())

                // Verify the number of doctors
                .andExpect(jsonPath("$.length()").value(0))

                // Print the HTTP response
                .andDo(result -> {

                    System.out.println(
                            "\n[DoctorControllerWebTest] No doctors found by name"
                    );

                    System.out.println("Search term: " + name);

                    System.out.println("HTTP Status: "
                            + result.getResponse().getStatus());

                    System.out.println("Response: "
                            + result.getResponse().getContentAsString());
                });

        // Verify service interaction
        verify(doctorService).findActiveDoctorsByName(name);
    }

    @Test
    void shouldFindActiveDoctorsBySpecialtyAndReturnOk()
            throws Exception {

        // ARRANGE

        // Mock the service
        DoctorService doctorService = mock(DoctorService.class);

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
        when(doctorService.findActiveDoctorsBySpecialty(specialtyId))
                .thenReturn(List.of(doctor1, doctor2));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(
                        get("/api/doctors/search")
                                .param("specialtyId", specialtyId.toString())
                )

                // ASSERT

                // Verify HTTP status
                .andExpect(status().isOk())

                // Verify the number of doctors
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))

                // Verify the first doctor
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].userId").value(10))
                .andExpect(jsonPath("$[0].name")
                        .value("Dr. Emmett Brown"))
                .andExpect(jsonPath("$[0].crm").value("123456"))
                .andExpect(jsonPath("$[0].crmUf").value("SP"))
                .andExpect(jsonPath("$[0].active").value(true))

                // Verify the first doctor's specialty
                .andExpect(jsonPath("$[0].specialties.length()")
                        .value(1))
                .andExpect(jsonPath("$[0].specialties[0].id")
                        .value(1))
                .andExpect(jsonPath("$[0].specialties[0].name")
                        .value("Cardiologia"))

                // Verify the second doctor
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].userId").value(20))
                .andExpect(jsonPath("$[1].name")
                        .value("Dr. Stephen Strange"))
                .andExpect(jsonPath("$[1].crm").value("654321"))
                .andExpect(jsonPath("$[1].crmUf").value("RJ"))
                .andExpect(jsonPath("$[1].active").value(true))

                // Verify the number of specialties
                .andExpect(jsonPath("$[1].specialties.length()")
                        .value(2))

                // Verify specialty IDs regardless of order
                .andExpect(jsonPath("$[1].specialties[*].id")
                        .value(containsInAnyOrder(1, 2)))

                // Verify specialty names regardless of order
                .andExpect(jsonPath("$[1].specialties[*].name")
                        .value(containsInAnyOrder(
                                "Cardiologia", "Neurologia"
                        )))

                // Verify the association between IDs and names
                .andExpect(jsonPath(
                        "$[1].specialties[?(@.id == 1)].name"
                ).value(containsInAnyOrder("Cardiologia")))

                .andExpect(jsonPath(
                        "$[1].specialties[?(@.id == 2)].name"
                ).value(containsInAnyOrder("Neurologia")))

                // Print the HTTP response
                .andDo(result -> {

                    System.out.println(
                            "\n[DoctorControllerWebTest] Doctors found by specialty"
                    );

                    System.out.println(
                            "Search specialty ID: " + specialtyId
                    );

                    System.out.println("HTTP Status: "
                            + result.getResponse().getStatus());

                    System.out.println("Response: "
                            + result.getResponse().getContentAsString());
                });

        // Verify service interaction
        verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);
    }

    @Test
    void shouldReturnEmptyListWhenSpecialtyHasNoActiveDoctors()
            throws Exception {

        // ARRANGE

        // Mock the service
        DoctorService doctorService = mock(DoctorService.class);

        // Define a specialty ID with no active doctors
        Long specialtyId = 3L;

        // Configure the mock to return an empty list
        when(doctorService.findActiveDoctorsBySpecialty(specialtyId))
                .thenReturn(List.of());

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(
                        get("/api/doctors/search")
                                .param("specialtyId", specialtyId.toString())
                )

                // ASSERT

                // Verify HTTP status
                .andExpect(status().isOk())

                // Verify that the JSON response is an array
                .andExpect(jsonPath("$").isArray())

                // Verify that the array is empty
                .andExpect(jsonPath("$").isEmpty())

                // Verify the number of doctors
                .andExpect(jsonPath("$.length()").value(0))

                // Print the HTTP response
                .andDo(result -> {

                    System.out.println(
                            "\n[DoctorControllerWebTest] No doctors found by specialty"
                    );

                    System.out.println(
                            "Search specialty ID: " + specialtyId
                    );

                    System.out.println("HTTP Status: "
                            + result.getResponse().getStatus());

                    System.out.println("Response: "
                            + result.getResponse().getContentAsString());
                });

        // Verify service interaction
        verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);
    }

    @Test
    void shouldReturnBadRequestWhenDoctorNameIsEmpty()
            throws Exception {

        // ARRANGE

        // Mock the service
        DoctorService doctorService = mock(DoctorService.class);

        // Define an invalid empty name
        String name = "";

        // Define the expected error message
        String errorMessage =
                "Doctor name must not be null or blank.";

        // Configure the mock to throw an exception
        when(doctorService.findActiveDoctorsByName(name))
                .thenThrow(new BusinessValidationException(errorMessage));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request with an empty name
        mockMvc.perform(
                        get("/api/doctors/search")
                                .param("name", name)
                )

                // ASSERT

                // Verify HTTP status
                .andExpect(status().isBadRequest())

                // Verify the error message
                .andExpect(jsonPath("$.message")
                        .value(errorMessage))

                // Print the HTTP response
                .andDo(result -> {

                    System.out.println(
                            "\n[DoctorControllerWebTest] Invalid doctor name"
                    );

                    System.out.println(
                            "Search term: [" + name + "]"
                    );

                    System.out.println("HTTP Status: "
                            + result.getResponse().getStatus());

                    System.out.println("Response: "
                            + result.getResponse().getContentAsString());
                });

        // Verify service interaction
        verify(doctorService).findActiveDoctorsByName(name);
    }

    @Test
    void shouldReturnBadRequestWhenDoctorNameIsBlank() throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define a search term containing only whitespace
        String name = "   ";

        // Define the expected validation message
        String errorMessage =
                "Doctor name must not be null or blank.";

        // Simulate a business validation exception
        when(doctorService.findActiveDoctorsByName(name))
                .thenThrow(new BusinessValidationException(errorMessage));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(get("/api/doctors/search")
                        .param("name", name))

                // ASSERT

                // Verify the HTTP status and validation message
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] Blank doctor name");
                    System.out.println("Search term: [" + name + "]");
                    System.out.println("Length: " + name.length());
                    System.out.println("isEmpty: " + name.isEmpty());
                    System.out.println("isBlank: " + name.isBlank());
                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());
                    System.out.println("Response: " +
                            result.getResponse().getContentAsString());
                });

        // Verify the service interaction
        verify(doctorService).findActiveDoctorsByName(name);
    }

    @Test
    void shouldReturnBadRequestWhenSpecialtyIdIsZero() throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define an invalid specialty ID
        Long specialtyId = 0L;

        // Define the expected validation message
        String errorMessage =
                "Specialty ID must not be null or less than 1.";

        // Simulate a business validation exception
        when(doctorService.findActiveDoctorsBySpecialty(specialtyId))
                .thenThrow(new BusinessValidationException(errorMessage));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(get("/api/doctors/search")
                        .param("specialtyId", specialtyId.toString()))

                // ASSERT

                // Verify the HTTP status and validation message
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] Zero specialty ID");
                    System.out.println("Specialty ID: " + specialtyId);
                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());
                    System.out.println("Response: " +
                            result.getResponse().getContentAsString());
                });

        // Verify the service interaction
        verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);
    }

    @Test
    void shouldReturnBadRequestWhenSpecialtyIdIsNegative() throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define a negative specialty ID
        Long specialtyId = -1L;

        // Define the expected validation message
        String errorMessage =
                "Specialty ID must not be null or less than 1.";

        // Simulate a business validation exception
        when(doctorService.findActiveDoctorsBySpecialty(specialtyId))
                .thenThrow(new BusinessValidationException(errorMessage));

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(get("/api/doctors/search")
                        .param("specialtyId", specialtyId.toString()))

                // ASSERT

                // Verify the HTTP status and validation message
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] Negative specialty ID");
                    System.out.println("Specialty ID: " + specialtyId);
                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());
                    System.out.println("Response: " +
                            result.getResponse().getContentAsString());
                });

        // Verify the service interaction
        verify(doctorService)
                .findActiveDoctorsBySpecialty(specialtyId);
    }

    @Test
    void shouldReturnBadRequestWhenSpecialtyIdIsNotNumeric() throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define a non-numeric specialty ID
        String specialtyId = "abc";

        // Define the expected validation message
        String errorMessage = "Specialty ID must be a valid number.";

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request
        mockMvc.perform(get("/api/doctors/search")
                        .param("specialtyId", specialtyId))

                // ASSERT

                // Verify the HTTP status
                .andExpect(status().isBadRequest())

                // Verify the validation message
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Verify the exception type
                .andExpect(result -> assertInstanceOf(
                        MethodArgumentTypeMismatchException.class,
                        result.getResolvedException()))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] Non-numeric specialty ID");

                    System.out.println("Specialty ID: " + specialtyId);

                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());

                    System.out.println("Exception: " +
                            result.getResolvedException()
                                    .getClass().getSimpleName());

                    System.out.println("Response: [" +
                            result.getResponse().getContentAsString() + "]");
                });

        // Verify that the service was never called
        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturnBadRequestWhenBothSearchParametersAreProvided()
            throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define both search parameters
        String name = "Brown";
        Long specialtyId = 1L;

        // Define the expected validation message
        String errorMessage =
                "Provide either name or specialty ID, not both.";

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request with both search parameters
        mockMvc.perform(get("/api/doctors/search")
                        .param("name", name)
                        .param("specialtyId", specialtyId.toString()))

                // ASSERT

                // Verify the HTTP status and validation message
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] Both search parameters");

                    System.out.println("Search term: " + name);

                    System.out.println("Specialty ID: " + specialtyId);

                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());

                    System.out.println("Response: " +
                            result.getResponse().getContentAsString());
                });

        // Verify that the service was never called
        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturnBadRequestWhenNoSearchParametersAreProvided()
            throws Exception {

        // ARRANGE

        // Create the service mock
        DoctorService doctorService = mock(DoctorService.class);

        // Define the expected validation message
        String errorMessage =
                "Provide either name or specialty ID.";

        // Create the controller
        DoctorController doctorController =
                new DoctorController(doctorService);

        // Configure MockMvc with the global exception handler
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(doctorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // ACT

        // Perform the HTTP GET request without search parameters
        mockMvc.perform(get("/api/doctors/search"))

                // ASSERT

                // Verify the HTTP status
                .andExpect(status().isBadRequest())

                // Verify the validation message
                .andExpect(jsonPath("$.message").value(errorMessage))

                // Display the test results
                .andDo(result -> {
                    System.out.println(
                            "\n[DoctorControllerWebTest] No search parameters");

                    System.out.println("Search parameters: none");

                    System.out.println("HTTP Status: " +
                            result.getResponse().getStatus());

                    System.out.println("Response: " +
                            result.getResponse().getContentAsString());
                });

        // Verify that the service was never called
        verifyNoInteractions(doctorService);
    }
}
