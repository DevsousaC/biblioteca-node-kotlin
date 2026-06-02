require('dotenv').config();
const mongoose = require('mongoose');
const Autor    = require('../src/models/Autor');
const Livro    = require('../src/models/Livro');

async function seed() {
  try {
    await mongoose.connect(process.env.MONGO_URI);
    console.log('✅ Conectado ao MongoDB');

    // Limpa dados existentes
    await Autor.deleteMany({});
    await Livro.deleteMany({});
    console.log('🧹 Coleções limpas');

    // Insere autores
    const autores = await Autor.insertMany([
      {
        nome: 'Clarice Lispector',
        email: 'clarice@biblioteca.com',
        nacionalidade: 'Brasileira',
        dataNascimento: new Date('1920-12-10'),
        biografia: 'Uma das maiores escritoras brasileiras do século XX, conhecida por seu estilo introspectivo e existencial.',
      },
      {
        nome: 'Machado de Assis',
        email: 'machado@biblioteca.com',
        nacionalidade: 'Brasileira',
        dataNascimento: new Date('1839-06-21'),
        biografia: 'Fundador da Academia Brasileira de Letras e autor de obras clássicas como Dom Casmurro e Memórias Póstumas de Brás Cubas.',
      },
      {
        nome: 'Gabriel García Márquez',
        email: 'gabriel@biblioteca.com',
        nacionalidade: 'Colombiana',
        dataNascimento: new Date('1927-03-06'),
        biografia: 'Ganhador do Prêmio Nobel de Literatura em 1982, criador do realismo mágico latino-americano.',
      },
      {
        nome: 'Jorge Amado',
        email: 'jorge@biblioteca.com',
        nacionalidade: 'Brasileira',
        dataNascimento: new Date('1912-08-10'),
        biografia: 'Escritor baiano que retratou com maestria a cultura e o povo da Bahia em obras como Capitães da Areia e Gabriela.',
      },
    ]);
    console.log(`📝 ${autores.length} autores inseridos`);

    // Insere livros
    const livros = await Livro.insertMany([
      {
        titulo: 'A Paixão Segundo G.H.',
        autor: autores[0]._id,
        isbn: '9788535909654',
        genero: 'Romance',
        anoPublicacao: 1964,
        disponivel: true,
        sinopse: 'Uma mulher de classe média vive uma experiência de desconstrução interior ao encontrar uma barata em um quarto de empregada.',
      },
      {
        titulo: 'A Hora da Estrela',
        autor: autores[0]._id,
        isbn: '9788520939462',
        genero: 'Romance',
        anoPublicacao: 1977,
        disponivel: true,
        sinopse: 'A história de Macabéa, uma nordestina pobre que vive no Rio de Janeiro sem perceber a própria miséria.',
      },
      {
        titulo: 'Dom Casmurro',
        autor: autores[1]._id,
        isbn: '9788535910663',
        genero: 'Romance',
        anoPublicacao: 1899,
        disponivel: true,
        sinopse: 'Bentinho narra sua história de amor com Capitu e sua obsessão pela possível traição da esposa.',
      },
      {
        titulo: 'Memórias Póstumas de Brás Cubas',
        autor: autores[1]._id,
        isbn: '9788520937499',
        genero: 'Romance',
        anoPublicacao: 1881,
        disponivel: false,
        sinopse: 'Um defunto autor narra sua própria vida do além, com ironia e crítica à sociedade do século XIX.',
      },
      {
        titulo: 'Cem Anos de Solidão',
        autor: autores[2]._id,
        isbn: '9788535903843',
        genero: 'Realismo Mágico',
        anoPublicacao: 1967,
        disponivel: true,
        sinopse: 'A saga da família Buendía ao longo de sete gerações na cidade imaginária de Macondo.',
      },
      {
        titulo: 'Capitães da Areia',
        autor: autores[3]._id,
        isbn: '9788535912159',
        genero: 'Romance',
        anoPublicacao: 1937,
        disponivel: true,
        sinopse: 'A história de crianças abandonadas que vivem nas ruas de Salvador e se viram como podem para sobreviver.',
      },
    ]);
    console.log(`📚 ${livros.length} livros inseridos`);

    console.log('\n✅ Seed concluído com sucesso!');
    console.log('\nDados inseridos:');
    autores.forEach(a => console.log(`  Autor: ${a.nome} (${a._id})`));
    livros.forEach(l  => console.log(`  Livro: ${l.titulo} (${l._id})`));

  } catch (err) {
    console.error('❌ Erro no seed:', err.message);
  } finally {
    await mongoose.disconnect();
    process.exit(0);
  }
}

seed();
