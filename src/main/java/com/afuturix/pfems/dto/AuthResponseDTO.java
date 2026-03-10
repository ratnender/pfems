package com.afuturix.pfems.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

    private String token;
    @Builder.Default
    private String type = "Bearer";
    private Long userId;
    private Long profileId;
    private String username;
    private String email;
}

