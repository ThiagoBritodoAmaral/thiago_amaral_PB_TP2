package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public class Equipamento {
    private final String patrimonio, nome, descricao, categoria;
    private StatusEquipamento status = StatusEquipamento.DISPONIVEL;

    public Equipamento(String patrimonio, String nome, String descricao, String categoria) {
        this.patrimonio = Texto.obrigatorio(patrimonio, "Patrimônio");
        this.nome = Texto.obrigatorio(nome, "Nome");
        this.descricao = Texto.obrigatorio(descricao, "Descrição");
        this.categoria = Texto.obrigatorio(categoria, "Categoria");
    }
    public String getPatrimonio() { return patrimonio; }
    public boolean isDisponivel() { return status == StatusEquipamento.DISPONIVEL; }

    void reservar() throws RegraNegocioException { mudar(StatusEquipamento.DISPONIVEL, StatusEquipamento.RESERVADO); }
    void emprestar() throws RegraNegocioException { mudar(StatusEquipamento.RESERVADO, StatusEquipamento.EMPRESTADO); }
    void liberar() { status = StatusEquipamento.DISPONIVEL; }
    void enviarManutencao() throws RegraNegocioException { mudar(StatusEquipamento.DISPONIVEL, StatusEquipamento.EM_MANUTENCAO); }
    void concluirManutencao() throws RegraNegocioException { mudar(StatusEquipamento.EM_MANUTENCAO, StatusEquipamento.DISPONIVEL); }

    private void mudar(StatusEquipamento de, StatusEquipamento para) throws RegraNegocioException {
        if (status != de) throw new RegraNegocioException("Equipamento " + patrimonio + " está " + status + ".");
        status = para;
    }
    @Override public String toString() {
        return patrimonio + " | " + nome + " | " + categoria + " | " + descricao + " | " + status;
    }
}
