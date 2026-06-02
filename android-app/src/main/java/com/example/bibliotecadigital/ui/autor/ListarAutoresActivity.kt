package com.example.bibliotecadigital.ui.autor

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bibliotecadigital.data.network.RetrofitClient
import com.example.bibliotecadigital.databinding.ActivityListarAutoresBinding
import com.example.bibliotecadigital.ui.adapter.AutorAdapter
import com.example.bibliotecadigital.util.requisicaoSegura
import com.example.bibliotecadigital.util.snackbarErro

/**
 * Tela: Listar Autores (READ ALL — GET /api/autores)
 *
 * Exibe todos os autores em uma RecyclerView.
 * O FAB abre CriarAutorActivity.
 * Tocar em um item abre DetalhesAutorActivity.
 * Recarrega a lista ao voltar de outra tela (onResume).
 */
class ListarAutoresActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarAutoresBinding
    private lateinit var adapter: AutorAdapter
    private val api = RetrofitClient.api

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarAutoresBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Autores"

        configurarRecyclerView()
        configurarFab()
    }

    override fun onResume() {
        super.onResume()
        carregarAutores() // recarrega ao voltar de outra tela
    }

    private fun configurarRecyclerView() {
        adapter = AutorAdapter { autor ->
            val intent = Intent(this, DetalhesAutorActivity::class.java)
            intent.putExtra(DetalhesAutorActivity.EXTRA_AUTOR_ID, autor.id)
            startActivity(intent)
        }
        binding.recyclerViewAutores.apply {
            layoutManager = LinearLayoutManager(this@ListarAutoresActivity)
            adapter        = this@ListarAutoresActivity.adapter
        }
    }

    private fun configurarFab() {
        binding.fabNovoAutor.setOnClickListener {
            startActivity(Intent(this, CriarAutorActivity::class.java))
        }
    }

    private fun carregarAutores() {
        requisicaoSegura(
            rootView = binding.root,
            loading  = binding.progressBar,
            chamada  = { api.listarAutores() },
            onSucesso = { response ->
                val autores = response.dados ?: emptyList()
                adapter.submitList(autores)
                binding.tvVazio.visibility = if (autores.isEmpty())
                    android.view.View.VISIBLE else android.view.View.GONE
            },
            onErro = { msg -> binding.root.snackbarErro(msg) }
        )
    }
}
