package com.poquer.auth;

import com.poquer.model.Jogador;

public class ContextoLogin {

    private final String email;
    private final String senha;
    private String emailNormalizado;
    private Jogador jogador;

    public ContextoLogin(String email, String senha) {
        this.email = email;
        this.senha = senha;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public String getEmailNormalizado() {
        return emailNormalizado;
    }

    public void setEmailNormalizado(String emailNormalizado) {
        this.emailNormalizado = emailNormalizado;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
    }
}
