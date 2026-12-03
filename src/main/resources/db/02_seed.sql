INSERT INTO usuarios (nome, matricula, email, tipo) VALUES
    ('Maria Fernanda Lima', '202311001', 'maria.lima@academico.ifpb.edu.br', 'ALUNO'),
    ('João Pedro Alves',   '202311002', 'joao.alves@academico.ifpb.edu.br', 'ALUNO'),
    ('Ana Beatriz Rocha',  '202311003', 'ana.rocha@academico.ifpb.edu.br',  'ALUNO'),
    ('Carlos Henrique Sousa', 'P1001', 'carlos.sousa@ifpb.edu.br', 'PROFESSOR');

INSERT INTO livros (titulo, autor, isbn, ano_publicacao, quantidade_total, quantidade_disponivel) VALUES
    ('Use a Cabeça! Java', 'Kathy Sierra', '9788576081739', 2007, 3, 3),
    ('Código Limpo', 'Robert C. Martin', '9788576082675', 2009, 2, 2),
    ('Sistemas de Banco de Dados', 'Ramez Elmasri', '9788543025001', 2018, 2, 2),
    ('Entendendo Algoritmos', 'Aditya Bhargava', '9788575225639', 2017, 1, 1),
    ('Engenharia de Software', 'Ian Sommerville', '9788543024974', 2018, 2, 2);
