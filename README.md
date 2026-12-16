# Aroeira · sistema de senhas em tempo real

Sistema de fila de atendimento para a **Clínica Aroeira Diagnósticos**, uma clínica de exames em Fortaleza (cliente fictício, projeto de portfólio).

O paciente tira a senha num totem de toque, aponta o celular para o QR do ticket e acompanha de onde estiver quantas pessoas faltam e quanto tempo deve esperar. A recepção chama pelo guichê, o painel da TV anuncia com som e voz, e a prioridade segue a lei: quem tem 80 anos ou mais vem antes dos demais idosos, e doadores de sangue vêm depois dos outros grupos preferenciais.

![CI](https://github.com/miguelhenricoelho/aroeira/actions/workflows/ci.yml/badge.svg)

## Telas

| Endereço | Para quem | O que faz |
| --- | --- | --- |
| `/` e `/nossa-historia` | Pacientes | Site da clínica com a fila de agora, a ferramenta "Tenho direito à fila preferencial?", mapa e WhatsApp |
| `/totem` | Recepção (totem 1080 × 1920) | Escolha do exame e do atendimento; imprime o ticket com QR e código |
| `/s/{token}` e `/acompanhar` | Pacientes, no celular | Posição, espera estimada e "sua vez", atualizados em tempo real |
| `/tv` | TV da recepção (1920 × 1080) | Senha e guichê legíveis a 8 m, últimas chamadas, som próprio e voz em português |
| `/equipe` | Equipe | Entrada com duas senhas: a da área (compartilhada) e o login pessoal |
| `/equipe/guiche` | Atendentes | Chamar, rechamar, iniciar, finalizar e marcar ausente, com atalhos de teclado |
| `/equipe/admin` | Administração | Regra de prioridade, relatórios com CSV, guichês, equipe e senha da área |
| `/demo` | Quem quer testar | Totem, guichê e TV lado a lado, sem login, com simulador (1×, 5×, 20×) e "pico das 6h" |
| `/api/docs` | Desenvolvedores | Documentação da API (Swagger) |

**A folha da vez:** a folha do logo da clínica é o indicador da fila. Cada folíolo é uma pessoa antes de você, e o da ponta é você.

## Como a fila funciona

- **Chamada atômica.** O guichê só pede "chamar próxima"; o servidor escolhe e trava a senha com `SELECT … FOR UPDATE SKIP LOCKED`. Dois guichês clicando juntos recebem senhas diferentes, e o teste de concorrência prova isso com 10 guichês disputando 80 senhas.
- **Prioridade pela lei.** Duas filas (N e P). Na P, a ordem é: 80 anos ou mais, depois os demais grupos da Lei 10.048/2000, e por último os doadores de sangue. Modo **imediato** (padrão: qualquer guichê chama a P antes da N) ou **guichê preferencial** (os comuns chamam 1 P a cada X normais quando a fila P passa de Y).
- **Estimativa em faixa** ("de 15 a 20 min"), calculada pelo ritmo real das últimas 2 horas.
- **Numeração diária** por série (N001, P001), no fuso de Fortaleza.
- **LGPD:** a senha não guarda nome nem documento. O sistema guarda só o nível de prioridade, nunca o motivo.

## Stack

| Parte | Tecnologia |
| --- | --- |
| Back-end | Java 25 + Spring Boot 4.2, API REST, WebSocket (STOMP), Spring Security com JWT (acesso na memória, renovação em cookie HttpOnly) |
| Banco | PostgreSQL 16, Spring Data JPA e migrations com Flyway |
| Front-end | React 19 + Vite, React Router, STOMP.js |
| Testes | JUnit 5, MockMvc, Testcontainers, teste de concorrência, WebSocket, Vitest e Playwright (ponta a ponta) |
| CI | GitHub Actions: back, front e o teste de ponta a ponta no navegador, com o back e o banco de verdade |

## Rodar na sua máquina

Precisa de **Java 25**, **Node 22** e **Docker**.

```bash
# 1. Banco e back (copie .env.example para .env e troque os valores)
cp .env.example .env
docker compose up --build

# 2. Front (em outro terminal)
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173`. Sem Docker para o back, dá para usar o perfil de desenvolvimento com um PostgreSQL local:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Testes

```bash
cd backend && ./mvnw verify      # precisa do Docker (Testcontainers)
cd frontend && npm test          # Vitest
```

## Variáveis de ambiente do back

| Variável | Para quê |
| --- | --- |
| `AROEIRA_BANCO_URL`, `AROEIRA_BANCO_USUARIO`, `AROEIRA_BANCO_SENHA` | Conexão com o PostgreSQL (JDBC) |
| `AROEIRA_JWT_SEGREDO` | Segredo dos tokens, com pelo menos 32 caracteres |
| `AROEIRA_ORIGENS` | Endereços do front que podem abrir o WebSocket |
| `AROEIRA_ADMIN_EMAIL`, `AROEIRA_ADMIN_SENHA`, `AROEIRA_SENHA_DA_AREA` | Primeiro acesso: criados só se ainda não existirem |
| `AROEIRA_COOKIES_SEGUROS` | `true` em produção (HTTPS) |

Nenhum segredo fica no código: o `.env` está no `.gitignore`.

## Decisões de design

- **Paleta:** verde da aroeira e tons de terra, sem o azul hospitalar.
- **Tipografia:** Atkinson Hyperlegible Next, desenhada para quem enxerga pouco, em todos os números e senhas; Literata nos títulos.
- **Acessibilidade:** texto corrido de 18 a 19 px e nada abaixo de 16 px, porque boa parte do público é idosa.
- O esboço aprovado está na pasta `esboco/`.

## Créditos das fotos

Fotos da [Pexels](https://www.pexels.com), de uso livre: Atelier Creative (galhos de aroeira), Sofia Nunez (folhas de aroeira), Edward Jenner e Becca Correia (retratos ilustrativos da equipe fictícia).

## Autor

Miguel Henriques Coelho · [LinkedIn](https://www.linkedin.com/in/miguel-henriques-coelho-05686b3a7)
