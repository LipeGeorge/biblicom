package com.biblicom.backend.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.biblicom.backend.repository.ResponsavelRepository;

@Service
public class ResponsavelUserDetailsService implements UserDetailsService {

    private final ResponsavelRepository responsavelRepository;

    public ResponsavelUserDetailsService(ResponsavelRepository responsavelRepository) {
        this.responsavelRepository = responsavelRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identificador) {
        String cpf = identificador.replaceAll("\\D", "");
        var responsavel = cpf.length() == 11
            ? responsavelRepository.findByCpf(cpf)
            : responsavelRepository.findByEmailIgnoreCase(identificador);
        var conta = responsavel
            .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas"));

        String nomeUsuario = conta.getEmail() != null ? conta.getEmail() : conta.getCpf();
        return User.withUsername(nomeUsuario)
            .password(conta.getSenhaHash())
            .roles("BIBLIOTECARIO")
            .build();
    }
}
