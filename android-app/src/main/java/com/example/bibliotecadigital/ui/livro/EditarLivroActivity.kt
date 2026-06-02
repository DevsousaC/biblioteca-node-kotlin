package com.example.bibliotecadigital.ui.livro

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.data.model.Autor
import com.example.bibliotecadigital.data.model.Livro
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityFormLivroBinding
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro
import com.example.bibliotecadigital.util.snackbarSucesso

/**
 * Tela: Editar Livro (UPDATE — PUT /api/livros/:id)
 *
 * Carrega dados atuais do livro, pré-preenche o formulário e envia o PUT.
 */
class EditarLivroActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LIVRO_ID = "LIVRO_ID_EDITAR"
    }

    private lateinit var binding: ActivityFormLivroBinding
    private val api = RetrofitClient.api
    private var livroId: String? = null
    private val autores = mutableListOf<Autor>()
    private var livroAtual: Livro? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormLivroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Editar Livro"

        livroId = intent.getStringExtra(EXTRA_LIVRO_ID)
        if (livroId == null) { finish(); return }

        carregarAutoresELivro()
        binding.btnSalvar.setOnClickListener { validarEAtualizar() }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun carregarAutoresELivro() {
        // Primeiro carrega os autores para popular o spinner
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.listarAutores(limit = 100) },
            onSucesso = { respAutores ->
                autores.clear()
                autores.addAll(respAutores.dados ?: emptyList())
                val nomes = autores.map { it.nome }
                val spinnerAdapter = ArrayAdapter(
                    this, android.R.layout.simple_spinner_item, nomes
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                binding.spinnerAutor.adapter = spinnerAdapter

                // Depois carrega o livro e preenche os campos
                requisicaoSegura(
                    rootView  = binding.root,
                    chamada   = { api.buscarLivro(livroId!!) },
                    onSucesso = { respLivro ->
                        livroAtual = respLivro.dados
                        preencherFormulario(livroAtual!!)
                    }
                )
            }
        )
    }

    private fun preencherFormulario(livro: Livro) {
        binding.etTitulo.setText(livro.titulo)
        binding.etIsbn.setText(livro.isbn)
        binding.etGenero.setText(livro.genero ?: "")
        binding.etAno.setText(livro.anoPublicacao?.toString() ?: "")
        binding.etSinopse.setText(livro.sinopse ?: "")
        binding.switchDisponivel.isChecked = livro.disponivel

        // Seleciona o autor atual no spinner
        val autorId = livro.autorId()
        val idx = autores.indexOfFirst { it.id == autorId }
        if (idx >= 0) binding.spinnerAutor.setSelection(idx)
    }

    private fun validarEAtualizar() {
        val titulo  = binding.etTitulo.text.toString().trim()
        val isbn    = binding.etIsbn.text.toString().trim()
        val genero  = binding.etGenero.text.toString().trim()
        val ano     = binding.etAno.text.toString().trim()
        val sinopse = binding.etSinopse.text.toString().trim()
        val disponivel = binding.switchDisponivel.isChecked

        if (titulo.isBlank()) {
            binding.etTitulo.error = "Título é obrigatório"; binding.etTitulo.requestFocus(); return
        }
        if (isbn.isBlank()) {
            binding.etIsbn.error = "ISBN é obrigatório"; binding.etIsbn.requestFocus(); return
        }
        if (autores.isEmpty()) {
            binding.root.snackbarErro("Nenhum autor disponível"); return
        }

        val autorSelecionado = autores[binding.spinnerAutor.selectedItemPosition]
        val corpo = mutableMapOf<String, Any>(
            "titulo"     to titulo,
            "autor"      to (autorSelecionado.id ?: ""),
            "isbn"       to isbn,
            "disponivel" to disponivel
        )
        if (genero.isNotBlank())  corpo["genero"]        = genero
        if (ano.isNotBlank())     corpo["anoPublicacao"] = ano.toIntOrNull() ?: 0
        if (sinopse.isNotBlank()) corpo["sinopse"]       = sinopse

        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.atualizarLivro(livroId!!, corpo) },
            onSucesso = { response ->
                binding.root.snackbarSucesso("Livro '${response.dados?.titulo}' atualizado!")
                finish()
            },
            onErro = { msg -> binding.root.snackbarErro(msg) }
        )
    }
}
