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
 * Tela: Criar Autor (CREATE — POST /api/autores)
 *
 * Formulário para cadastrar um novo autor.
 * Campos: nome*, email*, nacionalidade, biografia
 */
class CriarAutorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormAutorBinding
    private val api = RetrofitClient.api

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormAutorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Novo Autor"

        binding.btnSalvar.setOnClickListener { validarESalvar() }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun validarESalvar() {
        val nome   = binding.etNome.text.toString().trim()
        val email  = binding.etEmail.text.toString().trim()
        val nac    = binding.etNacionalidade.text.toString().trim()
        val bio    = binding.etBiografia.text.toString().trim()

        // Validação básica no cliente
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

        val autor = Autor(
            nome          = nome,
            email         = email,
            nacionalidade = nac.ifBlank { null },
            biografia     = bio.ifBlank { null }
        )

        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.criarAutor(autor) },
            onSucesso = { response ->
                binding.root.snackbarSucesso("Autor '${response.dados?.nome}' criado!")
                finish()
            },
            onErro = { msg ->
                binding.root.snackbarErro(msg)
            }
        )
    }
}
