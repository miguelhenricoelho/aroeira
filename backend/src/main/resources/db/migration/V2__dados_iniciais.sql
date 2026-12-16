-- Unidade real e unidade isolada do modo demonstração.
insert into unidade (slug, nome, demonstracao) values
    ('aroeira', 'Clínica Aroeira Diagnósticos', false),
    ('demo', 'Clínica Aroeira (demonstração)', true);

-- Segunda a sexta, 6h às 17h, com pico até 9h. Sábado, 6h às 11h.
insert into horario_funcionamento (unidade_id, dia_semana, abre, fecha, pico_ate)
select u.id, d.dia, time '06:00', time '17:00', time '09:00'
from unidade u cross join (values (1), (2), (3), (4), (5)) as d (dia);

insert into horario_funcionamento (unidade_id, dia_semana, abre, fecha, pico_ate)
select u.id, 6, time '06:00', time '11:00', time '09:00'
from unidade u;

insert into servico (unidade_id, codigo, nome, ordem)
select u.id, s.codigo, s.nome, s.ordem
from unidade u cross join (values
    ('coleta', 'Coleta de sangue', 1),
    ('ultrassom', 'Ultrassom', 2),
    ('raio-x', 'Raio-x', 3),
    ('eletrocardiograma', 'Eletrocardiograma', 4)
) as s (codigo, nome, ordem);

-- O guichê 1 fica marcado como preferencial; a marca só vale no modo "Guichê preferencial".
insert into guiche (unidade_id, numero, preferencial)
select u.id, g.numero, g.numero = 1
from unidade u cross join (values (1), (2), (3)) as g (numero);
