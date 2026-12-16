package br.edu.campuslab.dominio;

import java.time.*;
import java.util.*;

final class Texto {
    static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " é obrigatório.");
        return valor.trim();
    }
}
