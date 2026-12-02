
package com.learnify_backend.utils;

import org.springframework.stereotype.Component;

import com.learnify_backend.dto.UserDto;
import com.learnify_backend.dto.ProfileDetailsDto;

import com.learnify_backend.entity.User;
import com.learnify_backend.entity.Profile;

@Component
public class UserMapper {

    public UserDto toUserDto(User user) {

        UserDto dto = new UserDto();

        dto.setId(user.getId());

        dto.setFirstName(user.getFirstName());

        dto.setLastName(user.getLastName());

        dto.setEmail(user.getEmail());

        dto.setImage(user.getImage());

        if (user.getRole() != null) {

            dto.setRole(
                    user.getRole().getRoleName()
            );
        }


        ProfileDetailsDto details =
                new ProfileDetailsDto();

        details.setContactNumber(
                user.getPhoneNo()
        );

        Profile profile = user.getProfile();

        if (profile != null) {

            details.setGender(
                    profile.getGender()
            );

            details.setDateOfBirth(
                    profile.getDateOfBirth()
            );

            details.setAbout(
                    profile.getAbout()
            );
        }

        dto.setAdditionalDetails(details);

        return dto;
    }
}
