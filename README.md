# Camisa 10 — Santos

Site de relacionamento e e-commerce da Torcida Organizada Camisa 10. Feito em **Spring Boot + Thymeleaf + JdbcTemplate (DAO/Service) + PostgreSQL**, no mesmo padrão do projeto Cine-Latte.

## Estrutura
- `models/`: POJOs (`Associado`, `Produto`, `Pedido`...), enums, DAOs (JdbcTemplate) e Services
- `controllers/MainController`: todas as rotas (site, loja, carrinho, pagamento, login, admin)
- `resources/templates`: páginas Thymeleaf · `static/`: css, js e imagens
- `schema-postgresql.sql`: tabelas e os 3 produtos iniciais

## Variáveis de ambiente (Render > Environment)
| Variável | Exemplo |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://HOST:5432/NOME` (note o prefixo `jdbc:`) |
| `DATABASE_USERNAME` | usuário do PostgreSQL |
| `DATABASE_PASSWORD` | senha do PostgreSQL |
| `ADMIN_USUARIO` | usuário do administrador |
| `ADMIN_SENHA` | senha do administrador (troque o padrão!) |

## Deploy no Render
1. Crie um **PostgreSQL** gratuito no Render e copie host, banco, usuário e senha.
2. Crie um **Web Service** ligado ao repositório, **Runtime: Docker** (usa o `Dockerfile`).
3. Preencha as variáveis acima. O Render injeta `PORT` sozinho.
4. Rotas: `/` site · `/loja` · `/entrar` · `/associar` · `/admin/login`

## Observação sobre fotos
Fotos enviadas pelo painel ficam na pasta `./uploads`, que no plano gratuito do Render é apagada a cada novo deploy/reinício. Para fotos permanentes, use o campo de URL/caminho ou coloque a imagem em `static/images` e use `/images/arquivo.jpg`.
