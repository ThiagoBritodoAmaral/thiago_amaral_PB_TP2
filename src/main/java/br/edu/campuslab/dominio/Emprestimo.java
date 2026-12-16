package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public class Emprestimo {
    private static final int PRAZO_DIAS = 7;
    private final int numero;
    private final Solicitante solicitante;
    private final Equipamento equipamento;
    private final LocalDateTime dataSolicitacao;
    private StatusEmprestimo status = StatusEmprestimo.AGUARDANDO_ANALISE;
    private LocalDate dataRetirada, dataPrevista, dataDevolucao;
    private ResponsavelLaboratorio analisadoPor, recebidoPor;

    Emprestimo(int numero, Solicitante solicitante, Equipamento equipamento, LocalDateTime momento) {
        this.numero = numero;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataSolicitacao = momento;
    }
    public int getNumero() { return numero; }
    public Solicitante getSolicitante() { return solicitante; }
    Equipamento getEquipamento() { return equipamento; }
    public StatusEmprestimo getStatus() { return status; }
    public boolean isPendenteOuAtivo() {
        return status == StatusEmprestimo.AGUARDANDO_ANALISE || status == StatusEmprestimo.AUTORIZADO
                || status == StatusEmprestimo.ATIVO;
    }
    public boolean isAtrasado(LocalDate hoje) {
        return status == StatusEmprestimo.ATIVO && hoje.isAfter(dataPrevista);
    }
    void cancelar() throws RegraNegocioException {
        exigir(StatusEmprestimo.AGUARDANDO_ANALISE, StatusEmprestimo.AUTORIZADO);
        status = StatusEmprestimo.CANCELADO;
    }
    void autorizar(ResponsavelLaboratorio r) throws RegraNegocioException { analisar(r, StatusEmprestimo.AUTORIZADO); }
    void rejeitar(ResponsavelLaboratorio r) throws RegraNegocioException { analisar(r, StatusEmprestimo.REJEITADO); }
    private void analisar(ResponsavelLaboratorio r, StatusEmprestimo resultado) throws RegraNegocioException {
        exigir(StatusEmprestimo.AGUARDANDO_ANALISE);
        analisadoPor = r;
        status = resultado;
    }
    void confirmarRetirada(LocalDate data) throws RegraNegocioException {
        exigir(StatusEmprestimo.AUTORIZADO);
        validar(data, dataSolicitacao.toLocalDate());
        dataRetirada = data;
        dataPrevista = data.plusDays(PRAZO_DIAS);
        status = StatusEmprestimo.ATIVO;
    }
    void finalizar(LocalDate data, ResponsavelLaboratorio r) throws RegraNegocioException {
        exigir(StatusEmprestimo.ATIVO);
        validar(data, dataRetirada);
        dataDevolucao = data;
        recebidoPor = r;
        status = StatusEmprestimo.FINALIZADO;
    }
    private void exigir(StatusEmprestimo... aceitos) throws RegraNegocioException {
        if (!Arrays.asList(aceitos).contains(status))
            throw new RegraNegocioException("Operação não permitida: empréstimo está " + status + ".");
    }
    private void validar(LocalDate data, LocalDate minima) throws RegraNegocioException {
        if (data == null || data.isBefore(minima))
            throw new RegraNegocioException("A data não pode ser anterior a " + minima + ".");
    }
    @Override public String toString() {
        return "#" + numero + " | " + solicitante.getNome() + " | " + equipamento.getPatrimonio() + " | " + status
                + (isAtrasado(LocalDate.now()) ? " (ATRASADO)" : "")
                + " | pedido " + dataSolicitacao.toLocalDate()
                + (dataRetirada == null ? "" : " | retirada " + dataRetirada + " | prazo " + dataPrevista)
                + (dataDevolucao == null ? "" : " | devolução " + dataDevolucao)
                + (analisadoPor == null ? "" : " | analisado por " + analisadoPor.getNome())
                + (recebidoPor == null ? "" : " | recebido por " + recebidoPor.getNome());
    }
}
