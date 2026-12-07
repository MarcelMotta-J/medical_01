package com.marcel.medical_01.mapper;

import com.marcel.medical_01.model.Doctor;
import com.marcel.medical_01.dto.doctor.DoctorResponse;
import com.marcel.medical_01.dto.specialty.SpecialtyResponse;

import java.util.List;

public class DoctorMapper {

    public static DoctorResponse toResponse(Doctor doctor) {

        // Convert specialty entities to response DTOs
        List<SpecialtyResponse> specialties =
                doctor.getSpecialties()
                        .stream()
                        .map(specialty -> new SpecialtyResponse(
                                specialty.getId(),
                                specialty.getName()
                        ))
                        .toList();

        // Convert the doctor entity to a response DTO
        return new DoctorResponse(
                doctor.getId(),
                doctor.getUser().getId(),
                doctor.getUser().getName(),
                doctor.getCrm(),
                doctor.getCrmUf(),
                doctor.isActive(),
                specialties
        );
    }
}
