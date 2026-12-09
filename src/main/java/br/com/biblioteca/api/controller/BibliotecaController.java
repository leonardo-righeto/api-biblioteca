package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.model.Biblioteca;
import br.com.biblioteca.api.model.Livro;
import br.com.biblioteca.api.repository.BibliotecaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bibliotecas")
public class BibliotecaController {

    @Autowired
    private BibliotecaRepository repository;

    @GetMapping
    public ResponseEntity<List<Biblioteca>> listar() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> cadastrar(@RequestBody @Valid Biblioteca biblioteca) {
        boolean nomeJaCadastrado = repository.existsByNome(biblioteca.getNome());
        boolean telefoneJaCadastrado = repository.existsByTelefone(biblioteca.getTelefone());
        boolean emailJaCadastrado = repository.existsByEmail(biblioteca.getEmail());

        if (nomeJaCadastrado || telefoneJaCadastrado || emailJaCadastrado) {
            return ResponseEntity.badRequest().body("Dados já cadastrados para outra biblioteca!");
        } else {
            repository.save(biblioteca);
            return ResponseEntity.ok().build();
        }
    }

    @GetMapping("/{idOuNome}/livros")
    public ResponseEntity<List<Livro>> listarLivros(@PathVariable String idOuNome) {
        try {
            Long id = Long.parseLong(idOuNome);
            List<Livro> livros = repository.getReferenceById(id).getLivros();
            return ResponseEntity.ok(livros);
        } catch (EntityNotFoundException enfe) {
            return ResponseEntity.notFound().build();
        } catch (NumberFormatException e) {
            try {
                List<Livro> livros = repository.findByNome(idOuNome).getLivros();
                return ResponseEntity.ok(livros);
            } catch (EntityNotFoundException enfe) {
                return ResponseEntity.notFound().build();
            }
        }
    }

    @PostMapping("/{idOuNome}/livros")
    @Transactional
    public ResponseEntity<String> cadastrarLivro(@PathVariable String idOuNome, @RequestBody @Valid Livro livro) {
        try {
            Long id = Long.parseLong(idOuNome);
            Biblioteca biblioteca = repository.getReferenceById(id);
            livro.setBiblioteca(biblioteca);
            livro.setEmprestado(false);
            biblioteca.getLivros().add(livro);
            repository.save(biblioteca);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException enfe) {
            return ResponseEntity.notFound().build();
        } catch (NumberFormatException nfe) {
            try {
                Biblioteca biblioteca = repository.findByNome(idOuNome);
                livro.setBiblioteca(biblioteca);
                livro.setEmprestado(false);
                biblioteca.getLivros().add(livro);
                repository.save(biblioteca);
                return ResponseEntity.ok().build();
            } catch (EntityNotFoundException enfe) {
                return ResponseEntity.notFound().build();
            }
        }
    }

}
