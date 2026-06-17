package com.example.ewdj_project.init;

import com.example.ewdj_project.dto.RegistratieDTO;
import com.example.ewdj_project.dto.WedstrijdDTO;
import lombok.Builder;

import static com.example.ewdj_project.init.InitRegistratieDTO.*;

@Builder(toBuilder = true)
public class BuilderRegistratieDTO {

    @Builder.Default
    private String username = OK_USERNAME;

    @Builder.Default
    private String email = OK_EMAIL;

    @Builder.Default
    private String password = OK_PASSWORD;

    @Builder.Default
    private String confirmPassword = OK_CONFIRM_PASSWORD;

    public RegistratieDTO toDTO() {
        return new RegistratieDTO(username, email, password, confirmPassword);
    }
}