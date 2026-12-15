// Som próprio da chamada: dois toques de madeira, sintetizados no navegador (sem arquivo pronto).
let contexto;

export function prepararSom() {
  contexto ??= new AudioContext();
  return contexto.resume();
}

export function somAtivo() {
  return Boolean(contexto) && contexto.state === 'running';
}

function toque(frequencia, inicio) {
  const agora = contexto.currentTime + inicio;
  const volume = contexto.createGain();
  volume.gain.setValueAtTime(0.0001, agora);
  volume.gain.exponentialRampToValueAtTime(0.5, agora + 0.008);
  volume.gain.exponentialRampToValueAtTime(0.0001, agora + 0.9);
  volume.connect(contexto.destination);

  // Fundamental + um parcial alto que some rápido: o timbre de madeira (marimba).
  [
    { razao: 1, ganho: 1, tipo: 'sine' },
    { razao: 3.9, ganho: 0.18, tipo: 'sine' },
  ].forEach(({ razao, ganho, tipo }) => {
    const oscilador = contexto.createOscillator();
    const parcial = contexto.createGain();
    oscilador.type = tipo;
    oscilador.frequency.value = frequencia * razao;
    parcial.gain.value = ganho;
    oscilador.connect(parcial).connect(volume);
    oscilador.start(agora);
    oscilador.stop(agora + 1);
  });
}

export function tocarChamada() {
  if (!somAtivo()) return;
  toque(784, 0);
  toque(587.3, 0.32);
}

/** Lê a senha em português: "Senha P, zero um três. Guichê dois." */
export function falarChamada(codigo, guiche) {
  if (!somAtivo() || !('speechSynthesis' in window)) return;
  const voz = speechSynthesis.getVoices().find((item) => item.lang?.toLowerCase().startsWith('pt-br'));
  if (!voz) return; // Plano B: sem voz em português, fica só o som.
  const [letra, ...digitos] = codigo;
  const fala = new SpeechSynthesisUtterance(`Senha ${letra}, ${digitos.join(' ')}. Guichê ${guiche}.`);
  fala.voice = voz;
  fala.lang = 'pt-BR';
  fala.rate = 0.9;
  setTimeout(() => speechSynthesis.speak(fala), 900);
}
