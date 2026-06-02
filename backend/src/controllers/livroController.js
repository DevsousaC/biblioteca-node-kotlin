const Livro = require('../models/Livro');
const Autor = require('../models/Autor');

exports.criar = async (req, res) => {
  try {
    const autorExiste = await Autor.findById(req.body.autor);
    if (!autorExiste) {
      return res.status(404).json({ sucesso: false, erro: 'Autor não encontrado' });
    }

    const livro = await Livro.create(req.body);
    const livroPopulado = await livro.populate('autor', 'nome email');

    return res.status(201).json({
      sucesso: true,
      mensagem: 'Livro criado com sucesso',
      dados: livroPopulado,
    });
  } catch (err) {
    if (err.code === 11000) {
      return res.status(400).json({ sucesso: false, erro: 'ISBN já cadastrado' });
    }
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID de autor inválido' });
    }
    return res.status(400).json({ sucesso: false, erro: err.message });
  }
};

exports.listar = async (req, res) => {
  try {
    const { titulo, genero, disponivel, page = 1, limit = 20 } = req.query;
    const filtro = {};
    if (titulo)    filtro.titulo = { $regex: titulo, $options: 'i' };
    if (genero)    filtro.genero = { $regex: genero, $options: 'i' };
    if (disponivel !== undefined) filtro.disponivel = disponivel === 'true';

    const skip  = (Number(page) - 1) * Number(limit);
    const total = await Livro.countDocuments(filtro);
    const livros = await Livro.find(filtro)
      .populate('autor', 'nome email nacionalidade')
      .sort({ titulo: 1 })
      .skip(skip)
      .limit(Number(limit));

    return res.status(200).json({
      sucesso: true,
      total,
      pagina: Number(page),
      totalPaginas: Math.ceil(total / Number(limit)),
      dados: livros,
    });
  } catch (err) {
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};


exports.buscarPorId = async (req, res) => {
  try {
    const livro = await Livro.findById(req.params.id)
      .populate('autor', 'nome email nacionalidade biografia');
    if (!livro) {
      return res.status(404).json({ sucesso: false, erro: 'Livro não encontrado' });
    }
    return res.status(200).json({ sucesso: true, dados: livro });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};

exports.atualizar = async (req, res) => {
  try {
    if (req.body.autor) {
      const autorExiste = await Autor.findById(req.body.autor);
      if (!autorExiste) {
        return res.status(404).json({ sucesso: false, erro: 'Autor não encontrado' });
      }
    }

    const livro = await Livro.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    ).populate('autor', 'nome email');

    if (!livro) {
      return res.status(404).json({ sucesso: false, erro: 'Livro não encontrado' });
    }
    return res.status(200).json({
      sucesso: true,
      mensagem: 'Livro atualizado com sucesso',
      dados: livro,
    });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    if (err.code === 11000) {
      return res.status(400).json({ sucesso: false, erro: 'ISBN já cadastrado' });
    }
    return res.status(400).json({ sucesso: false, erro: err.message });
  }
};

exports.deletar = async (req, res) => {
  try {
    const livro = await Livro.findByIdAndDelete(req.params.id);
    if (!livro) {
      return res.status(404).json({ sucesso: false, erro: 'Livro não encontrado' });
    }
    return res.status(200).json({
      sucesso: true,
      mensagem: `Livro "${livro.titulo}" removido com sucesso`,
    });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};
