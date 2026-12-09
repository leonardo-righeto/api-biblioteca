package br.com.biblioteca.api.controller;

import br.com.biblioteca.api.model.Emprestimo;
import br.com.biblioteca.api.model.Leitor;
import br.com.biblioteca.api.model.Livro;
import br.com.biblioteca.api.model.StatusEmprestimo;
import br.com.biblioteca.api.repository.EmprestimoRepository;
import br.com.biblioteca.api.repository.LeitorRepository;
import br.com.biblioteca.api.repository.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    @Autowired
    private EmprestimoRepository repository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private LeitorRepository leitorRepository;

    @Autowired
    private JavaMailSender emailSender;

    @GetMapping
    public ResponseEntity<List<Emprestimo>> listar() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<String> solicitar(@RequestBody @Valid Emprestimo emprestimo) {
        Livro livro = livroRepository.findById(emprestimo.getLivro().getId()).get();
        Leitor leitor = leitorRepository.findById(emprestimo.getLeitor().getId()).get();

        if (livro.getEmprestado() == true) {
            return ResponseEntity.badRequest().body("Livro já está emprestado!");
        } else {
            List<Emprestimo> emprestimos = repository.findAll();
            for (Emprestimo e : emprestimos) {
                if (e.getLeitor() == leitor && e.getStatus() == StatusEmprestimo.AGUARDANDO_AVALIACAO) {
                    return ResponseEntity.badRequest().body("Leitor já possui outra solicitação aguardando avaliação!");
                }
            }
            for (Emprestimo e : emprestimos) {
                if (e.getLivro() == livro && e.getStatus() == StatusEmprestimo.AGUARDANDO_AVALIACAO) {
                    return ResponseEntity.badRequest().body("Livro já está aguardando avaliação para ser emprestado!");
                }
            }

            int contador = 0;
            for (Emprestimo e : emprestimos) {
                if (e.getLeitor() == leitor && e.getStatus() == StatusEmprestimo.APROVADO) {
                    contador = contador + 1;
                }
                if (contador == 3) {
                    return ResponseEntity.badRequest().body("Leitor chegou ao limite máximo de 3 empréstimos!");
                }
            }
        }

        emprestimo.setLeitor(leitor);
        emprestimo.setLivro(livro);
        emprestimo.setData(LocalDateTime.now());
        emprestimo.setStatus(StatusEmprestimo.AGUARDANDO_AVALIACAO);
        repository.save(emprestimo);

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom("biblioteca@email.com.br");
        email.setTo(emprestimo.getLivro().getBiblioteca().getEmail());
        email.setSubject("Solicitação de empréstimo");
        email.setText("Olá " + emprestimo.getLivro().getBiblioteca().getNome() + "!\n\nUma solicitação de empréstimo foi registrada hoje para o livro: " + emprestimo.getLivro().getTitulo() + ". \nFavor avaliar para aprovação ou reprovação.");
        emailSender.send(email);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/aprovar")
    @Transactional
    public ResponseEntity<String> aprovar(@PathVariable Long id) {
        Emprestimo emprestimo = repository.findById(id).get();
        emprestimo.setStatus(StatusEmprestimo.APROVADO);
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
