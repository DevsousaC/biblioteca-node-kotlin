const express  = require('express');
const mongoose = require('mongoose');
const cors     = require('cors');
require('dotenv').config();

const autoresRoutes = require('./routes/autores');
const livrosRoutes  = require('./routes/livros');

const app = express();

app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.use((req, res, next) => {
  console.log(`[REQUEST] ${req.method} ${req.path} - Query:`, req.query, `- Body:`, req.body);
  next();
});

app.get('/', (req, res) => {
  res.json({
    mensagem: 'Bem-vindo à API Biblioteca Digital!',
    versao: '1.0.0',
    endpoints: {
      autores: '/api/autores',
      livros:  '/api/livros',
    },
  });
});

app.use('/api/autores', autoresRoutes);
app.use('/api/livros',  livrosRoutes);

app.use((req, res) => {
  res.status(404).json({ sucesso: false, erro: 'Rota não encontrada' });
});

app.use((err, req, res, next) => {
  console.error(err.stack);
  res.status(500).json({ sucesso: false, erro: 'Erro interno do servidor' });
});

if (process.env.NODE_ENV !== 'test') {
  mongoose
    .connect(process.env.MONGO_URI)
    .then(() => console.log('MongoDB conectado:', process.env.MONGO_URI))
    .catch((err) => {
      console.error('Erro ao conectar ao MongoDB:', err.message);
      process.exit(1);
    });
}

module.exports = app;
