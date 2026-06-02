const mongoose = require('mongoose');

const autorSchema = new mongoose.Schema(
  {
    nome: {
      type: String,
      required: [true, 'O nome do autor é obrigatório'],
      trim: true,
      minlength: [2, 'O nome deve ter ao menos 2 caracteres'],
      maxlength: [100, 'O nome deve ter no máximo 100 caracteres'],
    },
    email: {
      type: String,
      required: [true, 'O e-mail do autor é obrigatório'],
      unique: true,
      lowercase: true,
      trim: true,
      match: [/^\S+@\S+\.\S+$/, 'Informe um e-mail válido'],
    },
    nacionalidade: {
      type: String,
      default: 'Brasileira',
      trim: true,
    },
    dataNascimento: {
      type: Date,
    },
    biografia: {
      type: String,
      maxlength: [500, 'A biografia deve ter no máximo 500 caracteres'],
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

// Índice para busca por nome
autorSchema.index({ nome: 1 });

module.exports = mongoose.model('Autor', autorSchema);
