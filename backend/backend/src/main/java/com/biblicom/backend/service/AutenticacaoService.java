package com.biblicom.backend.service;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.biblicom.backend.entity.Responsavel;
import com.biblicom.backend.entity.dto.Autenticacao.CadastroBibliotecarioRequestDTO;
import com.biblicom.backend.entity.dto.Autenticacao.LoginRequestDTO;
import com.biblicom.backend.entity.dto.Autenticacao.LoginResponseDTO;
import com.biblicom.backend.repository.ResponsavelRepository;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final SecurityContextRepository securityContextRepository;
    private final ResponsavelRepository responsavelRepository;
    private final PasswordEncoder passwordEncoder;

    public AutenticacaoService(
        AuthenticationManager authenticationManager,
        SessionAuthenticationStrategy sessionAuthenticationStrategy,
        SecurityContextRepository securityContextRepository,
        ResponsavelRepository responsavelRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.securityContextRepository = securityContextRepository;
        this.responsavelRepository = responsavelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void cadastrar(CadastroBibliotecarioRequestDTO request) {
        String cpf = request.cpf().replaceAll("\\D", "");
        if (responsavelRepository.existsByCpf(cpf)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este CPF já está cadastrado.");
        }

        responsavelRepository.save(new Responsavel(
            request.nomeCompleto().trim(),
            cpf,
            passwordEncoder.encode(request.senha())));
    }

    public LoginResponseDTO autenticar(
        LoginRequestDTO request,
        HttpServletRequest servletRequest,
        HttpServletResponse servletResponse
    ) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.senha()));
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "CPF/e-mail ou senha inválidos");
        }

        sessionAuthenticationStrategy.onAuthentication(
            authentication,
            servletRequest,
            servletResponse);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);

        return new LoginResponseDTO(authentication.getName(), true);
    }
}
