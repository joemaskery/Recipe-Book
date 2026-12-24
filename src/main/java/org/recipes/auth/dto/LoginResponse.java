package org.recipes.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@Builder
public class LoginResponse {

    private final String email;

    @ToString.Exclude
    private final String token;
}
