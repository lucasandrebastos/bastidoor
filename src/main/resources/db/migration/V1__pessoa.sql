create table pessoa (
    id             bigint generated always as identity primary key,
    nome_artistico text not null check (char_length(nome_artistico) <= 100),
    nome_real      text,
    estilos        text[] not null default '{}',
    criado_em      timestamptz not null default now(),
    atualizado_em  timestamptz not null default now(),
    check (estilos <@ array['HOUSE', 'TECHNO', 'ACID_HOUSE', 'PROGRESSIVE_HOUSE', 'ELECTRO', 'BREAKBEAT','TRANCE', 'MINIMAL', 'DISCO', 'TECH_HOUSE', 'EXPERIMENTAL', 'OUTROS' ]::text[])
);
create index pessoa_estilos_idx on pessoa using gin (estilos);