# Sistema de Gestão e Acompanhamento Social – Casa do Cristo Redentor

[![CI](https://github.com/Luttero07/gestao-social-casa-do-cristo-redentor/actions/workflows/ci.yml/badge.svg)](https://github.com/Luttero07/gestao-social-casa-do-cristo-redentor/actions/workflows/ci.yml)

MVP web para cadastro de beneficiários, registro de frequência, histórico de atendimentos e relatórios.

**Stack:** Java 21 · Spring Boot 3.5 (MVC, Data JPA, Validation, Security) · Thymeleaf 3.1 · MySQL · HTML5/CSS3/JS ES6 · JUnit 5 · Maven 3.9 (wrapper incluso).

## Como executar

### 1. Demonstração rápida (sem MySQL)
Usa banco H2 em memória com dados **fictícios** (apagados ao encerrar).

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```
Acesse http://localhost:8080 — usuário `admin`, senha `demo1234`.

### 2. Com MySQL (uso real)
Nesta máquina o MySQL 8.0 já está configurado:
- serviço do Windows **MySQL80**, início automático, ouvindo só em `127.0.0.1:3306` (config. em `C:\ProgramData\MySQL\MySQL Server 8.0\my.ini`);
- banco `gestao_social` (utf8mb4) e usuário `gestao_social`, com acesso **somente** a esse banco;
- credenciais em `config/application-local.properties` (lido automaticamente; fora do git). Senha do root em `config/mysql-root.local.txt` — guarde-a em local seguro e apague o arquivo.

```powershell
.\mvnw.cmd spring-boot:run
```
Entre com o usuário `admin` e a senha em `app.admin.password` do arquivo `config/application-local.properties`.
Depois: cadastre os **Projetos** reais e crie um acesso para cada funcionário em **Usuários**.

Em outra máquina: execute `scripts/criar-banco.sql` como root e copie `config/application-local.properties.exemplo`
para `config/application-local.properties`, preenchendo as senhas (ou use as variáveis `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_ADMIN_PASSWORD`).
### Testes
```powershell
.\mvnw.cmd test
```
Os testes usam H2 em memória (perfil `test`) e não exigem MySQL.

**Cobertura:** o mesmo comando gera o relatório do JaCoCo em `target/site/jacoco/index.html`
(a linha *Total* mostra o percentual de instruções cobertas).

## Deploy em produção e monitoramento
- **Hospedagem:** [Render](https://render.com) (plano gratuito), serviço web **Docker** criado a partir do `render.yaml` e do `Dockerfile`
  (build em 2 etapas, executa com usuário sem privilégios).
- **Banco:** MySQL gerenciado na [Aiven](https://aiven.io) (plano gratuito), conexão com SSL obrigatório.
- **Variáveis no painel do Render** (nunca no git):
  - `DB_URL`: `jdbc:mysql://HOST:PORTA/defaultdb?sslMode=REQUIRED&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8`
  - `DB_USER`, `DB_PASSWORD` e `APP_ADMIN_PASSWORD` (mínimo de 8 caracteres).
- **Monitoramento:** o Spring Boot Actuator expõe somente `GET /actuator/health`, público e sem detalhes internos.
  - Responde `{"status":"UP"}` (HTTP 200).
  - Responde HTTP 503 se a aplicação ou o banco falharem.
  - O Render usa esse endpoint como *health check* e reinicia o serviço se ele parar de responder.
  - O **UptimeRobot** consulta o mesmo endpoint a cada 5 minutos e envia alerta por e-mail em caso de queda (*downtime*).
    Isso também evita que o serviço gratuito "durma".
- **CI:** além dos testes, a pipeline constrói a imagem Docker do deploy.

## Arquitetura (MVC monolítico)

```
src/main/java/br/org/casadocristoredentor/gestaosocial/
├── model/        Entidades JPA (Beneficiario, ProjetoSocial, RegistroFrequencia, Usuario)
├── repository/   Spring Data JPA (consultas parametrizadas, paginação, projeções leves)
├── service/      Regras de negócio e validações (duplicidade, datas, telefone, projeto ativo…)
├── controller/   Recebe requisições, chama os services e escolhe a view
├── dto/          Objetos de formulário (Bean Validation) e de relatório
└── config/       Segurança, administrador inicial e dados de demonstração (perfil demo)
src/main/resources/templates/   Views Thymeleaf (layout, login, painel, beneficiários, frequência, relatórios)
src/main/resources/static/      CSS e JavaScript
```

## Telas
| Tela | Rota |
|---|---|
| Login | `/login` |
| Painel (Tela 1) | `/` |
| Cadastro / edição de beneficiário (Tela 2) | `/beneficiarios/novo`, `/beneficiarios/{id}/editar` |
| Registro de frequência (Tela 2) | `/frequencia/novo` |
| Confirmação + ficha + histórico (Tela 3) | `/beneficiarios/{id}` |
| Listagem / pesquisa (Tela 3) | `/beneficiarios` |
| Histórico de frequência | `/frequencia/historico` |
| Relatórios | `/relatorios` |
| Projetos e Usuários (somente administrador) | `/projetos`, `/usuarios` |

## Segurança e LGPD
- Autenticação por formulário (Spring Security); todas as rotas exigem login.
- Perfis `ADMIN` (gerencia projetos e usuários) e `FUNCIONARIO`.
- Senhas com hash **BCrypt**; proteção **CSRF** em todos os formulários; Content-Security-Policy restritiva.
- Consultas via JPA/JPQL parametrizadas (sem SQL concatenado).
- Coleta mínima de dados; cada registro de frequência guarda quem o realizou.
- Beneficiários são **inativados**, não apagados, preservando o histórico.
- Sessão expira em 30 minutos (`SESSION_TIMEOUT`).

## Acessibilidade
Contraste ≥ 4,5:1, botões ≥ 44×44 px, foco visível, link "pular para o conteúdo", rótulos associados,
mensagens de erro por campo com resumo navegável, alertas com texto + símbolo + cor, unidades em `rem`
(ampliação até 200%), layout responsivo e navegação completa por teclado.

**Barra de acessibilidade** (topo de todas as telas): botões **A− / A / A+** (texto de 100% a 200%) e **Alto contraste**
(fundo preto, texto branco e destaques em amarelo, contraste ≥ 7:1 – WCAG AAA). A preferência fica salva no navegador.
Contribui para o **ODS 10 – Redução das desigualdades (meta 10.2)**: inclusão de funcionários com baixa visão ou
pouca familiaridade digital no atendimento a pessoas em situação de vulnerabilidade.

## Regras configuráveis e pendências a validar com a instituição
| Pendência | Solução provisória | Configuração |
|---|---|---|
| Telefone é obrigatório? | Opcional (validado se preenchido) | `APP_TELEFONE_OBRIGATORIO=true/false` |
| Critério de duplicidade | Mesmo nome (sem acentos/maiúsculas) + mesma data de nascimento | Regra em `BeneficiarioService` |
| Beneficiário em mais de um projeto | Um projeto por beneficiário; a frequência pode ser lançada em outro projeto | — |
| Campos adicionais (responsável, endereço, documentos…) | Não incluídos (coleta mínima – LGPD) | — |
| Prazo de retenção dos dados (LGPD) | Não definido; registros apenas inativados | — |
| Meta de desempenho | A definir com o representante | — |
| Itens por página | 20 | `APP_TAMANHO_PAGINA` |

Fora do escopo do MVP: app mobile nativo, integrações externas, envio de mensagens, exportação em PDF, módulos financeiros.
