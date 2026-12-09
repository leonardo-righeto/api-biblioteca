package br.com.biblioteca.api.service;

import br.com.biblioteca.api.exception.RegraDeNegocioException;
import br.com.biblioteca.api.model.Emprestimo;
import br.com.biblioteca.api.model.Leitor;
import br.com.biblioteca.api.model.Livro;
import br.com.biblioteca.api.model.StatusEmprestimo;
import br.com.biblioteca.api.repository.EmprestimoRepository;
import br.com.biblioteca.api.repository.LeitorRepository;
import br.com.biblioteca.api.repository.LivroRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmprestimoService {

    @Autowired
    private EmprestimoRepository repository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private LeitorRepository leitorRepository;

    @Autowired
    private JavaMailSender emailSender;

    @Transactional
    public void solicitar(Emprestimo emprestimo) {
        Livro livro = livroRepository.findById(emprestimo.getLivro().getId()).get();
        Leitor leitor = leitorRepository.findById(emprestimo.getLeitor().getId()).get();

        if (livro.getEmprestado() == true) {
            throw new RegraDeNegocioException("Livro já emprestado!");
        } else {
            List<Emprestimo> emprestimos = repository.findAll();
            for (Emprestimo e : emprestimos) {
                if (e.getLeitor() == leitor && e.getStatus() == StatusEmprestimo.AGUARDANDO_AVALIACAO) {
                    throw new RegraDeNegocioException("Leitor já possui outra solicitação aguardando avaliação!");
                }
            }
            for (Emprestimo e : emprestimos) {
                if (e.getLivro() == livro && e.getStatus() == StatusEmprestimo.AGUARDANDO_AVALIACAO) {
                    throw new RegraDeNegocioException("Livro já está aguardando avaliação para ser emprestado!");
                }
            }

            int contador = 0;
            for (Emprestimo e : emprestimos) {
                if (e.getLeitor() == leitor && e.getStatus() == StatusEmprestimo.APROVADO) {
                    contador = contador + 1;
                }
                if (contador == 3) {
                    throw new RegraDeNegocioException("Leitor chegou ao limite máximo de 3 empréstimos!");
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

    }


}
