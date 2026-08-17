package iocode.web.app.dto.responsedto;

import java.io.Serializable;
import java.util.List;

public record AuthResponseDto(
        String token,
        String username,
        String email,
        List<String> roles
) implements Serializable {
}