package com.marcel.medical_01.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.marcel.medical_01.model.User;
import com.marcel.medical_01.model.Role;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.marcel.medical_01.model.Doctor;

import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.marcel.medical_01.model.Specialty;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.EntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DoctorRepositoryTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SpecialtyRepository specialtyRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveDoctorWithUser() {

        User user = new User();

        user.setName("Doctor Test One");
        user.setEmail("doctor1@test.com");
        user.setPassword("test-password");
        user.setRole(Role.DOCTOR);

        User savedUser = userRepository.saveAndFlush(user);

        assertNotNull(savedUser.getId());

        Doctor doctor = new Doctor();

        doctor.setUser(savedUser);
        doctor.setCrm("123456");
        doctor.setCrmUf("SP");

        Doctor savedDoctor = doctorRepository.saveAndFlush(doctor);

        assertNotNull(savedDoctor.getId());
    }

    @Test
    void shouldRejectDuplicateCrmAndUf() {

        User user1 = new User();
        user1.setName("Doctor One");
        user1.setEmail("doctor.one@test.com");
        user1.setPassword("test-password");
        user1.setRole(Role.DOCTOR);

        User savedUser1 = userRepository.saveAndFlush(user1);

        User user2 = new User();
        user2.setName("Doctor Two");
        user2.setEmail("doctor.two@test.com");
        user2.setPassword("test-password");
        user2.setRole(Role.DOCTOR);

        User savedUser2 = userRepository.saveAndFlush(user2);

        assertNotNull(savedUser1.getId());
        assertNotNull(savedUser2.getId());

        Doctor doctor1 = new Doctor();

        doctor1.setUser(savedUser1);
        doctor1.setCrm("123456");
        doctor1.setCrmUf("SP");

        Doctor savedDoctor1 = doctorRepository.saveAndFlush(doctor1);

        assertNotNull(savedDoctor1.getId());

        Doctor doctor2 = new Doctor();

        doctor2.setUser(savedUser2);
        doctor2.setCrm("123456");
        doctor2.setCrmUf("SP");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> doctorRepository.saveAndFlush(doctor2)
        );


    }


    @Test
    void shouldSaveDoctorWithMultipleSpecialties() {

        // Arrange
        User user = new User();
        user.setName("Doctor With Specialties");
        user.setEmail("doctor.specialties@test.com");
        user.setPassword("test-password");
        user.setRole(Role.DOCTOR);

        User savedUser = userRepository.saveAndFlush(user);

        Specialty cardiology = new Specialty();
        cardiology.setName("Cardiologia");

        Specialty generalMedicine = new Specialty();
        generalMedicine.setName("Clínica Médica");

        Specialty savedCardiology =
                specialtyRepository.saveAndFlush(cardiology);

        Specialty savedGeneralMedicine =
                specialtyRepository.saveAndFlush(generalMedicine);

        Doctor doctor = new Doctor();
        doctor.setUser(savedUser);
        doctor.setCrm("987654");
        doctor.setCrmUf("SP");

        doctor.getSpecialties().add(savedCardiology);
        doctor.getSpecialties().add(savedGeneralMedicine);

        // Act
        Doctor savedDoctor = doctorRepository.saveAndFlush(doctor);

        Long doctorId = savedDoctor.getId();

        entityManager.clear();

        Doctor foundDoctor = doctorRepository.findById(doctorId)
                .orElseThrow();

        // Assert
        assertEquals(2, foundDoctor.getSpecialties().size());
    }

    @Test
    void shouldFindActiveDoctorsByPartialNameIgnoringCase() {

        // ARRANGE

        // Create the first user
        User user1 = new User();
        user1.setName("Emmett Brown");
        user1.setEmail("emmett.brown@test.com");
        user1.setPassword("test-password");
        user1.setRole(Role.DOCTOR);

        User savedUser1 = userRepository.saveAndFlush(user1);

        // Create an active doctor matching the search
        Doctor doctor1 = new Doctor();
        doctor1.setUser(savedUser1);
        doctor1.setCrm("111111");
        doctor1.setCrmUf("SP");
        doctor1.setActive(true);

        doctorRepository.saveAndFlush(doctor1);

        // Create the second user
        User user2 = new User();
        user2.setName("John Brown");
        user2.setEmail("john.brown@test.com");
        user2.setPassword("test-password");
        user2.setRole(Role.DOCTOR);

        User savedUser2 = userRepository.saveAndFlush(user2);

        // Create an inactive doctor matching the search
        Doctor doctor2 = new Doctor();
        doctor2.setUser(savedUser2);
        doctor2.setCrm("222222");
        doctor2.setCrmUf("SP");
        doctor2.setActive(false);

        doctorRepository.saveAndFlush(doctor2);

        // Create the third user
        User user3 = new User();
        user3.setName("Leonard McCoy");
        user3.setEmail("leonard.mccoy@test.com");
        user3.setPassword("test-password");
        user3.setRole(Role.DOCTOR);

        User savedUser3 = userRepository.saveAndFlush(user3);

        // Create an active doctor not matching the search
        Doctor doctor3 = new Doctor();
        doctor3.setUser(savedUser3);
        doctor3.setCrm("333333");
        doctor3.setCrmUf("SP");
        doctor3.setActive(true);

        doctorRepository.saveAndFlush(doctor3);

        // Clear the persistence context
        entityManager.clear();

        // ACT

        List<Doctor> result =
                doctorRepository
                        .findByUser_NameContainingIgnoreCaseAndActiveTrue("bRoWn");

        // ASSERT

        assertEquals(1, result.size());

        assertEquals(
                "Emmett Brown",
                result.get(0).getUser().getName()
        );

        assertTrue(result.get(0).isActive());

        // Display the search results
        System.out.println("\n[DoctorRepositoryTest] Search results:");
        System.out.println("Search term: bRoWn");
        System.out.println("Doctors found: " + result.size());

        result.forEach(doctor -> {
            System.out.println("Name: " + doctor.getUser().getName());
            System.out.println("CRM: " + doctor.getCrm());
            System.out.println("UF: " + doctor.getCrmUf());
            System.out.println("Active: " + doctor.isActive());
        });
    }

    @Test
    void shouldReturnEmptyListWhenDoctorNameDoesNotMatch() {

        // ARRANGE

        // Create a user
        User user = new User();
        user.setName("Emmett Brown");
        user.setEmail("emmett.brown@test.com");
        user.setPassword("test-password");
        user.setRole(Role.DOCTOR);

        User savedUser = userRepository.saveAndFlush(user);

        // Create an active doctor
        Doctor doctor = new Doctor();
        doctor.setUser(savedUser);
        doctor.setCrm("111111");
        doctor.setCrmUf("SP");
        doctor.setActive(true);

        doctorRepository.saveAndFlush(doctor);

        // Clear the persistence context
        entityManager.clear();

        // ACT

        List<Doctor> result =
                doctorRepository
                        .findByUser_NameContainingIgnoreCaseAndActiveTrue("McFly");

        // ASSERT

        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Display the search results
        System.out.println("\n[DoctorRepositoryTest] Search results:");
        System.out.println("Search term: McFly");
        System.out.println("Doctors found: " + result.size());
        System.out.println("Empty list: " + result.isEmpty());
    }

    @Test
    void shouldFindActiveDoctorsBySpecialtyId() {

        // ARRANGE

        // Create and save the specialties
        Specialty cardiology = new Specialty();
        cardiology.setName("Cardiologia");

        Specialty neurology = new Specialty();
        neurology.setName("Neurologia");

        Specialty savedCardiology =
                specialtyRepository.saveAndFlush(cardiology);

        Specialty savedNeurology =
                specialtyRepository.saveAndFlush(neurology);

        Long specialtyId = savedCardiology.getId();

        // Create the first user
        User user1 = new User();
        user1.setName("Emmett Brown");
        user1.setEmail("emmett.brown@test.com");
        user1.setPassword("test-password");
        user1.setRole(Role.DOCTOR);

        User savedUser1 = userRepository.saveAndFlush(user1);

        // Create an active doctor with two specialties
        Doctor doctor1 = new Doctor();
        doctor1.setUser(savedUser1);
        doctor1.setCrm("111111");
        doctor1.setCrmUf("SP");
        doctor1.setActive(true);

        doctor1.getSpecialties().add(savedCardiology);
        doctor1.getSpecialties().add(savedNeurology);

        doctorRepository.saveAndFlush(doctor1);

        // Create the second user
        User user2 = new User();
        user2.setName("John Brown");
        user2.setEmail("john.brown@test.com");
        user2.setPassword("test-password");
        user2.setRole(Role.DOCTOR);

        User savedUser2 = userRepository.saveAndFlush(user2);

        // Create an inactive doctor with the requested specialty
        Doctor doctor2 = new Doctor();
        doctor2.setUser(savedUser2);
        doctor2.setCrm("222222");
        doctor2.setCrmUf("SP");
        doctor2.setActive(false);

        doctor2.getSpecialties().add(savedCardiology);

        doctorRepository.saveAndFlush(doctor2);

        // Create the third user
        User user3 = new User();
        user3.setName("Leonard McCoy");
        user3.setEmail("leonard.mccoy@test.com");
        user3.setPassword("test-password");
        user3.setRole(Role.DOCTOR);

        User savedUser3 = userRepository.saveAndFlush(user3);

        // Create an active doctor with a different specialty
        Doctor doctor3 = new Doctor();
        doctor3.setUser(savedUser3);
        doctor3.setCrm("333333");
        doctor3.setCrmUf("SP");
        doctor3.setActive(true);

        doctor3.getSpecialties().add(savedNeurology);

        doctorRepository.saveAndFlush(doctor3);

        // Clear the persistence context
        entityManager.clear();

        // ACT

        List<Doctor> result =
                doctorRepository
                        .findDistinctBySpecialties_IdAndActiveTrue(specialtyId);

        // ASSERT

        assertNotNull(result);
        assertEquals(1, result.size());

        assertEquals(
                "Emmett Brown",
                result.get(0).getUser().getName()
        );

        assertTrue(result.get(0).isActive());

        assertEquals(2, result.get(0).getSpecialties().size());

        // Display the search results
        System.out.println("\n[DoctorRepositoryTest] Search by specialty:");
        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Requested specialty: Cardiologia");
        System.out.println("Doctors found: " + result.size());

        result.forEach(doctor -> {
            System.out.println("Name: " + doctor.getUser().getName());
            System.out.println("CRM: " + doctor.getCrm());
            System.out.println("UF: " + doctor.getCrmUf());
            System.out.println("Active: " + doctor.isActive());

            System.out.println("Specialties:");

            doctor.getSpecialties().forEach(specialty ->
                    System.out.println(" - " + specialty.getName())
            );
        });
    }

    @Test
    void shouldReturnEmptyListWhenSpecialtyHasNoActiveDoctors() {

        // ARRANGE

        // Create and save the specialty
        Specialty dermatology = new Specialty();
        dermatology.setName("Dermatologia");

        Specialty savedDermatology =
                specialtyRepository.saveAndFlush(dermatology);

        Long specialtyId = savedDermatology.getId();

        // Create and save the user
        User user = new User();
        user.setName("Emmett Brown");
        user.setEmail("emmett.brown@test.com");
        user.setPassword("test-password");
        user.setRole(Role.DOCTOR);

        User savedUser = userRepository.saveAndFlush(user);

        // Create an inactive doctor
        Doctor doctor = new Doctor();
        doctor.setUser(savedUser);
        doctor.setCrm("111111");
        doctor.setCrmUf("SP");
        doctor.setActive(false);

        // Associate the doctor with the requested specialty
        doctor.getSpecialties().add(savedDermatology);

        doctorRepository.saveAndFlush(doctor);

        // Clear the persistence context
        entityManager.clear();

        // ACT

        List<Doctor> result =
                doctorRepository
                        .findDistinctBySpecialties_IdAndActiveTrue(specialtyId);

        // ASSERT

        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Display the search results
        System.out.println("\n[DoctorRepositoryTest] Search by specialty:");
        System.out.println("Specialty ID: " + specialtyId);
        System.out.println("Requested specialty: Dermatologia");
        System.out.println("Doctors found: " + result.size());
        System.out.println("Empty list: " + result.isEmpty());
    }

}
