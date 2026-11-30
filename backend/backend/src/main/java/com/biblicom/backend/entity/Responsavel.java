package com.biblicom.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tb_responsaveis")
@Getter
@NoArgsConstructor
public class Responsavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 254)
    private String email;

    @Column(name = "nome_completo", length = 150)
    private String nomeCompleto;

    @Column(unique = true, length = 11)
    private String cpf;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    public Responsavel(String email, String senhaHash) {
        this.email = email;
        this.senhaHash = senhaHash;
    }

    public Responsavel(String nomeCompleto, String cpf, String senhaHash) {
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.senhaHash = senhaHash;
    }
}
