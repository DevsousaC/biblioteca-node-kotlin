const router = require('express').Router();
const ctrl   = require('../controllers/autorController');

// GET    /api/autores      -> lista todos (suporta ?nome=&nacionalidade=&page=&limit=)
// POST   /api/autores      -> cria novo autor
// GET    /api/autores/:id  -> busca por ID
// PUT    /api/autores/:id  -> atualiza por ID
// DELETE /api/autores/:id  -> remove por ID

router.route('/')
  .get(ctrl.listar)
  .post(ctrl.criar);

router.route('/:id')
  .get(ctrl.buscarPorId)
  .put(ctrl.atualizar)
  .delete(ctrl.deletar);

module.exports = router;
