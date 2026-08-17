package iocode.web.app.dto.responsedto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public record UserResponseDto(
        String uid,
        String username,
        String email,
        String firstName,
        String lastName,
        String tel,
        String gender,
        List<String> roles,
        LocalDateTime createdAt) implements Serializable {
}