const router = require('express').Router();
const ctrl   = require('../controllers/livroController');

// GET    /api/livros           → lista todos (suporta ?titulo=&genero=&disponivel=&page=&limit=)
// POST   /api/livros           → cria novo livro
// GET    /api/livros/:id       → busca por ID (com populate do autor)
// PUT    /api/livros/:id       → atualiza por ID
// DELETE /api/livros/:id       → remove por ID

router.route('/')
  .get(ctrl.listar)
  .post(ctrl.criar);

router.route('/:id')
  .get(ctrl.buscarPorId)
  .put(ctrl.atualizar)
  .delete(ctrl.deletar);

module.exports = router;
