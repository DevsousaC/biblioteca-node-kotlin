package com.example.bibliotecadigital.ui.livro

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.data.model.Autor
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityFormLivroBinding
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro
import com.example.bibliotecadigital.util.snackbarSucesso

/**
 * Tela: Criar Livro (CREATE — POST /api/livros)
 *
 * Campos: titulo*, autor* (Spinner), isbn*, genero, anoPublicacao, disponivel, sinopse
 */
class CriarLivroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormLivroBinding
    private val api = RetrofitClient.api
    private val autores = mutableListOf<Autor>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormLivroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Novo Livro"

        carregarAutores()
        binding.btnSalvar.setOnClickListener { validarESalvar() }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun carregarAutores() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.listarAutores(limit = 100) },
            onSucesso = { response ->
                autores.clear()
                autores.addAll(response.dados ?: emptyList())
                val nomes = autores.map { it.nome }
                val spinnerAdapter = ArrayAdapter(
                    this, android.R.layout.simple_spinner_item, nomes
                ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                binding.spinnerAutor.adapter = spinnerAdapter
            }
        )
    }

    private fun validarESalvar() {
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
            binding.root.snackbarErro("Nenhum autor disponível. Cadastre um autor primeiro."); return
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
            chamada   = { api.criarLivro(corpo) },
            onSucesso = { response ->
                binding.root.snackbarSucesso("Livro '${response.dados?.titulo}' criado!")
                finish()
            },
            onErro = { msg -> binding.root.snackbarErro(msg) }
        )
    }
}
