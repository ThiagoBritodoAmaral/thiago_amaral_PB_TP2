package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public class Solicitante extends Usuario {
    private static final int LIMITE = 2;
    private final TipoSolicitante tipo;
    private final List<Emprestimo> historico = new ArrayList<>();

    public Solicitante(String matricula, String nome, String email, boolean ativo, TipoSolicitante tipo) {
        super(matricula, nome, email, ativo);
        this.tipo = Objects.requireNonNull(tipo);
    }
    void validarNovaSolicitacao(LocalDate hoje) throws RegraNegocioException {
        if (!isAtivo()) throw new RegraNegocioException("Cadastro inativo.");
        if (historico.stream().anyMatch(e -> e.isAtrasado(hoje)))
            throw new RegraNegocioException("Há um empréstimo atrasado.");
        if (historico.stream().filter(Emprestimo::isPendenteOuAtivo).count() >= LIMITE)
            throw new RegraNegocioException("Limite de " + LIMITE + " empréstimos atingido.");
    }
    void adicionar(Emprestimo e) { historico.add(e); }
    @Override public String getFuncao() { return tipo.name(); }
    @Override public boolean podeConsultar(Emprestimo e) { return e.getSolicitante() == this; }
}
