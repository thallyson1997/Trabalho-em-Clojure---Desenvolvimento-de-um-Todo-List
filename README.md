# Todo List - Clojure/ClojureScript

**Aluno:** [Seu Nome Completo Aqui]

**Disciplina:** Paradigmas de Linguagens de Programação

**Atividade:** Trabalho Individual em Clojure - Desenvolvimento de um Todo List

## 📋 Descrição

Este projeto é uma aplicação full-stack de gerenciamento de tarefas (Todo List) desenvolvida como parte da Unidade 2 do curso. A aplicação demonstra os conceitos do paradigma funcional utilizando Clojure no backend e ClojureScript no frontend.

O projeto implementa uma arquitetura moderna com:
- **Backend:** API REST com Clojure, Jetty, Reitit e persistência SQLite
- **Frontend:** Interface reativa com ClojureScript e Reagent
- **Banco de Dados:** SQLite para persistência de dados
- **Build:** Shadow-CLJS para compilação do frontend

## 🔗 Tutorial Original

Este projeto foi desenvolvido seguindo o tutorial oficial:

[Tutorial Clojure/ClojureScript: Construindo uma Aplicação Persistente e Reativa](https://profsergiocosta.notion.site/Tutorial-Clojure-ClojureScript-Construindo-uma-Aplica-o-Persistente-e-Reativa-2a5cce975093807aa9f0f0cb0cf69645)

## 🚀 Tecnologias Utilizadas

### Backend
- **Clojure 1.11.1** - Linguagem funcional sobre a JVM
- **Ring** - Biblioteca para servidores web
- **Jetty** - Servidor HTTP
- **Reitit** - Roteamento de requisições HTTP
- **next.jdbc** - Biblioteca para acesso a banco de dados
- **SQLite** - Banco de dados relacional leve

### Frontend
- **ClojureScript** - Clojure compilado para JavaScript
- **Reagent 1.2.0** - Interface reativa baseada em React
- **Shadow-CLJS** - Ferramenta de build para ClojureScript
- **cljs-ajax** - Biblioteca para requisições HTTP

## 📦 Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

1. **Java JDK 11 ou superior**
   - Verifique com: `java -version`
   - Download: https://adoptium.net/

2. **Clojure CLI Tools**
   - Verifique com: `clj --version`
   - Instalação Windows: https://clojure.org/guides/install_clojure#_windows
   - Use o instalador MSI oficial

3. **Node.js e npm**
   - Verifique com: `node --version` e `npm --version`
   - Download: https://nodejs.org/ (versão LTS recomendada)

## 🔧 Instalação

1. **Clone o repositório:**
   ```bash
   git clone <URL_DO_SEU_REPOSITORIO>
   cd Projeto
   ```

2. **Instale as dependências do frontend:**
   ```bash
   npm install
   ```

## ▶️ Como Rodar

A aplicação consiste em dois servidores que precisam rodar simultaneamente:

### 1. Iniciar o Backend (Terminal 1)

No terminal, execute:

```bash
clj -M:run
```

O backend estará disponível em: `http://localhost:3000`

**Saída esperada:**
```
Initializing database...
Starting server on port 3000...
Server started! API available at http://localhost:3000/api/todos
```

### 2. Iniciar o Frontend (Terminal 2)

Em outro terminal (deixe o primeiro rodando), execute:

```bash
npx shadow-cljs watch app
```

Aguarde a mensagem `[:app] Build completed` e então acesse: `http://localhost:8280`

**Saída esperada:**
```
shadow-cljs - server version: 2.25.8 running at http://localhost:9630
shadow-cljs - nREPL server started on port 9631
[:app] Configuring build.
[:app] Compiling ...
[:app] Build completed. (XX files, X compiled, X warnings, XX.XXs)
```

### 3. Acessar a Aplicação

Abra seu navegador e acesse:
```
http://localhost:8280
```

## 🎯 Funcionalidades

A aplicação Todo List possui as seguintes funcionalidades:

- ✅ **Adicionar tarefas** - Digite uma tarefa e clique em "Adicionar" ou pressione Enter
- ✅ **Marcar como concluída** - Clique no checkbox para marcar/desmarcar tarefas
- ✅ **Deletar tarefas** - Clique no botão "Deletar" para remover tarefas
- ✅ **Persistência** - Todas as tarefas são salvas no banco de dados SQLite
- ✅ **Interface reativa** - A interface atualiza automaticamente após cada operação

## 📁 Estrutura do Projeto

```
Projeto/
├── .gitignore                  # Arquivos ignorados pelo Git
├── deps.edn                    # Dependências do backend (Clojure)
├── shadow-cljs.edn            # Configuração do build do frontend
├── package.json               # Dependências do frontend (npm)
├── todos.db                   # Banco de dados SQLite (gerado automaticamente)
├── public/
│   └── index.html            # Página HTML principal
└── src/
    ├── backend/
    │   └── core.clj          # Servidor backend e API REST
    └── frontend/
        └── core.cljs         # Interface frontend com Reagent
```

## 🔌 API Endpoints

O backend expõe os seguintes endpoints REST:

- `GET /api/todos` - Lista todas as tarefas
- `POST /api/todos` - Cria uma nova tarefa
  - Body: `{"text": "Texto da tarefa"}`
- `PUT /api/todos/:id/toggle` - Alterna o status de conclusão de uma tarefa
- `DELETE /api/todos/:id` - Remove uma tarefa

## 📝 Histórico de Commits

O desenvolvimento seguiu uma abordagem incremental, conforme evidenciado pelos commits:

1. ✅ `feat: setup inicial do projeto com .gitignore`
2. ✅ `feat: implementa servidor 'Hello World' com Jetty e Reitit`
3. ✅ `feat: implementa API REST de 'todos' com banco em memória`
4. ✅ `feat: implementa UI do frontend com estado local (sem API)`
5. ✅ `feat: conecta frontend com API do backend (CORS corrigido)`
6. ✅ `refactor(db): substitui banco em memória por persistência SQLite`
7. ✅ `feat(crud): implementa funcionalidades de toggle e delete`

## 🐛 Troubleshooting

### Problema: "Port 3000 already in use"
**Solução:** Outro processo está usando a porta 3000. Finalize-o ou modifique a porta em `src/backend/core.clj`.

### Problema: "Port 8280 already in use"
**Solução:** Outro processo está usando a porta 8280. Finalize-o ou modifique a porta em `shadow-cljs.edn`.

### Problema: Frontend não conecta com o backend
**Solução:** Verifique se:
1. O backend está rodando (`http://localhost:3000/api/todos` deve responder)
2. Não há erros no console do navegador (F12)
3. O CORS está configurado corretamente

### Problema: Mudanças no código não aparecem
**Solução:** O Shadow-CLJS tem hot-reload automático. Verifique se o terminal mostra "Build completed" após salvar o arquivo.

## 📚 Aprendizados

Este projeto proporcionou experiência prática com:
- Desenvolvimento full-stack com Clojure/ClojureScript
- Arquitetura de APIs REST
- Programação funcional aplicada
- Gerenciamento de estado reativo com Reagent
- Persistência de dados com JDBC e SQLite
- Configuração de CORS para comunicação frontend-backend
- Build tools para ClojureScript (Shadow-CLJS)

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais como parte da disciplina de Paradigmas de Linguagens de Programação.

---

**Data de Entrega:** 24/11/2025

**Valor:** 7,5 pontos
