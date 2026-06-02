require('./setup');
const request = require('supertest');
const app     = require('../src/app');

describe('=== CRUD Livros ===', () => {

  let autorId;

  // Cria um autor antes dos testes de livros (os livros dependem de um autor)
  beforeEach(async () => {
    const res = await request(app).post('/api/autores').send({
      nome:  'Autor Teste',
      email: 'autorTeste@livros.com',
    });
    autorId = res.body.dados._id;
  });

  const livroValido = () => ({
    titulo:        'O Senhor dos Anéis',
    isbn:          '9780007171941',
    genero:        'Fantasia',
    anoPublicacao: 1954,
    disponivel:    true,
    sinopse:       'A jornada de Frodo para destruir o Um Anel.',
  });

  describe('POST /api/livros', () => {

    it('deve criar um livro com dados válidos e retornar 201', async () => {
      const res = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId });

      expect(res.status).toBe(201);
      expect(res.body.sucesso).toBe(true);
      expect(res.body.dados.titulo).toBe(livroValido().titulo);
      expect(res.body.dados.autor).toBeDefined();
    });

    it('deve retornar 400 com ISBN duplicado', async () => {
      await request(app).post('/api/livros').send({ ...livroValido(), autor: autorId });

      const res = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId, titulo: 'Outro Título' });

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 404 com autor inexistente', async () => {
      const res = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: '64b0000000000000000000ab' });

      expect(res.status).toBe(404);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 400 sem título', async () => {
      const res = await request(app)
        .post('/api/livros')
        .send({ autor: autorId, isbn: '9780007171942' });

      expect(res.status).toBe(400);
    });

    it('deve retornar 400 sem ISBN', async () => {
      const res = await request(app)
        .post('/api/livros')
        .send({ titulo: 'Sem ISBN', autor: autorId });

      expect(res.status).toBe(400);
    });
  });

  describe('GET /api/livros', () => {

    it('deve listar livros e retornar 200', async () => {
      await request(app).post('/api/livros').send({ ...livroValido(), autor: autorId });

      const res = await request(app).get('/api/livros');

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
      expect(Array.isArray(res.body.dados)).toBe(true);
      expect(res.body.total).toBeGreaterThanOrEqual(1);
    });

    it('deve retornar livros com dados do autor populados', async () => {
      await request(app).post('/api/livros').send({ ...livroValido(), autor: autorId });

      const res = await request(app).get('/api/livros');

      expect(res.body.dados[0].autor).toHaveProperty('nome');
      expect(res.body.dados[0].autor).toHaveProperty('email');
    });

    it('deve filtrar livros pelo gênero', async () => {
      await request(app).post('/api/livros').send({ ...livroValido(), autor: autorId });
      await request(app).post('/api/livros').send({
        titulo: 'Crime e Castigo', autor: autorId,
        isbn: '9788535918038', genero: 'Romance',
      });

      const res = await request(app).get('/api/livros?genero=Fantasia');

      expect(res.status).toBe(200);
      expect(res.body.dados.every(l => l.genero.toLowerCase().includes('fantasia'))).toBe(true);
    });

    it('deve filtrar livros disponíveis', async () => {
      await request(app).post('/api/livros').send({ ...livroValido(), autor: autorId, disponivel: true });
      await request(app).post('/api/livros').send({
        titulo: 'Indisponível', autor: autorId,
        isbn: '9780007171943', disponivel: false,
      });

      const res = await request(app).get('/api/livros?disponivel=true');

      expect(res.body.dados.every(l => l.disponivel === true)).toBe(true);
    });
  });

  describe('GET /api/livros/:id', () => {

    it('deve retornar o livro pelo ID com autor populado', async () => {
      const criado = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId });
      const id = criado.body.dados._id;

      const res = await request(app).get(`/api/livros/${id}`);

      expect(res.status).toBe(200);
      expect(res.body.dados._id).toBe(id);
      expect(res.body.dados.autor).toHaveProperty('nome');
    });

    it('deve retornar 404 para ID inexistente', async () => {
      const res = await request(app).get('/api/livros/64b0000000000000000000ab');

      expect(res.status).toBe(404);
    });
  });

  describe('PUT /api/livros/:id', () => {

    it('deve atualizar o livro com sucesso', async () => {
      const criado = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId });
      const id = criado.body.dados._id;

      const res = await request(app)
        .put(`/api/livros/${id}`)
        .send({ disponivel: false, genero: 'Alta Fantasia' });

      expect(res.status).toBe(200);
      expect(res.body.dados.disponivel).toBe(false);
      expect(res.body.dados.genero).toBe('Alta Fantasia');
    });

    it('deve retornar 404 ao atualizar livro inexistente', async () => {
      const res = await request(app)
        .put('/api/livros/64b0000000000000000000ab')
        .send({ titulo: 'Novo Título' });

      expect(res.status).toBe(404);
    });
  });

  describe('DELETE /api/livros/:id', () => {

    it('deve deletar o livro e retornar 200', async () => {
      const criado = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId });
      const id = criado.body.dados._id;

      const res = await request(app).delete(`/api/livros/${id}`);

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
    });

    it('deve confirmar que o livro não existe mais após deleção', async () => {
      const criado = await request(app)
        .post('/api/livros')
        .send({ ...livroValido(), autor: autorId });
      const id = criado.body.dados._id;

      await request(app).delete(`/api/livros/${id}`);
      const res = await request(app).get(`/api/livros/${id}`);

      expect(res.status).toBe(404);
    });
  });
});
