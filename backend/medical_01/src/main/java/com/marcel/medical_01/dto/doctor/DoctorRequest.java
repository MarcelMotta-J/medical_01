package com.marcel.medical_01.dto.doctor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record DoctorRequest(

        @NotNull
        Long userId,

        @NotBlank
        @Size(max = 20)
        String crm,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        String crmUf,

        @NotEmpty
        Set<@NotNull Long> specialtyIds

) {
}
