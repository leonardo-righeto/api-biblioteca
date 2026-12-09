create table emprestimos(
    id bigint not null auto_increment,
    data_solicitacao timestamp not null,
    leitor_id bigint not null,
    livro_id bigint not null,
    observacao varchar(255) not null,
    status varchar(100) not null,
    justificativa_status varchar(255),
    primary key(id),
    constraint fk_emprestimos_leitor_id foreign key(leitor_id) references leitores(id),
    constraint fk_emprestimos_livro_id foreign key(livro_id) references livros(id)
);
