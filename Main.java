package br.edu.campuslab;

import br.edu.campuslab.dominio.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final LaboratorioService lab = new LaboratorioService();

    public static void main(String[] args) throws RegraNegocioException {
        carregarDados();
        System.out.println("Matrículas de teste: A1, P1, A2 (solicitantes) | R1, R2, R3 (responsáveis)");
        try {
            while (true) {
                String mat = texto("\nMatrícula (0 encerra)").toUpperCase();
                if (mat.equals("0")) return;
                try {
                    sessao(lab.autenticar(mat));
                } catch (RegraNegocioException e) {
                    System.out.println("Erro: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada.");
        }
    }

    private static void sessao(Usuario u) {
        boolean resp = u instanceof ResponsavelLaboratorio;
        String[] menu = resp
                ? new String[]{"1 Equipamentos", "2 Movimentações", "3 Autorizar", "4 Rejeitar", "5 Retirada",
                "6 Devolução", "7 Cadastrar equipamento", "8 Enviar à manutenção", "9 Concluir manutenção", "0 Sair"}
                : new String[]{"1 Equipamentos", "2 Meus empréstimos", "3 Solicitar", "4 Cancelar", "0 Sair"};
        String m = u.getMatricula();
        while (true) {
            System.out.println("\n" + u.getNome() + " (" + u.getFuncao() + ")\n" + String.join(" | ", menu));
            int op = inteiro("Opção");
            if (op == 0) return;
            try {
                if (op == 1) lab.consultarEquipamentos().forEach(System.out::println);
                else if (op == 2) lab.consultarEmprestimos(m).forEach(System.out::println);
                else {
                    if (resp) responsavel(op, m);
                    else if (op == 3) System.out.println(lab.solicitarEmprestimo(m, texto("Patrimônio"), LocalDateTime.now()));
                    else if (op == 4) lab.cancelar(inteiro("Número do empréstimo"), m);
                    else throw new RegraNegocioException("Opção inexistente.");
                    System.out.println("Operação concluída.");
                }
            } catch (RegraNegocioException | IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void responsavel(int op, String m) throws RegraNegocioException {
        switch (op) {
            case 3 -> lab.autorizar(inteiro("Número"), m);
            case 4 -> lab.rejeitar(inteiro("Número"), m);
            case 5 -> lab.confirmarRetirada(inteiro("Número"), m, data());
            case 6 -> lab.registrarDevolucao(inteiro("Número"), m, data());
            case 7 -> lab.cadastrarEquipamento(m, new Equipamento(
                    texto("Patrimônio"), texto("Nome"), texto("Descrição"), texto("Categoria")));
            case 8 -> lab.enviarManutencao(texto("Patrimônio"), m);
            case 9 -> lab.concluirManutencao(texto("Patrimônio"), m);
            default -> throw new RegraNegocioException("Opção inexistente.");
        }
    }

    private static void carregarDados() throws RegraNegocioException {
        lab.cadastrar(new Solicitante("A1", "Ana", "ana@ies.br", true, TipoSolicitante.ALUNO));
        lab.cadastrar(new Solicitante("P1", "Bruno", "bruno@ies.br", true, TipoSolicitante.PROFESSOR));
        lab.cadastrar(new Solicitante("A2", "Beatriz", "bia@ies.br", true, TipoSolicitante.ALUNO));
        lab.cadastrar(new ResponsavelLaboratorio("R1", "Carlos", "carlos@ies.br", true));
        lab.cadastrar(new ResponsavelLaboratorio("R2", "Daniela", "dani@ies.br", true));
        lab.cadastrar(new ResponsavelLaboratorio("R3", "Eduardo", "edu@ies.br", true));
        String[][] itens = {{"NB01", "Notebook", "16 GB", "Informática"}, {"PJ01", "Projetor", "Full HD", "Vídeo"},
                {"CM01", "Câmera", "DSLR", "Fotografia"}, {"MC01", "Microfone", "Lapela", "Áudio"}};
        for (String[] i : itens) lab.cadastrarEquipamento("R1", new Equipamento(i[0], i[1], i[2], i[3]));
        // Empréstimo antigo, para demonstrar o bloqueio por atraso (A2)
        LocalDateTime antes = LocalDateTime.now().minusDays(10);
        int n = lab.solicitarEmprestimo("A2", "MC01", antes).getNumero();
        lab.autorizar(n, "R1");
        lab.confirmarRetirada(n, "R1", antes.toLocalDate());
    }

    private static String texto(String rotulo) {
        System.out.print(rotulo + ": ");
        return in.nextLine().trim();
    }

    private static int inteiro(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(texto(rotulo));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static LocalDate data() {
        while (true) {
            String t = texto("Data AAAA-MM-DD (Enter = hoje)");
            try {
                return t.isEmpty() ? LocalDate.now() : LocalDate.parse(t);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida.");
            }
        }
    }
}
