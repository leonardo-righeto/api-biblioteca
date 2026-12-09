create table livros(
    id bigint not null auto_increment,
    genero varchar(100) not null,
    titulo varchar(100) not null,
    autor varchar(100) not null,
    ano_publicacao int not null,
    paginas int not null,
    biblioteca_id bigint not null,
    emprestado boolean not null,
    primary key(id),
    constraint fk_livros_biblioteca_id foreign key(biblioteca_id) references bibliotecas(id)
);
