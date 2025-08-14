/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine.service.impl;

import com.cine.dao.UsuarioDao;
import com.cine.domain.Usuario;
import com.cine.service.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
/**
 *
 * @author xsf
 */
@Service("userDetailsService") 
public class UserDetailsServiceImpl implements UserDetailsService { // Implementa tu propia interfaz

    private final UsuarioDao usuarioDao;

    public UserDetailsServiceImpl(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Buscar usuario en BD por username
        Usuario usuario = usuarioDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // Convertir roles en authorities para Spring Security
        var authorities = usuario.getRoles().stream()
                .map(rol -> "ROLE_" + rol.getNombre()) 
                .map(org.springframework.security.core.authority.SimpleGrantedAuthority::new)
                .toList();

        // Devolver un objeto User de Spring Security
        return new User(
                usuario.getUsername(),
                usuario.getPassword(),   // Debe estar codificada en BCrypt
                usuario.isActivo(),      // Habilitado o no
                true,                    // accountNonExpired
                true,                    // credentialsNonExpired
                true,                    // accountNonLocked
                authorities
        );
    }
}
