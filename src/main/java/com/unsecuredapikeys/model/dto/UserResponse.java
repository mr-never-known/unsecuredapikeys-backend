package com.unsecuredapikeys.model.dto;

import com.unsecuredapikeys.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private String role;
    private Boolean isAdmin;
    private Boolean active;

    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .isAdmin(user.isAdmin())
                .active(user.getActive())
                .build();
    }
}
