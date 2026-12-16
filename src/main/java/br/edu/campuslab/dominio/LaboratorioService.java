package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public class LaboratorioService {
    private final Map<String, Usuario> usuarios = new HashMap<>();
    private final Map<String, Equipamento> equipamentos = new LinkedHashMap<>();
    private final Map<Integer, Emprestimo> emprestimos = new LinkedHashMap<>();

    public void cadastrar(Usuario u) throws RegraNegocioException {
        if (usuarios.putIfAbsent(u.getMatricula(), u) != null)
            throw new RegraNegocioException("Matrícula já cadastrada.");
    }
    public void cadastrarEquipamento(String matResp, Equipamento e) throws RegraNegocioException {
        responsavel(matResp);
        if (equipamentos.putIfAbsent(e.getPatrimonio(), e) != null)
            throw new RegraNegocioException("Patrimônio já cadastrado.");
    }
    public Usuario autenticar(String matricula) throws RegraNegocioException {
        return buscar(usuarios, matricula, "Usuário");
    }
    public Emprestimo solicitarEmprestimo(String matricula, String patrimonio, LocalDateTime momento)
            throws RegraNegocioException {
        Solicitante s = como(matricula, Solicitante.class);
        Equipamento e = equipamento(patrimonio);
        s.validarNovaSolicitacao(momento.toLocalDate());
        e.reservar();
        Emprestimo emp = new Emprestimo(emprestimos.size() + 1, s, e, momento);
        emprestimos.put(emp.getNumero(), emp);
        s.adicionar(emp);
        return emp;
    }
    public void cancelar(int numero, String matricula) throws RegraNegocioException {
        Solicitante s = como(matricula, Solicitante.class);
        Emprestimo emp = emprestimo(numero);
        if (!s.podeConsultar(emp)) throw new RegraNegocioException("Essa solicitação é de outra pessoa.");
        emp.cancelar();
        emp.getEquipamento().liberar();
    }
    public void autorizar(int numero, String matResp) throws RegraNegocioException {
        ResponsavelLaboratorio r = responsavel(matResp);
        emprestimo(numero).autorizar(r);
    }
    public void rejeitar(int numero, String matResp) throws RegraNegocioException {
        ResponsavelLaboratorio r = responsavel(matResp);
        Emprestimo emp = emprestimo(numero);
        emp.rejeitar(r);
        emp.getEquipamento().liberar();
    }
    public void confirmarRetirada(int numero, String matResp, LocalDate data) throws RegraNegocioException {
        responsavel(matResp);
        Emprestimo emp = emprestimo(numero);
        emp.confirmarRetirada(data);
        emp.getEquipamento().emprestar();
    }
    public void registrarDevolucao(int numero, String matResp, LocalDate data) throws RegraNegocioException {
        ResponsavelLaboratorio r = responsavel(matResp);
        Emprestimo emp = emprestimo(numero);
        emp.finalizar(data, r);
        emp.getEquipamento().liberar();
    }
    public void enviarManutencao(String patrimonio, String matResp) throws RegraNegocioException {
        responsavel(matResp);
        equipamento(patrimonio).enviarManutencao();
    }
    public void concluirManutencao(String patrimonio, String matResp) throws RegraNegocioException {
        responsavel(matResp);
        equipamento(patrimonio).concluirManutencao();
    }
    public List<Equipamento> consultarEquipamentos() { return List.copyOf(equipamentos.values()); }
    public List<Emprestimo> consultarEmprestimos(String matricula) throws RegraNegocioException {
        Usuario u = autenticar(matricula);
        return emprestimos.values().stream().filter(u::podeConsultar).toList();
    }
    private Equipamento equipamento(String p) throws RegraNegocioException { return buscar(equipamentos, p, "Equipamento"); }
    private Emprestimo emprestimo(int n) throws RegraNegocioException { return buscar(emprestimos, n, "Empréstimo"); }
    private ResponsavelLaboratorio responsavel(String m) throws RegraNegocioException {
        return como(m, ResponsavelLaboratorio.class);
    }
    private <K, V> V buscar(Map<K, V> mapa, K chave, String tipo) throws RegraNegocioException {
        V v = mapa.get(chave);
        if (v == null) throw new RegraNegocioException(tipo + " " + chave + " não encontrado.");
        return v;
    }
    private <T extends Usuario> T como(String matricula, Class<T> tipo) throws RegraNegocioException {
        Usuario u = autenticar(matricula);
        if (!tipo.isInstance(u)) throw new RegraNegocioException("Operação não permitida para o seu perfil.");
        return tipo.cast(u);
    }
}
