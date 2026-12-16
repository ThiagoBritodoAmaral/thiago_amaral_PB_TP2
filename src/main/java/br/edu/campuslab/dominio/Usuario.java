package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public abstract class Usuario {
    private final String matricula, nome, email;
    private boolean ativo;

    protected Usuario(String matricula, String nome, String email, boolean ativo) {
        this.matricula = Texto.obrigatorio(matricula, "Matrícula");
        this.nome = Texto.obrigatorio(nome, "Nome");
        this.email = Texto.obrigatorio(email, "E-mail");
        this.ativo = ativo;
    }
    public String getMatricula() { return matricula; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public boolean isAtivo() { return ativo; }
    public abstract String getFuncao();
    public abstract boolean podeConsultar(Emprestimo e);
}
