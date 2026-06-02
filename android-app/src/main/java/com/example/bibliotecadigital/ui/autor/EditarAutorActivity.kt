package com.example.bibliotecadigital.ui.autor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.data.model.Autor
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityFormAutorBinding
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro
import com.example.bibliotecadigital.util.snackbarSucesso

/**
 * Tela: Editar Autor (UPDATE — PUT /api/autores/:id)
 *
 * Carrega os dados atuais do autor e pré-preenche o formulário.
 * Ao salvar, envia PUT com os campos atualizados.
 */
class EditarAutorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_AUTOR_ID = "AUTOR_ID_EDITAR"
    }

    private lateinit var binding: ActivityFormAutorBinding
    private val api = RetrofitClient.api
    private var autorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormAutorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Editar Autor"

        autorId = intent.getStringExtra(EXTRA_AUTOR_ID)
        if (autorId == null) { finish(); return }

        carregarDadosAtuais()
        binding.btnSalvar.setOnClickListener { validarEAtualizar() }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    /** Busca os dados atuais do autor e preenche os campos do formulário */
    private fun carregarDadosAtuais() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.buscarAutor(autorId!!) },
            onSucesso = { response ->
                val autor = response.dados ?: return@requisicaoSegura
                binding.etNome.setText(autor.nome)
                binding.etEmail.setText(autor.email)
                binding.etNacionalidade.setText(autor.nacionalidade ?: "")
                binding.etBiografia.setText(autor.biografia ?: "")
            }
        )
    }

    private fun validarEAtualizar() {
        val nome   = binding.etNome.text.toString().trim()
        val email  = binding.etEmail.text.toString().trim()
        val nac    = binding.etNacionalidade.text.toString().trim()
        val bio    = binding.etBiografia.text.toString().trim()

        if (nome.isBlank()) {
            binding.etNome.error = "Nome é obrigatório"
            binding.etNome.requestFocus()
            return
        }
        if (email.isBlank()) {
            binding.etEmail.error = "E-mail é obrigatório"
            binding.etEmail.requestFocus()
            return
        }

        val autorAtualizado = Autor(
            nome          = nome,
            email         = email,
            nacionalidade = nac.ifBlank { null },
            biografia     = bio.ifBlank { null }
        )

        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.atualizarAutor(autorId!!, autorAtualizado) },
            onSucesso = { response ->
                binding.root.snackbarSucesso("Autor '${response.dados?.nome}' atualizado!")
                finish()
            },
            onErro = { msg -> binding.root.snackbarErro(msg) }
        )
    }
}
