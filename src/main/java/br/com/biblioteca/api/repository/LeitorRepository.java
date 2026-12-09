package br.com.biblioteca.api.repository;

import br.com.biblioteca.api.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    boolean existsByTelefone(String telefone);

    boolean existsByEmail(String email);

}
