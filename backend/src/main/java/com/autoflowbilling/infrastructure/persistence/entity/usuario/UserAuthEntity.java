package com.autoflowbilling.infrastructure.persistence.entity.usuario;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAuthEntity {

    private String cpfCnpj;
    private String userId;
    private String passwordHash;
    private String role;
    private String status;


}
