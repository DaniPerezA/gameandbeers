package com.danipereza.kandasmanager.domain;

import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.springframework.roo.addon.javabean.RooJavaBean;
import org.springframework.roo.addon.tostring.RooToString;

import com.danipereza.kandasmanager.enums.TipoUsuario;

@RooJavaBean
@RooToString
public class Usuario {

    @NotNull
    @Size(max = 45)
    @Pattern(regexp = "^([0-9a-zA-Z]([-.\\w]*[0-9a-zA-Z])*@([0-9a-zA-Z][-\\w]*[0-9a-zA-Z]\\.)+[a-zA-Z]{2,5})")
    private String email;

    @NotNull
    @Size(max = 20)
    private String password;

    @Enumerated
    private TipoUsuario tipoUsuario;
    
	public Usuario() {
		
	}



	public Usuario(String email, String password, TipoUsuario tipoUsuario) {
		super();
		this.email = email;
		this.password = password;
		this.tipoUsuario = tipoUsuario;
	}
    
}
