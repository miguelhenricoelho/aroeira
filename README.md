# Aroeira · sistema de senhas em tempo real

Sistema de fila de atendimento para a **Clínica Aroeira Diagnósticos**, uma clínica de exames em Fortaleza (cliente fictício, projeto de portfólio).

O paciente tira a senha num totem de toque, aponta o celular para o QR do ticket e acompanha de onde estiver quantas pessoas faltam e quanto tempo deve esperar. A recepção chama pelo guichê, o painel da TV anuncia com som e voz, e a prioridade segue a lei: quem tem 80 anos ou mais vem antes dos demais idosos, e doadores de sangue vêm depois dos outros grupos preferenciais.

> **Status:** esboço navegável pronto (pasta `esboco/`). A construção do back-end em Java e do front-end em React está em andamento.

## O que já dá para ver (esboço)

| Tela | O que mostra |
| --- | --- |
| Início | A promessa ("você sabe quanto falta"), o movimento da recepção, a ferramenta "Tenho direito à fila preferencial?", mapa que só carrega no clique e WhatsApp com mensagem pronta |
| Nossa história | A origem do nome: a aroeira da calçada que virou o endereço da clínica |
| Página do celular | A senha, a posição na fila e a estimativa, nos estados na fila, faltam 2, sua vez e ausente |
| Totem (1080 × 1920) | Escolha do exame e do atendimento, senha com QR e código para acompanhar |
| Painel da TV (1920 × 1080) | Senha e guichê legíveis a 8 m, últimas chamadas, som próprio e voz em português |
| Guichê | Chamar, rechamar, iniciar, finalizar e marcar ausente, com atalhos de teclado |

**A folha da vez:** a folha do logo da clínica é o indicador da fila. Cada folíolo é uma pessoa antes de você, e o da ponta é você.

### Rodar o esboço

```bash
cd esboco
npm install
npm run dev
```

Abra `http://localhost:5173/esboco/esboco.html`: a página lista todas as telas e estados.

## Stack do sistema (em construção)

| Parte | Tecnologia |
| --- | --- |
| Back-end | Java 25 + Spring Boot 4.2, API REST, WebSocket (STOMP), Spring Security com JWT |
| Banco | PostgreSQL, Spring Data JPA e migrations com Flyway |
| Front-end | React + Vite |
| Testes | JUnit 5, MockMvc, Testcontainers, teste de concorrência (nenhuma senha repetida nem pulada com vários guichês ao mesmo tempo) e Vitest |
| Documentação da API | springdoc-openapi (Swagger) |

## Decisões de design

- **Paleta:** verde da aroeira e tons de terra, sem o azul hospitalar.
- **Tipografia:** Atkinson Hyperlegible Next, desenhada para quem enxerga pouco, em todos os números e senhas; Literata nos títulos.
- **Acessibilidade:** texto corrido de 18 a 19 px e nada abaixo de 16 px, porque boa parte do público é idosa.
- **LGPD:** a senha não pede nome nem documento. O sistema guarda só o nível de prioridade, nunca o motivo (gestante, deficiência etc.).

## Créditos das fotos

Fotos da [Pexels](https://www.pexels.com), de uso livre: Atelier Creative (galhos de aroeira), Sofia Nunez (folhas de aroeira), Edward Jenner e Becca Correia (retratos ilustrativos da equipe fictícia).

## Autor

Miguel Henriques Coelho · [LinkedIn](https://www.linkedin.com/in/miguel-henriques-coelho-05686b3a7)
