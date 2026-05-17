package com.example.FinCoreSystem.Mapper;

import com.example.FinCoreSystem.Dto.Request.UserRegisterRequestDto;
import com.example.FinCoreSystem.Dto.Response.UserRegisterResponseDto;
import com.example.FinCoreSystem.Entity.UserEntity;

public class UserMapper {

    public static UserEntity toEntity(UserRegisterRequestDto dto) {
        UserEntity user = new UserEntity();
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setEmail(dto.getEmail());
        user.setPhoneNo(dto.getPhoneNo());
        user.setUserType(dto.getUserType());

        return user;
    }

    public static UserRegisterResponseDto toDto(UserEntity user) {
        UserRegisterResponseDto response = new UserRegisterResponseDto();
        response.setId(user.getId());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setEmail(user.getEmail());
        response.setPhoneNo(user.getPhoneNo());
        response.setUserType(user.getUserType().name());
        response.setMessage("you have been register successfully");


        return response;
    }

}
