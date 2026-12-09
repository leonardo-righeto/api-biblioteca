package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.model.Leitor;
import br.com.biblioteca.api.repository.LeitorRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leitores")
public class LeitorController {

    @Autowired
    private LeitorRepository repository;

    @GetMapping
    public ResponseEntity<List<Leitor>> listar() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> cadastrar(@RequestBody @Valid Leitor leitor) {
        boolean telefoneJaCadastrado = repository.existsByTelefone(leitor.getTelefone());
        boolean emailJaCadastrado = repository.existsByEmail(leitor.getEmail());

        if (telefoneJaCadastrado || emailJaCadastrado) {
            return ResponseEntity.badRequest().body("Dados já cadastrados para outro leitor!");
        } else {
            repository.save(leitor);
            return ResponseEntity.ok().build();
        }
    }

    @PutMapping
    @Transactional
    public ResponseEntity<String> atualizar(@RequestBody @Valid Leitor leitor) {
        repository.save(leitor);
        return ResponseEntity.ok().build();
    }

}
