package br.com.biblioteca.api.repository;

import br.com.biblioteca.api.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroRepository extends JpaRepository<Livro, Long> {

}
