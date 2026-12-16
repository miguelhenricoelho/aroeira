import './moldura.css';

/** Foto com largura e altura reservadas, para a página não pular quando a imagem carrega. */
export default function Moldura({ foto, alt, largura, altura, posicao = '50% 50%', prioridade = false, classe = '' }) {
  return (
    <figure className={`moldura moldura--foto ${classe}`}>
      <img
        src={foto}
        alt={alt}
        width={largura}
        height={altura}
        loading={prioridade ? 'eager' : 'lazy'}
        fetchPriority={prioridade ? 'high' : 'auto'}
        decoding="async"
        style={{ objectPosition: posicao }}
      />
    </figure>
  );
}
