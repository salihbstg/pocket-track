package com.bastug.pocket_track.mapper;

import com.bastug.pocket_track.dto.user.CreateUser;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(CreateUser createUser);
    UserResponse toResponse(User user);
}
