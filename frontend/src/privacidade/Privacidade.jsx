import { usarTitulo } from '../publico/usarTitulo.js';
import './privacidade.css';

/** Política de privacidade: o que o sistema guarda, por quanto tempo e por quê (LGPD). */
export default function Privacidade() {
  usarTitulo('Política de privacidade · Aroeira');
  return (
    <main className="privacidade container">
      <h1>Política de privacidade</h1>
      <p className="privacidade__resumo">
        O sistema de senhas da Aroeira foi feito para não precisar saber quem você é. Ele não pede nome, CPF, telefone
        nem documento.
      </p>

      <h2>O que a senha guarda</h2>
      <ul>
        <li>O código da senha (como N041) e o dia em que ela foi emitida.</li>
        <li>Os exames que você marcou no totem.</li>
        <li>
          O tipo de atendimento: normal, preferencial, 80 anos ou mais ou doador de sangue. O motivo da prioridade não
          é guardado.
        </li>
        <li>Os horários de emissão, chamada, atendimento e conclusão, e o guichê que atendeu.</li>
      </ul>

      <h2>Para que serve</h2>
      <p>
        Para organizar a fila na ordem da lei, mostrar no seu celular quanto falta e calcular a espera. Os horários,
        sem nenhum dado pessoal, também viram os relatórios da clínica.
      </p>

      <h2>O link do seu celular</h2>
      <p>
        O QR do ticket leva a um endereço com um código aleatório e difícil de adivinhar. Quem tiver esse endereço vê
        só a senha, a posição e o guichê.
      </p>

      <h2>Ferramenta de prioridade</h2>
      <p>As respostas da ferramenta “Tenho direito à fila preferencial?” ficam só na sua tela e não são enviadas.</p>

      <h2>Mapa e WhatsApp</h2>
      <p>
        O mapa do Google só carrega quando você toca em “Ver mapa”, porque o Google pode gravar cookies. Os botões de
        WhatsApp abrem uma conversa com a recepção; o que você escrever lá segue as regras do WhatsApp.
      </p>

      <h2>Equipe</h2>
      <p>
        A área da equipe guarda nome, e-mail e papel de quem trabalha na recepção, e um registro das mudanças feitas na
        administração.
      </p>

      <h2>Contato</h2>
      <p>
        Dúvidas sobre os seus dados: <a href="mailto:contato@aroeira.fake">contato@aroeira.fake</a>.
      </p>
    </main>
  );
}
