package com.example.bibliotecadigital

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bibliotecadigital.databinding.ActivityMainBinding
import com.example.bibliotecadigital.ui.autor.ListarAutoresActivity
import com.example.bibliotecadigital.ui.livro.ListarLivrosActivity

/**
 * Tela Principal — Menu de navegação
 *
 * Ponto de entrada do app. Dois botões:
 *   - Gerenciar Autores → ListarAutoresActivity
 *   - Gerenciar Livros  → ListarLivrosActivity
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Biblioteca Digital"

        binding.btnAutores.setOnClickListener {
            startActivity(Intent(this, ListarAutoresActivity::class.java))
        }

        binding.btnLivros.setOnClickListener {
            startActivity(Intent(this, ListarLivrosActivity::class.java))
        }
    }
}
