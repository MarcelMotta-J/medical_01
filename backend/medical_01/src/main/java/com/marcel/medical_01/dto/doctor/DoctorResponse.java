package com.marcel.medical_01.dto.doctor;

import com.marcel.medical_01.dto.specialty.SpecialtyResponse;
import java.util.List;

public record DoctorResponse(

        Long id,

        Long userId,

        String name,

        String crm,

        String crmUf,

        boolean active,

        List<SpecialtyResponse> specialties

) {

}
