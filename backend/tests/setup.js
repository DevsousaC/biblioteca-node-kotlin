const mongoose            = require('mongoose');
const { MongoMemoryServer } = require('mongodb-memory-server');

let mongoServer;

// Inicia o banco em memória antes de todos os testes
beforeAll(async () => {
  mongoServer = await MongoMemoryServer.create();
  const uri   = mongoServer.getUri();
  await mongoose.connect(uri);
});

// Limpa todas as coleções entre os blocos de testes
afterEach(async () => {
  const collections = mongoose.connection.collections;
  for (const key in collections) {
    await collections[key].deleteMany({});
  }
});

// Fecha a conexão após todos os testes
afterAll(async () => {
  await mongoose.disconnect();
  await mongoServer.stop();
});
