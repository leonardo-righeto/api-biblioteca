package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.model.Emprestimo;
import br.com.biblioteca.api.model.StatusEmprestimo;
import br.com.biblioteca.api.repository.EmprestimoRepository;
import br.com.biblioteca.api.repository.LeitorRepository;
import br.com.biblioteca.api.repository.LivroRepository;
import br.com.biblioteca.api.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    @Autowired
    private EmprestimoRepository repository;

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private EmprestimoService emprestimoService;

    @GetMapping
    public ResponseEntity<List<Emprestimo>> listar() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    public ResponseEntity<String> solicitar(@RequestBody @Valid Emprestimo emprestimo) {
        emprestimoService.solicitar(emprestimo);
        return ResponseEntity.ok().build();
    }


    @PutMapping("/{id}/aprovar")
    @Transactional
    public ResponseEntity<String> aprovar(@PathVariable Long id) {
        Emprestimo emprestimo = repository.findById(id).get();
        emprestimo.setStatus(StatusEmprestimo.APROVADO);
        emprestimo.getLivro().setEmprestado(true);   // nova linha
        repository.save(emprestimo);

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom("biblioteca@email.com.br");
        email.setTo(emprestimo.getLeitor().getEmail());
        email.setSubject("Empréstimo aprovado");
        email.setText("Parabéns " + emprestimo.getLeitor().getNome() + "!\n\nSeu empréstimo do livro " + emprestimo.getLivro().getTitulo() + ", solicitado em " + emprestimo.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + ", foi aprovado.\nFavor entrar em contato com a biblioteca " + emprestimo.getLivro().getBiblioteca().getNome() + " para retirar o seu livro.");
        emailSender.send(email);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reprovar")
    @Transactional
    public ResponseEntity<String> reprovar(@PathVariable Long id, @RequestBody Map<String, String> corpo) {
        Emprestimo emprestimo = repository.findById(id).get();
        emprestimo.setStatus(StatusEmprestimo.REPROVADO);
        emprestimo.setJustificativaStatus(corpo.get("justificativa"));
        repository.save(emprestimo);

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom("biblioteca@email.com.br");
        email.setTo(emprestimo.getLeitor().getEmail());
        email.setSubject("Empréstimo reprovado");
        email.setText("Olá " + emprestimo.getLeitor().getNome() + "!\n\nInfelizmente seu empréstimo do livro " + emprestimo.getLivro().getTitulo() + ", solicitado em " + emprestimo.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + ", foi reprovado pela biblioteca " + emprestimo.getLivro().getBiblioteca().getNome() + " com a seguinte justificativa: " + emprestimo.getJustificativaStatus());
        emailSender.send(email);

        return ResponseEntity.ok().build();
    }

}
