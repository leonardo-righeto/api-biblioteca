package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.model.Livro;
import br.com.biblioteca.api.repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/livros")
public class LivroController {

    @Autowired
    private LivroRepository repository;

    @GetMapping
    public ResponseEntity<List<Livro>> listarTodosDisponiveis() {
        List<Livro> livros = repository.findAll();
        List<Livro> disponiveis = new ArrayList<>();
        for (Livro livro : livros) {
            if (livro.getEmprestado() == false) {
                disponiveis.add(livro);
            }
        }
        return ResponseEntity.ok(disponiveis);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluir(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.ok().build();
    }

}
