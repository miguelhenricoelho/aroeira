import { useMemo } from 'react';
import QRCode from 'qrcode';
import './qr.css';

/** Desenha o QR com os módulos da biblioteca; as cores vêm do CSS, com os tokens. */
export default function QrCode({ endereco, rotulo = 'QR para acompanhar a senha pelo celular' }) {
  const { tamanho, caminho } = useMemo(() => {
    const { modules } = QRCode.create(endereco, { errorCorrectionLevel: 'M' });
    const partes = [];
    for (let linha = 0; linha < modules.size; linha += 1) {
      for (let coluna = 0; coluna < modules.size; coluna += 1) {
        if (modules.get(linha, coluna)) partes.push(`M${coluna} ${linha}h1v1h-1z`);
      }
    }
    return { tamanho: modules.size, caminho: partes.join('') };
  }, [endereco]);

  return (
    <svg className="qr" role="img" aria-label={rotulo} viewBox={`0 0 ${tamanho} ${tamanho}`} shapeRendering="crispEdges">
      <rect className="qr__fundo" width={tamanho} height={tamanho} />
      <path className="qr__modulos" d={caminho} />
    </svg>
  );
}
