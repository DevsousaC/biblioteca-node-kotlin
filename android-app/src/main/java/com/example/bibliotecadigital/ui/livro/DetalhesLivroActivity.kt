package com.example.bibliotecadigital.ui.livro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityDetalhesLivroBinding
import com.example.bibliotecadigital.util.dialogConfirmacao
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarSucesso

/**
 * Tela: Detalhes do Livro (READ ONE — GET /api/livros/:id)
 * Também dispara:
 *   - Editar → EditarLivroActivity (UPDATE)
 *   - Excluir → DELETE /api/livros/:id
 */
class DetalhesLivroActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LIVRO_ID = "LIVRO_ID"
    }

    private lateinit var binding: ActivityDetalhesLivroBinding
    private val api = RetrofitClient.api
    private var livroId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalhesLivroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalhes do Livro"

        livroId = intent.getStringExtra(EXTRA_LIVRO_ID)
        if (livroId == null) { finish(); return }

        carregarLivro()
        configurarBotoes()
    }

    override fun onResume() { super.onResume(); carregarLivro() }
    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun carregarLivro() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.buscarLivro(livroId!!) },
            onSucesso = { response ->
                val livro = response.dados ?: return@requisicaoSegura
                binding.tvTitulo.text      = livro.titulo
                binding.tvAutor.text       = livro.nomeAutor()
                binding.tvIsbn.text        = livro.isbn
                binding.tvGenero.text      = livro.genero ?: "Não informado"
                binding.tvAno.text         = livro.anoPublicacao?.toString() ?: "—"
                binding.tvSinopse.text     = livro.sinopse ?: "Sem sinopse"
                binding.tvDisponivel.text  = if (livro.disponivel) "✅ Disponível" else "❌ Indisponível"
            }
        )
    }

    private fun configurarBotoes() {
        binding.btnEditar.setOnClickListener {
            val intent = Intent(this, EditarLivroActivity::class.java)
            intent.putExtra(EditarLivroActivity.EXTRA_LIVRO_ID, livroId)
            startActivity(intent)
        }

        binding.btnExcluir.setOnClickListener {
            dialogConfirmacao(
                titulo               = "Excluir Livro",
                mensagem             = "Deseja excluir este livro permanentemente?",
                textoBotaoConfirmar  = "Excluir"
            ) {
                requisicaoSegura(
                    rootView  = binding.root,
                    chamada   = { api.deletarLivro(livroId!!) },
                    onSucesso = {
                        binding.root.snackbarSucesso("Livro excluído")
                        finish()
                    }
                )
            }
        }
    }
}
