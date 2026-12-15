import QRCode from 'qrcode';
import './qr.css';

// Gera o QR em SVG e tira as cores fixas da biblioteca: quem pinta é o CSS, com os tokens.
export async function desenharQr(endereco) {
  const svg = await QRCode.toString(endereco, { type: 'svg', margin: 0, errorCorrectionLevel: 'M' });
  return svg
    .replace('<svg ', '<svg class="qr" role="img" aria-label="QR para acompanhar a senha pelo celular" ')
    .replace(/<path fill="#[0-9a-f]{6}"/i, '<path class="qr__fundo"')
    .replace(/<path stroke="#[0-9a-f]{6}"/i, '<path class="qr__modulos"');
}
