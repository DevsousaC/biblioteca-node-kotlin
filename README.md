# Biblioteca Digital — Projeto Fullstack

Sistema completo de gerenciamento de biblioteca com **API REST em Node.js**, **banco MongoDB** e **App Android em Kotlin**.

---

## Arquitetura

```
biblioteca-digital/
├── backend/                    ← Node.js + Express + MongoDB
│   ├── src/
│   │   ├── models/             ← Mongoose schemas
│   │   │   ├── Autor.js
│   │   │   └── Livro.js
│   │   ├── controllers/        ← Lógica CRUD
│   │   │   ├── autorController.js
│   │   │   └── livroController.js
│   │   ├── routes/             ← Rotas da API
│   │   │   ├── autores.js
│   │   │   └── livros.js
│   │   └── app.js              ← Configuração Express
│   ├── tests/                  ← Testes com Jest + Supertest
│   │   ├── setup.js            ← Banco em memória
│   │   ├── autores.test.js
│   │   └── livros.test.js
│   ├── scripts/
│   │   └── seed.js             ← Dados iniciais
│   ├── server.js               ← Entry point
│   ├── .env                    ← Variáveis de ambiente
│   └── package.json
│
└── android-app/                ← Kotlin + Retrofit + MVVM
    └── src/main/
        ├── java/com/example/bibliotecadigital/
        │   ├── data/
        │   │   ├── model/      ← Data classes (Autor, Livro, ApiResponse)
        │   │   └── network/    ← Retrofit (ApiService, RetrofitClient)
        │   ├── ui/
        │   │   ├── autor/      ← 4 Activities de Autores
        │   │   ├── livro/      ← 4 Activities de Livros
        │   │   └── adapter/    ← RecyclerView Adapters
        │   ├── util/           ← Extensions.kt
        │   └── MainActivity.kt ← Menu principal
        ├── res/
        │   ├── layout/         ← 10 arquivos XML de layout
        │   ├── values/         ← colors, strings, themes
        │   └── drawable/
        └── AndroidManifest.xml
```

---

## Como executar

### Pré-requisitos
- Node.js 18+
- MongoDB instalado e rodando localmente
- Android Studio Hedgehog (2023.1.1) ou mais recente
- JDK 11+

### Backend

```bash
# 1. Instalar dependências
cd backend
npm install

# 2. Configurar variáveis de ambiente
# O arquivo .env já está criado com:
# MONGO_URI=mongodb://localhost:27017/biblioteca_digital
# PORT=3000

# 3. Popular banco com dados de exemplo
npm run seed

# 4. Iniciar o servidor
npm start
# Servidor em: http://localhost:3000

# 5. Executar testes
npm test

# 6. Testes com cobertura
npm run test:coverage
```

### Android

```bash
# 1. Abrir o projeto no Android Studio
# File → Open → biblioteca-digital/android-app

# 2. Aguardar a sincronização do Gradle

# 3. Verificar o BASE_URL em RetrofitClient.kt:
#    - Emulador:             http://10.0.2.2:3000/api/
#    - Dispositivo físico:   http://SEU_IP_LOCAL:3000/api/

# 4. Garantir que o backend está rodando

# 5. Run → Run 'app' (Shift+F10)
```

---

## Endpoints da API

### Autores

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/autores` | Lista todos os autores |
| GET | `/api/autores?nome=X` | Filtra por nome |
| GET | `/api/autores/:id` | Busca autor por ID |
| POST | `/api/autores` | Cria novo autor |
| PUT | `/api/autores/:id` | Atualiza autor |
| DELETE | `/api/autores/:id` | Remove autor |

### Livros

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/livros` | Lista todos os livros |
| GET | `/api/livros?titulo=X&genero=Y&disponivel=true` | Filtros |
| GET | `/api/livros/:id` | Busca livro por ID (com autor populado) |
| POST | `/api/livros` | Cria novo livro |
| PUT | `/api/livros/:id` | Atualiza livro |
| DELETE | `/api/livros/:id` | Remove livro |

### Exemplos de requisição

```bash
# Criar autor
curl -X POST http://localhost:3000/api/autores \
  -H "Content-Type: application/json" \
  -d '{"nome":"Clarice Lispector","email":"clarice@test.com","nacionalidade":"Brasileira"}'

# Listar livros disponíveis
curl "http://localhost:3000/api/livros?disponivel=true"

# Criar livro
curl -X POST http://localhost:3000/api/livros \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Dom Casmurro","autor":"<ID_AUTOR>","isbn":"9788535910663","genero":"Romance","anoPublicacao":1899}'
```

---

## Telas do App Android

| Tela | Operação CRUD | HTTP |
|------|--------------|------|
| `ListarAutoresActivity` | READ ALL | GET /autores |
| `DetalhesAutorActivity` | READ ONE | GET /autores/:id |
| `CriarAutorActivity` | CREATE | POST /autores |
| `EditarAutorActivity` | UPDATE | PUT /autores/:id |
| `DetalhesAutorActivity` (botão excluir) | DELETE | DELETE /autores/:id |
| `ListarLivrosActivity` | READ ALL | GET /livros |
| `DetalhesLivroActivity` | READ ONE | GET /livros/:id |
| `CriarLivroActivity` | CREATE | POST /livros |
| `EditarLivroActivity` | UPDATE | PUT /livros/:id |
| `DetalhesLivroActivity` (botão excluir) | DELETE | DELETE /livros/:id |

---

## Testes

Os testes usam **Jest** como framework e **Supertest** para simular requisições HTTP. O banco de dados é **MongoDB em memória** (`mongodb-memory-server`) — nenhum MongoDB real precisa estar rodando para os testes passarem.

```bash
npm test
# Resultado esperado:
# PASS tests/autores.test.js
#   === CRUD Autores ===
#     POST /api/autores
#       deve retornar 400 ao tentar criar com e-mail duplicado
#       deve retornar 400 ao criar sem nome
#       deve retornar 400 ao criar sem e-mail
#       deve retornar 400 com e-mail inválido
#     GET /api/autores
#       deve listar autores e retornar 200
#       deve retornar lista vazia quando não há autores
#       deve filtrar autores pelo nome
#     GET /api/autores/:id
#       deve retornar o autor pelo ID correto
#       deve retornar 404 para ID inexistente
#       deve retornar 400 para ID com formato inválido
#     PUT /api/autores/:id
#       deve atualizar o autor com sucesso
#       deve retornar 404 ao atualizar ID inexistente
#     DELETE /api/autores/:id
#       deve deletar o autor e retornar 200
#       deve retornar 404 após deletar o mesmo autor novamente
#       deve confirmar que o autor não existe mais após deleção
#
# PASS tests/livros.test.js
#   === CRUD Livros ===
#     (mesmos grupos de testes para livros...)
#
# Test Suites: 2 passed, 2 total
# Tests:       ~30 passed
```

---

## Tecnologias

### Backend
- **Node.js** + **Express** — servidor HTTP e roteamento
- **MongoDB** — banco NoSQL (documentos JSON)
- **Mongoose** — ODM para modelagem e validação
- **Jest** + **Supertest** — framework de testes
- **mongodb-memory-server** — banco em memória para testes isolados

### Android
- **Kotlin** — linguagem principal
- **Retrofit 2** — cliente HTTP
- **Gson** — serialização/desserialização JSON
- **OkHttp** + **Logging Interceptor** — HTTP client com logs
- **Kotlin Coroutines** — operações assíncronas (sem callbacks)
- **ViewBinding** — acesso seguro a views
- **Material Design 3** — componentes de UI

---

## Notas importantes

1. **Emulador vs. dispositivo físico**: o emulador usa `10.0.2.2` para acessar o `localhost` da máquina. Em dispositivo físico, use o IP da máquina na rede local.

2. **usesCleartextTraffic**: habilitado no `AndroidManifest.xml` para permitir HTTP em desenvolvimento. Em produção, use HTTPS.

3. **Populate**: o endpoint `/api/livros/:id` retorna os dados do autor completos (não só o ID) graças ao `.populate()` do Mongoose.

4. **Testes isolados**: cada teste começa com banco limpo graças ao `afterEach` no `setup.js`.
