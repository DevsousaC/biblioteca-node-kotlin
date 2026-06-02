const Autor = require('../models/Autor');

exports.criar = async (req, res) => {
  try {
    const autor = await Autor.create(req.body);
    return res.status(201).json({
      sucesso: true,
      mensagem: 'Autor criado com sucesso',
      dados: autor,
    });
  } catch (err) {
    if (err.code === 11000) {
      return res.status(400).json({
        sucesso: false,
        erro: 'E-mail já cadastrado',
      });
    }
    return res.status(400).json({
      sucesso: false,
      erro: err.message,
    });
  }
};

exports.listar = async (req, res) => {
  try {
    const { nome, nacionalidade, page = 1, limit = 20 } = req.query;
    const filtro = {};
    if (nome)          filtro.nome          = { $regex: nome, $options: 'i' };
    if (nacionalidade) filtro.nacionalidade = { $regex: nacionalidade, $options: 'i' };

    const skip  = (Number(page) - 1) * Number(limit);
    const total = await Autor.countDocuments(filtro);
    const autores = await Autor.find(filtro)
      .sort({ nome: 1 })
      .skip(skip)
      .limit(Number(limit));

    return res.status(200).json({
      sucesso: true,
      total,
      pagina: Number(page),
      totalPaginas: Math.ceil(total / Number(limit)),
      dados: autores,
    });
  } catch (err) {
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};

exports.buscarPorId = async (req, res) => {
  try {
    const autor = await Autor.findById(req.params.id);
    if (!autor) {
      return res.status(404).json({ sucesso: false, erro: 'Autor não encontrado' });
    }
    return res.status(200).json({ sucesso: true, dados: autor });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};

exports.atualizar = async (req, res) => {
  try {
    const autor = await Autor.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );
    if (!autor) {
      return res.status(404).json({ sucesso: false, erro: 'Autor não encontrado' });
    }
    return res.status(200).json({
      sucesso: true,
      mensagem: 'Autor atualizado com sucesso',
      dados: autor,
    });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    if (err.code === 11000) {
      return res.status(400).json({ sucesso: false, erro: 'E-mail já cadastrado' });
    }
    return res.status(400).json({ sucesso: false, erro: err.message });
  }
};


exports.deletar = async (req, res) => {
  try {
    const autor = await Autor.findByIdAndDelete(req.params.id);
    if (!autor) {
      return res.status(404).json({ sucesso: false, erro: 'Autor não encontrado' });
    }
    return res.status(200).json({
      sucesso: true,
      mensagem: `Autor "${autor.nome}" removido com sucesso`,
    });
  } catch (err) {
    if (err.name === 'CastError') {
      return res.status(400).json({ sucesso: false, erro: 'ID inválido' });
    }
    return res.status(500).json({ sucesso: false, erro: err.message });
  }
};
