package br.upe.armazenar;

import br.upe.model.Tarefa;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorTarefasJSON {

    private static final String NOME_ARQUIVO = "tarefas.json";
    private final ObjectMapper mapper;

    public GerenciadorTarefasJSON() {

        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public static class DadosTarefas {
        private List<Tarefa> ativas = new ArrayList<>();
        private List<Tarefa> finalizadas = new ArrayList<>();

        public DadosTarefas() {}

        public DadosTarefas(List<Tarefa>ativas, List<Tarefa> finalizadas) {
            this.ativas = ativas;
            this.finalizadas = finalizadas;
        }

        public List<Tarefa> getAtivas() {
            return ativas;
        }

        public void setAtivas(List<Tarefa> ativas) {
            this.ativas = ativas;
        }

        public List<Tarefa> getFinalizadas() {
            return finalizadas;
        }

        public void setFinalizadas(List<Tarefa> finalizadas) {
            this.finalizadas = finalizadas;
        }
    }

    public void salvar(List<Tarefa> ativas, List<Tarefa> finalizadas) {
        try {
            DadosTarefas dados = new DadosTarefas(ativas, finalizadas);
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(NOME_ARQUIVO), dados);
        } catch (IOException e) {
            System.err.println("Erro ao salvar tarefas " + e.getMessage());
        }
    }

    public DadosTarefas carregar() {
        File arquivo = new File(NOME_ARQUIVO);
        if (!arquivo.exists()) {
            return new DadosTarefas();
        }
        try {
            return mapper.readValue(arquivo, DadosTarefas.class);
        } catch (IOException e) {
            System.err.println("Erro ao carregar tarefas " + e.getMessage());
            return new DadosTarefas();
        }
    }
}
