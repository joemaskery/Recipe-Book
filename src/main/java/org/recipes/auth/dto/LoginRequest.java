package org.recipes.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data
@Builder
public class LoginRequest {

    @NotBlank(message = "Email must not be blank")
    private final String email;

    @NotBlank(message = "Password must not be blank")
    @ToString.Exclude
    private final String password;
}
