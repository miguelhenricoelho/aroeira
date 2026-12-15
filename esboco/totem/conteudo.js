// Textos fixos do totem.
export const EXAMES = [
  { id: 'coleta', nome: 'Coleta de sangue' },
  { id: 'ultrassom', nome: 'Ultrassom' },
  { id: 'raio-x', nome: 'Raio-x' },
  { id: 'eletro', nome: 'Eletrocardiograma' },
];

export const ATENDIMENTOS = [
  { id: 'normal', serie: 'N', nome: 'Normal', apoio: 'Para quem não tem prioridade.' },
  {
    id: 'preferencial',
    serie: 'P',
    nome: 'Preferencial',
    apoio: '60 anos ou mais, gestantes, lactantes, pessoas com criança de colo, com deficiência, com TEA, com mobilidade reduzida ou com obesidade.',
  },
  { id: 'especial', serie: 'P', nome: '80 anos ou mais', apoio: 'Prioridade especial, antes dos demais idosos.' },
  { id: 'doador', serie: 'P', nome: 'Doador de sangue', apoio: 'Com comprovante de doação de até 120 dias.' },
];

// Liga o resultado da ferramenta ao botão do totem.
export const RESULTADO_PARA_ATENDIMENTO = {
  especial: 'especial',
  preferencial: 'preferencial',
  doador: 'doador',
  normal: 'normal',
};
