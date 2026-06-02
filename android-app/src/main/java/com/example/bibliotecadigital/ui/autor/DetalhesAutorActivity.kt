package com.example.bibliotecadigital.ui.autor

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityDetalhesAutorBinding
import com.example.bibliotecadigital.util.dialogConfirmacao
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro
import com.example.bibliotecadigital.util.snackbarSucesso

/**
 * Tela: Detalhes do Autor (READ ONE — GET /api/autores/:id)
 * Também dispara:
 *   - Editar → EditarAutorActivity (UPDATE)
 *   - Excluir → DELETE /api/autores/:id com dialog de confirmação
 */
class DetalhesAutorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_AUTOR_ID = "AUTOR_ID"
    }

    private lateinit var binding: ActivityDetalhesAutorBinding
    private val api = RetrofitClient.api
    private var autorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalhesAutorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalhes do Autor"

        autorId = intent.getStringExtra(EXTRA_AUTOR_ID)
        if (autorId == null) { finish(); return }

        carregarAutor()
        configurarBotoes()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun carregarAutor() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.buscarAutor(autorId!!) },
            onSucesso = { response ->
                val autor = response.dados ?: return@requisicaoSegura
                binding.tvNome.text          = autor.nome
                binding.tvEmail.text         = autor.email
                binding.tvNacionalidade.text = autor.nacionalidade ?: "Não informada"
                binding.tvBiografia.text     = autor.biografia ?: "Sem biografia"
                binding.tvDataNasc.text      = autor.dataNascimento?.take(10) ?: "Não informada"
                binding.tvCriadoEm.text      = autor.criadoEm?.take(10) ?: "—"
            }
        )
    }

    private fun configurarBotoes() {
        // Botão Editar → abre EditarAutorActivity
        binding.btnEditar.setOnClickListener {
            val intent = Intent(this, EditarAutorActivity::class.java)
            intent.putExtra(EditarAutorActivity.EXTRA_AUTOR_ID, autorId)
            startActivity(intent)
        }

        // Botão Excluir → dialog de confirmação → DELETE
        binding.btnExcluir.setOnClickListener {
            dialogConfirmacao(
                titulo               = "Excluir Autor",
                mensagem             = "Tem certeza que deseja excluir este autor? Esta ação não pode ser desfeita.",
                textoBotaoConfirmar  = "Excluir"
            ) {
                deletarAutor()
            }
        }
    }

    private fun deletarAutor() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.deletarAutor(autorId!!) },
            onSucesso = {
                binding.root.snackbarSucesso("Autor excluído com sucesso")
                finish() // volta para a lista
            }
        )
    }

    override fun onResume() {
        super.onResume()
        carregarAutor() // atualiza ao voltar da tela de edição
    }
}
