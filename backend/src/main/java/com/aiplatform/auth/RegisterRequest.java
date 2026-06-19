package com.aiplatform.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    @Size(min = 3, max = 32)
    private String username;

    @NotBlank
    @Size(min = 6, max = 64)
    private String password;

    @NotBlank
    @Pattern(regexp = "CLIENT|DEVELOPER", message = "role 必须为 CLIENT 或 DEVELOPER")
    private String role;

    private String nickname;
    private String email;
    private String phone;
}
