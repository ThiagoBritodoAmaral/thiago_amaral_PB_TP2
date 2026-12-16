package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

public class ResponsavelLaboratorio extends Usuario {
    public ResponsavelLaboratorio(String matricula, String nome, String email, boolean ativo) {
        super(matricula, nome, email, ativo);
    }
    @Override public String getFuncao() { return "RESPONSAVEL"; }
    @Override public boolean podeConsultar(Emprestimo e) { return true; }
}
