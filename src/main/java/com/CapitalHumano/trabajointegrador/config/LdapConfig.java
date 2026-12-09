package com.CapitalHumano.trabajointegrador.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class LdapConfig {
    //crea la configuración de conexión LDAP.
    @Bean
    public DefaultSpringSecurityContextSource ldapContextSource(
            @Value("${app.ldap.url}") String url,
            @Value("${app.ldap.base}") String base) {
        return new DefaultSpringSecurityContextSource(url + "/" + base);
    }
    // Configura el AuthenticationManager para la autenticación de usuarios consultores mediante LDAP.
    @Bean
    public AuthenticationManager consultorAuthenticationManager(
            DefaultSpringSecurityContextSource contextSource,
            @Value("${app.ldap.user-dn-pattern}") String pattern) {

        var factory = new LdapBindAuthenticationManagerFactory(contextSource);
        factory.setUserDnPatterns(pattern);
        factory.setLdapAuthoritiesPopulator((userData, username) ->
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));
        return factory.createAuthenticationManager();
    }
}