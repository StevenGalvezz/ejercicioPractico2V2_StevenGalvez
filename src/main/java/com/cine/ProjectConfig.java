/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine;

import com.cine.service.UserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import java.util.Locale;
/**
 *
 * @author xsf
 */
@Configuration
@EnableMethodSecurity
public class ProjectConfig implements WebMvcConfigurer {

    /* ----------------------- INTERNACIONALIZACIÓN ----------------------- */

    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver slr = new SessionLocaleResolver();
        slr.setDefaultLocale(Locale.getDefault());
        slr.setLocaleAttributeName("session.current.locale");
        slr.setTimeZoneAttributeName("session.current.timezone");
        return slr;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor lci = new LocaleChangeInterceptor();
        lci.setParamName("lang");
        return lci;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(localeChangeInterceptor());
    }

    @Bean("messageSource")
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource= new ResourceBundleMessageSource();
        messageSource.setBasenames("messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    /* ----------------------- MAPEO DE VISTAS RÁPIDAS ----------------------- */

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/index").setViewName("index");
        registry.addViewController("/login").setViewName("login");
        registry.addViewController("/registro/nuevo").setViewName("registro");
    }

    /* ----------------------- SEGURIDAD ----------------------- */

    @Autowired
    private UserDetailsService userDetailsService; // Tu servicio que carga usuarios de BD

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder build) throws Exception {
        build.userDetailsService(userDetailsService)
             .passwordEncoder(new BCryptPasswordEncoder());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos y páginas públicas
                .requestMatchers("/","/index","/errores/**",
                                 "/js/**","/webjars/**",
                                 "/registro/**").permitAll()

                // Rutas restringidas a ADMIN
                .requestMatchers(
                    "/pelicula/nuevo","/pelicula/guardar","/pelicula/modificar/**","/pelicula/eliminar/**",
                    "/funcion/nuevo","/funcion/guardar","/funcion/modificar/**","/funcion/eliminar/**",
                    "/reserva/nuevo","/reserva/guardar","/reserva/modificar/**","/reserva/eliminar/**",
                    "/usuario/nuevo","/usuario/guardar","/usuario/modificar/**","/usuario/eliminar/**",
                    "/rol/nuevo","/rol/guardar","/rol/modificar/**","/rol/eliminar/**"
                ).hasRole("ADMIN")

                // Rutas accesibles a ADMIN o VENDEDOR
                .requestMatchers(
                    "/pelicula/listado",
                    "/funcion/listado",
                    "/reserva/listado",
                    "/usuario/listado",
                    "/rol/listado"
                ).hasAnyRole("ADMIN", "VENDEDOR")

                // El resto requieren estar logueado
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .defaultSuccessUrl("/", true) // al iniciar sesión te manda al home
            )
            .logout(logout -> logout
                .permitAll()
                .logoutSuccessUrl("/login?logout")
            );

        return http.build();
    }
    @Autowired
private UserDetailsService userDetailsService;

@Autowired
public void configureGlobal(AuthenticationManagerBuilder build) throws Exception {
    build.userDetailsService(userDetailsService)
         .passwordEncoder(new BCryptPasswordEncoder());
}

}
