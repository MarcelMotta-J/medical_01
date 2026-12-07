package com.marcel.medical_01.service;

import com.marcel.medical_01.dto.doctor.DoctorRequest;
import com.marcel.medical_01.dto.doctor.DoctorUpdateRequest;
import com.marcel.medical_01.exception.DoctorNotFoundException;
import com.marcel.medical_01.model.Doctor;
import com.marcel.medical_01.model.Role;
import com.marcel.medical_01.model.Specialty;
import com.marcel.medical_01.model.User;
import com.marcel.medical_01.repository.DoctorRepository;
import com.marcel.medical_01.repository.SpecialtyRepository;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.marcel.medical_01.exception.BusinessValidationException;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserService userService;
    private final SpecialtyRepository specialtyRepository;

    public DoctorService(DoctorRepository doctorRepository, UserService userService, SpecialtyRepository specialtyRepository) {
        this.doctorRepository = doctorRepository;
        this.userService = userService;
        this.specialtyRepository = specialtyRepository;
    }

    public Optional<Doctor> findById(Long id) {

        return doctorRepository.findById(id);
    }

    public List<Doctor> findAll() {

        return doctorRepository.findAll();
    }

    // Find active doctors by partial name, ignoring case
    public List<Doctor> findActiveDoctorsByName(String name) {

        // Validate the search term
        if (name == null || name.isBlank()) {
            throw new BusinessValidationException(
                    "Doctor name must not be null or blank."
            );
        }

        // Delegate the search to the repository
        return doctorRepository
                .findByUser_NameContainingIgnoreCaseAndActiveTrue(name);
    }

    // Find active doctors by specialty ID
    public List<Doctor> findActiveDoctorsBySpecialty(Long specialtyId) {

        // Validate the specialty ID
        if (specialtyId == null || specialtyId < 1) {
            throw new BusinessValidationException(
                    "Specialty ID must not be null or less than 1."
            );
        }

        // Delegate the search to the repository
        return doctorRepository
                .findDistinctBySpecialties_IdAndActiveTrue(specialtyId);
    }

    public User findUserFromRequest(DoctorRequest request) {

        User user = userService.findById(request.userId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );

        if (user.getRole() != Role.DOCTOR) {
            throw new IllegalArgumentException(
                    "User must have DOCTOR role."
            );
        }

        return user;
    }

    // Performs two validations on specialty IDs before creating a doctor.
    // Ensures that specialty IDs are neither null nor empty
    // and contain no null elements.
    private void validateSpecialtyIds(Set<Long> specialtyIds) {

        // Validate that specialtyIds is not null or empty
        if (specialtyIds == null || specialtyIds.isEmpty()) {

            throw new IllegalArgumentException(
                    "Doctor must have at least one specialty."
            );
        }

        // Validate that specialtyIds contains no null elements
        if (specialtyIds.stream()
                .anyMatch(id -> id == null)) {

            throw new IllegalArgumentException(
                    "Specialty IDs must not contain null values."
            );
        }
    }


    public Doctor create(DoctorRequest request) {

        // 1. Find and validate the user
        User user = findUserFromRequest(request);

        // Validate the requested specialty IDs
        validateSpecialtyIds(request.specialtyIds());

        // 2. Create the doctor entity
        Doctor doctor = new Doctor();

        // 3. Associate the user and CRM information
        doctor.setUser(user);
        doctor.setCrm(request.crm());
        doctor.setCrmUf(request.crmUf());

        // Find the requested specialties
        List<Specialty> specialties =
                specialtyRepository.findAllById(request.specialtyIds());

        // Validate that all requested specialties exist
        if (specialties.size() != request.specialtyIds().size()) {
            throw new IllegalArgumentException(
                    "One or more specialties not found."
            );
        }

        // Associate specialties with the doctor
        doctor.setSpecialties(new HashSet<>(specialties));

        // 4. Save the doctor
        return doctorRepository.save(doctor);
    }

    public Doctor update(Long id, DoctorUpdateRequest request) {

        // 1. Find the existing doctor
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(DoctorNotFoundException::new);

        // 2. Update CRM information
        doctor.setCrm(request.crm());
        doctor.setCrmUf(request.crmUf());

        // 3. Save the updated doctor
        return doctorRepository.save(doctor);
    }

    public void deactivate(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(DoctorNotFoundException::new);

        doctor.setActive(false);

        doctorRepository.save(doctor);
    }

    public void activate(Long id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(DoctorNotFoundException::new);

        doctor.setActive(true);

        doctorRepository.save(doctor);
    }


}
