package com.example.bibliotecadigital.ui.livro

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityListarLivrosBinding
import com.example.bibliotecadigital.ui.adapter.LivroAdapter
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro

/**
 * Tela: Listar Livros (READ ALL — GET /api/livros)
 */
class ListarLivrosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarLivrosBinding
    private lateinit var adapter: LivroAdapter
    private val api = RetrofitClient.api

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarLivrosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Livros"

        configurarRecyclerView()
        configurarFab()
    }

    override fun onResume() {
        super.onResume()
        carregarLivros()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }

    private fun configurarRecyclerView() {
        adapter = LivroAdapter { livro ->
            val intent = Intent(this, DetalhesLivroActivity::class.java)
            intent.putExtra(DetalhesLivroActivity.EXTRA_LIVRO_ID, livro.id)
            startActivity(intent)
        }
        binding.recyclerViewLivros.apply {
            layoutManager = LinearLayoutManager(this@ListarLivrosActivity)
            adapter        = this@ListarLivrosActivity.adapter
        }
    }

    private fun configurarFab() {
        binding.fabNovoLivro.setOnClickListener {
            startActivity(Intent(this, CriarLivroActivity::class.java))
        }
    }

    private fun carregarLivros() {
        requisicaoSegura(
            rootView  = binding.root,
            loading   = binding.progressBar,
            chamada   = { api.listarLivros() },
            onSucesso = { response ->
                val livros = response.dados ?: emptyList()
                adapter.submitList(livros)
                binding.tvVazio.visibility = if (livros.isEmpty())
                    android.view.View.VISIBLE else android.view.View.GONE
            },
            onErro = { msg -> binding.root.snackbarErro(msg) }
        )
    }
}
