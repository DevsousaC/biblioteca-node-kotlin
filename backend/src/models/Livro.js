const mongoose = require('mongoose');

const livroSchema = new mongoose.Schema(
  {
    titulo: {
      type: String,
      required: [true, 'O título do livro é obrigatório'],
      trim: true,
      minlength: [1, 'O título deve ter ao menos 1 caractere'],
      maxlength: [200, 'O título deve ter no máximo 200 caracteres'],
    },
    autor: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'Autor',
      required: [true, 'O autor do livro é obrigatório'],
    },
    isbn: {
      type: String,
      required: [true, 'O ISBN é obrigatório'],
      unique: true,
      trim: true,
      match: [/^\d{10,13}$/, 'O ISBN deve ter 10 ou 13 dígitos numéricos'],
    },
    genero: {
      type: String,
      trim: true,
    },
    anoPublicacao: {
      type: Number,
      min: [1000, 'O ano de publicação deve ser maior que 1000'],
      max: [new Date().getFullYear(), `O ano não pode ser maior que ${new Date().getFullYear()}`],
    },
    disponivel: {
      type: Boolean,
      default: true,
    },
    sinopse: {
      type: String,
      maxlength: [1000, 'A sinopse deve ter no máximo 1000 caracteres'],
      trim: true,
    },
  },
  {
    timestamps: {
      createdAt: 'criadoEm',
      updatedAt: 'atualizadoEm',
    },
    versionKey: false,
  }
);

// Índices para buscas frequentes
livroSchema.index({ titulo: 1 });
livroSchema.index({ autor: 1 });
livroSchema.index({ disponivel: 1 });

module.exports = mongoose.model('Livro', livroSchema);
