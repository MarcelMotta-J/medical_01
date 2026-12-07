package com.marcel.medical_01.service;

import com.marcel.medical_01.model.Specialty;
import com.marcel.medical_01.repository.DoctorRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.marcel.medical_01.model.Doctor;

import java.util.Optional;

import java.util.List;

import java.util.Set;

import com.marcel.medical_01.dto.doctor.DoctorRequest;
import com.marcel.medical_01.model.User;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.marcel.medical_01.model.Role;

import com.marcel.medical_01.dto.doctor.DoctorUpdateRequest;

import com.marcel.medical_01.exception.DoctorNotFoundException;

import com.marcel.medical_01.service.UserService;

import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.never;

import com.marcel.medical_01.repository.SpecialtyRepository;

import static org.mockito.Mockito.verifyNoInteractions;

import java.util.HashSet;

import com.marcel.medical_01.exception.BusinessValidationException;


class DoctorServiceTest {

    @Test
    void shouldFindDoctorById() {

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        Doctor doctor = new Doctor();
        doctor.setId(1L);

        when(doctorRepository.findById(1L))
                .thenReturn(Optional.of(doctor));

        Optional<Doctor> result = doctorService.findById(1L);

        assertEquals(doctor, result.orElseThrow());

        System.out.println("[DoctorServiceTest] Doctor found (mock) => ID: "
                + result.orElseThrow().getId());
    }

    @Test
    void shouldReturnEmptyWhenDoctorNotFound() {

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Doctor> result = doctorService.findById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllDoctors() {

        // 1. Create the mocked repository
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create two doctors in memory
        Doctor doctor1 = new Doctor();
        doctor1.setId(1L);
        doctor1.setCrm("123456");
        doctor1.setCrmUf("SP");

        Doctor doctor2 = new Doctor();
        doctor2.setId(2L);
        doctor2.setCrm("654321");
        doctor2.setCrmUf("RJ");

        // 3. Configure the mock
        when(doctorRepository.findAll())
                .thenReturn(List.of(doctor1, doctor2));

        // 4. Call the service
        List<Doctor> result = doctorService.findAll();

        // 5. Verify the result
        assertEquals(2, result.size());

        // 6. Print the mocked doctors
        System.out.println("\n[DoctorServiceTest] Mocked doctors:");

        for (Doctor doctor : result) {
            System.out.println(
                    "Doctor ID: " + doctor.getId()
                            + " | CRM: " + doctor.getCrm()
                            + " | UF: " + doctor.getCrmUf()
            );
        }
    }

    @Test
    void shouldFindUserFromDoctorRequest() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a user in memory
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // 3. Create the request
        DoctorRequest request =
                new DoctorRequest(10L, "123456", "SP", Set.of(1L));

        // 4. Configure the mock
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // 5. Call the service
        User result = doctorService.findUserFromRequest(request);

        // 6. Verify the result
        assertEquals(user, result);

        // 7. Print the result
        System.out.println(
                "[DoctorServiceTest] User found => ID: "
                        + result.getId()
                        + " | Name: " + result.getName()
        );
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a request with a nonexistent user
        DoctorRequest request =
                new DoctorRequest(99L, "123456", "SP", Set.of(1L));

        // 3. Configure the mock
        when(userService.findById(99L))
                .thenReturn(Optional.empty());

        // 4. Verify that the exception is thrown
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.findUserFromRequest(request)
                );

        // 5. Verify the error message
        assertEquals("User not found.", exception.getMessage());

        // 6. Print the result
        System.out.println(
                "[DoctorServiceTest] Expected exception => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldRejectPatientUserAsDoctor() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a user with PATIENT role
        User user = new User();
        user.setId(20L);
        user.setName("Marty McFly");
        user.setRole(Role.PATIENT);

        // 3. Create a doctor registration request
        DoctorRequest request =
                new DoctorRequest(20L, "123456", "SP", Set.of(1L));

        // 4. Configure the mock
        when(userService.findById(20L))
                .thenReturn(Optional.of(user));

        // 5. Verify that the service rejects the patient
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.findUserFromRequest(request)
                );

        // 6. Verify the error message
        assertEquals(
                "User must have DOCTOR role.",
                exception.getMessage()
        );

        // 7. Print the expected result
        System.out.println(
                "[DoctorServiceTest] PATIENT rejected => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldCreateDoctor() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a user with DOCTOR role
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // 3. Create the request
        DoctorRequest request =
                new DoctorRequest(10L, "123456", "SP", Set.of(1L));

        // 4. Configure the UserService mock
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // 4.1. Create the specialty
        Specialty cardiology = new Specialty();
        cardiology.setId(1L);
        cardiology.setName("Cardiologia");

        // 4.2. Configure the SpecialtyRepository mock
        when(specialtyRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(cardiology));

        // 5. Configure the repository mock
        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 6. Call the service
        Doctor result = doctorService.create(request);

        // 7. Verify the saved doctor information
        assertEquals(user, result.getUser());
        assertEquals("123456", result.getCrm());
        assertEquals("SP", result.getCrmUf());

        // 8. Verify that save() was called exactly once
        Mockito.verify(doctorRepository, Mockito.times(1))
                .save(any(Doctor.class));

        // 9. Print the result
        System.out.println(
                "[DoctorServiceTest] Doctor created => "
                        + result.getUser().getName()
                        + " | CRM: " + result.getCrm()
                        + " | UF: " + result.getCrmUf()
        );
    }

    @Test
    void shouldNotSaveDoctorWhenUserIsPatient() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a patient user
        User user = new User();
        user.setId(20L);
        user.setName("Marty McFly");
        user.setRole(Role.PATIENT);

        // 3. Create a doctor registration request
        DoctorRequest request =
                new DoctorRequest(20L, "123456", "SP", Set.of(1L));

        // 4. Configure the user lookup
        when(userService.findById(20L))
                .thenReturn(Optional.of(user));

        // 5. Verify that create() rejects the patient
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        assertEquals(
                "User must have DOCTOR role.",
                exception.getMessage()
        );

        // 6. Verify that nothing was saved
        Mockito.verify(doctorRepository, Mockito.never())
                .save(any(Doctor.class));

        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldNotSaveDoctorWhenUserNotFound() {

        // 1. Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // 2. Create a request with a nonexistent user
        DoctorRequest request =
                new DoctorRequest(99L, "123456", "SP", Set.of(1L));

        // 3. Configure the mock
        when(userService.findById(99L))
                .thenReturn(Optional.empty());

        // 4. Verify the expected exception
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        assertEquals("User not found.", exception.getMessage());

        // 5. Verify that no doctor was saved
        Mockito.verify(doctorRepository, Mockito.never())
                .save(any(Doctor.class));

        // 6. Print the result
        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldUpdateExistingDoctor() {

        // Arrange - Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Existing doctor
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");

        // New information
        DoctorUpdateRequest request =
                new DoctorUpdateRequest("987654", "RJ");

        // Mock - Find the existing doctor
        when(doctorRepository.findById(1L))
                .thenReturn(Optional.of(doctor));

        // Mock - Save the updated doctor
        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        System.out.println(
                "[DoctorServiceTest] Before update => CRM: "
                        + doctor.getCrm()
                        + " | UF: " + doctor.getCrmUf()
        );

        // Act - Update the doctor
        Doctor updatedDoctor = doctorService.update(1L, request);

        // Assert - Verify updated information
        assertEquals("987654", updatedDoctor.getCrm());
        assertEquals("RJ", updatedDoctor.getCrmUf());

        // Verify - Repository save must be called once
        Mockito.verify(doctorRepository, Mockito.times(1))
                .save(doctor);

        System.out.println(
                "[DoctorServiceTest] After update => CRM: "
                        + doctor.getCrm()
                        + " | UF: " + doctor.getCrmUf()
        );
    }

    @Test
    void shouldThrowExceptionWhenUpdatingDoctorNotFound() {

        // Arrange - Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Doctor does not exist
        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        DoctorUpdateRequest request =
                new DoctorUpdateRequest("987654", "RJ");

        // Act and Assert
        DoctorNotFoundException exception = assertThrows(
                DoctorNotFoundException.class,
                () -> doctorService.update(99L, request)
        );

        assertEquals("Doctor not found.", exception.getMessage());

        System.out.println(
                "[DoctorServiceTest] Update rejected => "
                        + exception.getMessage()
        );

        // Verify - A nonexistent doctor must not be saved
        Mockito.verify(doctorRepository, Mockito.never())
                .save(any(Doctor.class));
    }

    @Test
    void shouldDeactivateExistingDoctor() {

        Long doctorId = 1L;

        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setActive(true);

        DoctorRepository doctorRepository = mock(DoctorRepository.class);
        UserService userService = mock(UserService.class);
        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        System.out.println(
                "[DoctorServiceTest] Before deactivation => Active: "
                        + doctor.isActive()
        );

        doctorService.deactivate(doctorId);

        assertFalse(doctor.isActive());

        verify(doctorRepository).save(doctor);
    }

    @Test
    void shouldThrowExceptionWhenDeactivatingNonExistingDoctor() {

        Long doctorId = 999L;

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.empty());

        assertThrows(
                DoctorNotFoundException.class,
                () -> doctorService.deactivate(doctorId)
        );

        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    void shouldActivateExistingDoctor() {

        Long doctorId = 1L;

        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setActive(false);

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        doctorService.activate(doctorId);

        assertTrue(doctor.isActive());

        verify(doctorRepository).save(doctor);
    }

    @Test
    void shouldThrowExceptionWhenActivatingNonExistingDoctor() {

        Long doctorId = 999L;

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.empty());

        assertThrows(
                DoctorNotFoundException.class,
                () -> doctorService.activate(doctorId)
        );

        verify(doctorRepository, never())
                .save(any(Doctor.class));
    }

    @Test
    void shouldCreateDoctorWithSpecialties() {

        // ARRANGE

        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        Set.of(1L, 2L)
                );

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        Specialty cardiology = new Specialty();
        cardiology.setId(1L);
        cardiology.setName("Cardiologia");

        Specialty internalMedicine = new Specialty();
        internalMedicine.setId(2L);
        internalMedicine.setName("Clínica Médica");

        when(specialtyRepository.findAllById(Set.of(1L, 2L)))
                .thenReturn(List.of(cardiology, internalMedicine));

        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT

        Doctor result = doctorService.create(request);

        // ASSERT

        assertEquals(2, result.getSpecialties().size());

        assertTrue(result.getSpecialties().contains(cardiology));

        assertTrue(result.getSpecialties().contains(internalMedicine));

        System.out.println(
                "\n[DoctorServiceTest] Doctor created with specialties:"
        );

        System.out.println("Name: " + result.getUser().getName());
        System.out.println("CRM: " + result.getCrm());
        System.out.println("UF: " + result.getCrmUf());

        System.out.println("Specialties:");

        result.getSpecialties().forEach(
                specialty -> System.out.println(" - " + specialty.getName())
        );
    }

    @Test
    void shouldRejectDoctorWhenSpecialtyDoesNotExist() {

        // ARRANGE

        // Create the request with an invalid specialty ID
        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        Set.of(1L, 999L)
                );

        // Create mocks
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Create a user with DOCTOR role
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // Configure the UserService mock
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // Create the existing specialty
        Specialty cardiology = new Specialty();
        cardiology.setId(1L);
        cardiology.setName("Cardiologia");

        // Configure the SpecialtyRepository mock
        when(specialtyRepository.findAllById(Set.of(1L, 999L)))
                .thenReturn(List.of(cardiology));

        // ACT

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        // ASSERT

        // Verify the exception message
        assertEquals(
                "One or more specialties not found.",
                exception.getMessage()
        );

        // Verify that the doctor was not saved
        verify(doctorRepository, never())
                .save(any(Doctor.class));

        // Print the expected exception
        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldRejectDoctorWithoutSpecialties() {

        // ==========================================
        // ARRANGE - Prepare the test scenario
        // ==========================================

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Create a valid user with DOCTOR role
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // Create a request without specialties
        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        Set.of()
                );

        // Configure the mocks
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // ==========================================
        // ACT - Execute the operation under test
        // ==========================================

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        // ==========================================
        // ASSERT - Verify the expected behavior
        // ==========================================

        assertEquals(
                "Doctor must have at least one specialty.",
                exception.getMessage()
        );

        verifyNoInteractions(specialtyRepository);

        verify(doctorRepository, never())
                .save(any(Doctor.class));

        // Print the result
        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldRejectDoctorWithNullSpecialtyIds() {

        // ==========================================
        // ARRANGE - Prepare the test scenario
        // ==========================================

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Create a valid user with DOCTOR role
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // Create a request with null specialtyIds
        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        null
                );

        // Configure the UserService mock
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // ==========================================
        // ACT - Execute the operation under test
        // ==========================================

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        // ==========================================
        // ASSERT - Verify the expected behavior
        // ==========================================

        assertEquals(
                "Doctor must have at least one specialty.",
                exception.getMessage()
        );

        verify(doctorRepository, never())
                .save(any(Doctor.class));

        // Print the result
        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldRejectDoctorWithNullElementInSpecialtyIds() {

        // ==========================================
        // ARRANGE - Prepare the test scenario
        // ==========================================

        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Create a valid user with DOCTOR role
        User user = new User();
        user.setId(10L);
        user.setName("Dr. Brown");
        user.setRole(Role.DOCTOR);

        // Create a set containing a null element
        Set<Long> specialtyIds = new HashSet<>();
        specialtyIds.add(1L);
        specialtyIds.add(null);

        // Create the request
        DoctorRequest request =
                new DoctorRequest(
                        10L,
                        "123456",
                        "SP",
                        specialtyIds
                );

        // Configure the UserService mock
        when(userService.findById(10L))
                .thenReturn(Optional.of(user));

        // ==========================================
        // ACT - Execute the operation under test
        // ==========================================

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.create(request)
                );

        // ==========================================
        // ASSERT - Verify the expected behavior
        // ==========================================

        assertEquals(
                "Specialty IDs must not contain null values.",
                exception.getMessage()
        );

        verifyNoInteractions(specialtyRepository);

        verify(doctorRepository, never())
                .save(any(Doctor.class));

        // Print the result
        System.out.println(
                "[DoctorServiceTest] Doctor not saved => "
                        + exception.getMessage()
        );
    }

    @Test
    void shouldFindActiveDoctorsByName() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define the search term
        String name = "bRoWn";

        // Create a user in memory
        User user = new User();
        user.setId(1L);
        user.setName("Emmett Brown");
        user.setRole(Role.DOCTOR);

        // Create an active doctor in memory
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("111111");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        // Configure the mocked repository
        when(doctorRepository
                .findByUser_NameContainingIgnoreCaseAndActiveTrue(name))
                .thenReturn(List.of(doctor));

        // ACT

        List<Doctor> result =
                doctorService.findActiveDoctorsByName(name);

        // ASSERT

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(doctor, result.get(0));

        assertEquals(
                "Emmett Brown",
                result.get(0).getUser().getName()
        );

        assertTrue(result.get(0).isActive());

        // Verify that the repository was called correctly
        verify(doctorRepository)
                .findByUser_NameContainingIgnoreCaseAndActiveTrue(name);

        // Verify that unrelated dependencies were not used
        verifyNoInteractions(userService, specialtyRepository);

        // Display the search results
        System.out.println(
                "\n[DoctorServiceTest] Search by name (mock):"
        );

        System.out.println("Search term: " + name);
        System.out.println("Doctors found: " + result.size());

        result.forEach(foundDoctor -> {
            System.out.println("ID: " + foundDoctor.getId());
            System.out.println("Name: " + foundDoctor.getUser().getName());
            System.out.println("CRM: " + foundDoctor.getCrm());
            System.out.println("UF: " + foundDoctor.getCrmUf());
            System.out.println("Active: " + foundDoctor.isActive());
        });
    }

    @Test
    void shouldReturnEmptyListWhenDoctorNameDoesNotMatch() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define the search term
        String name = "McFly";

        // Configure the repository to return an empty list
        when(doctorRepository
                .findByUser_NameContainingIgnoreCaseAndActiveTrue(name))
                .thenReturn(List.of());

        // ACT

        List<Doctor> result =
                doctorService.findActiveDoctorsByName(name);

        // ASSERT

        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify that the repository was called correctly
        verify(doctorRepository)
                .findByUser_NameContainingIgnoreCaseAndActiveTrue(name);

        // Verify that unrelated dependencies were not used
        verifyNoInteractions(userService, specialtyRepository);

        // Display the search results
        System.out.println(
                "\n[DoctorServiceTest] Search by name (mock):"
        );

        System.out.println("Search term: " + name);
        System.out.println("Doctors found: " + result.size());
        System.out.println("Empty list: " + result.isEmpty());
    }

    @Test
    void shouldRejectNullDoctorName() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define an invalid search term
        String name = null;

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService
                                .findActiveDoctorsByName(name)
                );

        // Verify the exception message
        assertEquals(
                "Doctor name must not be null or blank.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Invalid doctor name:"
        );

        System.out.println("Search term: " + name);
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    void shouldRejectEmptyDoctorName() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define an empty search term
        String name = "";

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService.findActiveDoctorsByName(name)
                );

        // Verify the exception message
        assertEquals(
                "Doctor name must not be null or blank.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Empty doctor name:"
        );

        System.out.println("Search term: [" + name + "]");
        System.out.println("Name length: " + name.length());
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    void shouldRejectBlankDoctorName() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define a search term containing only whitespace
        String name = "   ";

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService.findActiveDoctorsByName(name)
                );

        // Verify the exception message
        assertEquals(
                "Doctor name must not be null or blank.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Blank doctor name:"
        );

        System.out.println("Search term: [" + name + "]");
        System.out.println("Name length: " + name.length());
        System.out.println("isEmpty: " + name.isEmpty());
        System.out.println("isBlank: " + name.isBlank());
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    void shouldFindActiveDoctorsBySpecialty() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define the specialty ID
        Long specialtyId = 1L;

        // Create a specialty in memory
        Specialty specialty = new Specialty();
        specialty.setId(specialtyId);
        specialty.setName("Cardiologia");

        // Create a user in memory
        User user = new User();
        user.setId(1L);
        user.setName("Emmett Brown");
        user.setRole(Role.DOCTOR);

        // Create an active doctor in memory
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(user);
        doctor.setCrm("111111");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        // Associate the specialty with the doctor
        doctor.setSpecialties(
                new HashSet<>(Set.of(specialty))
        );

        // Configure the mocked repository
        when(doctorRepository
                .findDistinctBySpecialties_IdAndActiveTrue(specialtyId))
                .thenReturn(List.of(doctor));

        // ACT

        List<Doctor> result =
                doctorService.findActiveDoctorsBySpecialty(specialtyId);

        // ASSERT

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(doctor, result.get(0));
        assertTrue(result.get(0).isActive());

        // Verify the associated specialty
        assertTrue(
                result.get(0).getSpecialties().contains(specialty)
        );

        // Verify that the repository was called correctly
        verify(doctorRepository)
                .findDistinctBySpecialties_IdAndActiveTrue(specialtyId);

        // Verify that unrelated dependencies were not used
        verifyNoInteractions(userService, specialtyRepository);

        // Display the search results
        System.out.println(
                "\n[DoctorServiceTest] Search by specialty (mock):"
        );

        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Doctors found: " + result.size());

        result.forEach(foundDoctor -> {

            System.out.println("ID: " + foundDoctor.getId());
            System.out.println("Name: " + foundDoctor.getUser().getName());
            System.out.println("CRM: " + foundDoctor.getCrm());
            System.out.println("UF: " + foundDoctor.getCrmUf());
            System.out.println("Active: " + foundDoctor.isActive());

            foundDoctor.getSpecialties().forEach(foundSpecialty ->
                    System.out.println(
                            "Specialty: " + foundSpecialty.getName()
                    )
            );
        });
    }

    @Test
    void shouldReturnEmptyListWhenSpecialtyHasNoActiveDoctors() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define the specialty ID
        Long specialtyId = 2L;

        // Configure the repository to return an empty list
        when(doctorRepository
                .findDistinctBySpecialties_IdAndActiveTrue(specialtyId))
                .thenReturn(List.of());

        // ACT

        List<Doctor> result =
                doctorService.findActiveDoctorsBySpecialty(specialtyId);

        // ASSERT

        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify that the repository was called correctly
        verify(doctorRepository)
                .findDistinctBySpecialties_IdAndActiveTrue(specialtyId);

        // Verify that unrelated dependencies were not used
        verifyNoInteractions(userService, specialtyRepository);

        // Display the search results
        System.out.println(
                "\n[DoctorServiceTest] Search by specialty (mock):"
        );

        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Doctors found: " + result.size());
        System.out.println("Empty list: " + result.isEmpty());
    }

    @Test
    void shouldRejectNullSpecialtyId() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define an invalid specialty ID
        Long specialtyId = null;

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService
                                .findActiveDoctorsBySpecialty(specialtyId)
                );

        // Verify the exception message
        assertEquals(
                "Specialty ID must not be null or less than 1.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Invalid specialty ID:"
        );

        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    void shouldRejectZeroSpecialtyId() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define an invalid specialty ID
        Long specialtyId = 0L;

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService
                                .findActiveDoctorsBySpecialty(specialtyId)
                );

        // Verify the exception message
        assertEquals(
                "Specialty ID must not be null or less than 1.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Zero specialty ID:"
        );

        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Exception: " + exception.getMessage());
    }

    @Test
    void shouldRejectNegativeSpecialtyId() {

        // ARRANGE

        // Create the mocked dependencies
        DoctorRepository doctorRepository =
                mock(DoctorRepository.class);

        UserService userService =
                mock(UserService.class);

        SpecialtyRepository specialtyRepository =
                mock(SpecialtyRepository.class);

        // Create the service with mocked dependencies
        DoctorService doctorService =
                new DoctorService(
                        doctorRepository,
                        userService,
                        specialtyRepository
                );

        // Define a negative specialty ID
        Long specialtyId = -1L;

        // ACT & ASSERT

        BusinessValidationException exception =
                assertThrows(
                        BusinessValidationException.class,
                        () -> doctorService
                                .findActiveDoctorsBySpecialty(specialtyId)
                );

        // Verify the exception message
        assertEquals(
                "Specialty ID must not be null or less than 1.",
                exception.getMessage()
        );

        // Verify that no dependencies were used
        verifyNoInteractions(
                doctorRepository,
                userService,
                specialtyRepository
        );

        // Display the validation result
        System.out.println(
                "\n[DoctorServiceTest] Negative specialty ID:"
        );

        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Exception: " + exception.getMessage());
    }
}
