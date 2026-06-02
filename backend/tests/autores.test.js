require('./setup');
const request = require('supertest');
const app     = require('../src/app');

describe('=== CRUD Autores ===', () => {

  const autorValido = {
    nome:          'Ana Maria Machado',
    email:         'ana@teste.com',
    nacionalidade: 'Brasileira',
    biografia:     'Escritora premiada de literatura infantil brasileira.',
  };

  let autorId;
  describe('POST /api/autores', () => {

    it('deve criar um autor com dados válidos e retornar 201', async () => {
      const res = await request(app)
        .post('/api/autores')
        .send(autorValido);

      expect(res.status).toBe(201);
      expect(res.body.sucesso).toBe(true);
      expect(res.body.dados.nome).toBe(autorValido.nome);
      expect(res.body.dados.email).toBe(autorValido.email);
      expect(res.body.dados._id).toBeDefined();

      autorId = res.body.dados._id; // salva o ID para os testes seguintes
    });

    it('deve retornar 400 ao tentar criar com e-mail duplicado', async () => {
      // Cria o primeiro
      await request(app).post('/api/autores').send(autorValido);
      // Tenta criar novamente com o mesmo e-mail
      const res = await request(app)
        .post('/api/autores')
        .send({ ...autorValido, nome: 'Outro Nome' });

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 400 ao criar sem nome', async () => {
      const res = await request(app)
        .post('/api/autores')
        .send({ email: 'semNome@teste.com' });

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 400 ao criar sem e-mail', async () => {
      const res = await request(app)
        .post('/api/autores')
        .send({ nome: 'Sem Email' });

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 400 com e-mail inválido', async () => {
      const res = await request(app)
        .post('/api/autores')
        .send({ nome: 'Teste', email: 'email-invalido' });

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });
  });

  describe('GET /api/autores', () => {

    it('deve listar autores e retornar 200', async () => {
      await request(app).post('/api/autores').send(autorValido);

      const res = await request(app).get('/api/autores');

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
      expect(Array.isArray(res.body.dados)).toBe(true);
      expect(res.body.total).toBeGreaterThanOrEqual(1);
    });

    it('deve retornar lista vazia quando não há autores', async () => {
      const res = await request(app).get('/api/autores');

      expect(res.status).toBe(200);
      expect(res.body.dados).toHaveLength(0);
      expect(res.body.total).toBe(0);
    });

    it('deve filtrar autores pelo nome', async () => {
      await request(app).post('/api/autores').send(autorValido);
      await request(app).post('/api/autores').send({
        nome: 'José Saramago',
        email: 'jose@teste.com',
        nacionalidade: 'Portuguesa',
      });

      const res = await request(app).get('/api/autores?nome=Ana');

      expect(res.status).toBe(200);
      expect(res.body.dados.length).toBe(1);
      expect(res.body.dados[0].nome).toBe('Ana Maria Machado');
    });
  });

  describe('GET /api/autores/:id', () => {

    it('deve retornar o autor pelo ID correto', async () => {
      const criado = await request(app).post('/api/autores').send(autorValido);
      const id     = criado.body.dados._id;

      const res = await request(app).get(`/api/autores/${id}`);

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
      expect(res.body.dados._id).toBe(id);
      expect(res.body.dados.nome).toBe(autorValido.nome);
    });

    it('deve retornar 404 para ID inexistente', async () => {
      const res = await request(app).get('/api/autores/64b0000000000000000000ab');

      expect(res.status).toBe(404);
      expect(res.body.sucesso).toBe(false);
    });

    it('deve retornar 400 para ID com formato inválido', async () => {
      const res = await request(app).get('/api/autores/id-invalido');

      expect(res.status).toBe(400);
      expect(res.body.sucesso).toBe(false);
    });
  });

  describe('PUT /api/autores/:id', () => {

    it('deve atualizar o autor com sucesso', async () => {
      const criado = await request(app).post('/api/autores').send(autorValido);
      const id     = criado.body.dados._id;

      const res = await request(app)
        .put(`/api/autores/${id}`)
        .send({ nome: 'Ana Maria Machado Atualizado', nacionalidade: 'Portuguesa' });

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
      expect(res.body.dados.nome).toBe('Ana Maria Machado Atualizado');
      expect(res.body.dados.nacionalidade).toBe('Portuguesa');
      expect(res.body.dados.email).toBe(autorValido.email); // não alterado
    });

    it('deve retornar 404 ao atualizar ID inexistente', async () => {
      const res = await request(app)
        .put('/api/autores/64b0000000000000000000ab')
        .send({ nome: 'Novo Nome' });

      expect(res.status).toBe(404);
    });
  });

  describe('DELETE /api/autores/:id', () => {

    it('deve deletar o autor e retornar 200', async () => {
      const criado = await request(app).post('/api/autores').send(autorValido);
      const id     = criado.body.dados._id;

      const res = await request(app).delete(`/api/autores/${id}`);

      expect(res.status).toBe(200);
      expect(res.body.sucesso).toBe(true);
      expect(res.body.mensagem).toContain(autorValido.nome);
    });

    it('deve retornar 404 após deletar o mesmo autor novamente', async () => {
      const criado = await request(app).post('/api/autores').send(autorValido);
      const id     = criado.body.dados._id;

      await request(app).delete(`/api/autores/${id}`);
      const res = await request(app).delete(`/api/autores/${id}`);

      expect(res.status).toBe(404);
    });

    it('deve confirmar que o autor não existe mais após deleção', async () => {
      const criado = await request(app).post('/api/autores').send(autorValido);
      const id     = criado.body.dados._id;

      await request(app).delete(`/api/autores/${id}`);
      const res = await request(app).get(`/api/autores/${id}`);

      expect(res.status).toBe(404);
    });
  });
});
