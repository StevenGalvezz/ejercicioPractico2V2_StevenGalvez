/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.cine.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
/**
 *
 * @author xsf
 */
public interface UserDetailsService {
    
    /**
     * Carga los detalles de un usuario a partir de su username.
     * 
     * @param username nombre de usuario único
     * @return UserDetails con la información del usuario y sus roles
     * @throws UsernameNotFoundException si no existe el usuario
     */
    UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;
}
