package iocode.web.app.dto.requestdto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Builder
public record UserRequestDto(
    @NotBlank(message = "Username is required")
    @Size(max = 50, message = "Username must be at most 50 characters")
    String username,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must be at most 100 characters")
    String email,

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be at most 50 characters")
    String firstName,

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be at most 50 characters")
    String lastName,

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    Date dob,

    @NotBlank(message = "Telephone is required")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Telephone must be 7-15 digits, optional leading +")
    String tel,

    @Size(max = 100, message = "Tag must be at most 100 characters")
    String tag,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    String password,

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "(?i)^(male|female|other)$", message = "Gender must be Male, Female or Other")
    String gender,

    @NotNull(message = "Roles must be provided")
    @Size(min = 1, message = "At least one role is required")
    List<@NotBlank(message = "Role cannot be blank") String> roles
) implements Serializable {}