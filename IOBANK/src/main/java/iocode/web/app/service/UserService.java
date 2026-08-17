package iocode.web.app.service;

import iocode.web.app.dto.requestdto.UserRequestDto;
import iocode.web.app.dto.requestdto.LoginRequestDto;
import iocode.web.app.dto.responsedto.AuthResponseDto;
import iocode.web.app.dto.responsedto.UserResponseDto;

public interface UserService {

    UserResponseDto register(UserRequestDto request);

    AuthResponseDto authenticateUser(LoginRequestDto request);

}