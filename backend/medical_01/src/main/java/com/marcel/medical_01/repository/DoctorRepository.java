package com.marcel.medical_01.repository;

import com.marcel.medical_01.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // Find active doctors by partial user name, ignoring case
    List<Doctor> findByUser_NameContainingIgnoreCaseAndActiveTrue(String name);

    // Find distinct active doctors by specialty ID
    List<Doctor> findDistinctBySpecialties_IdAndActiveTrue(Long specialtyId);

}
