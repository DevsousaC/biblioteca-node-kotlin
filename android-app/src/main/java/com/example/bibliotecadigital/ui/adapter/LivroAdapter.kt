package com.example.bibliotecadigital.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bibliotecadigital.R
import com.example.bibliotecadigital.data.model.Livro
import com.example.bibliotecadigital.databinding.ItemLivroBinding

class LivroAdapter(
    private val onItemClick: (Livro) -> Unit
) : ListAdapter<Livro, LivroAdapter.LivroViewHolder>(LivroDiffCallback()) {

    inner class LivroViewHolder(
        private val binding: ItemLivroBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(livro: Livro) {
            binding.tvTituloLivro.text  = livro.titulo
            binding.tvAutorLivro.text   = livro.nomeAutor()
            binding.tvGeneroLivro.text  = livro.genero ?: "Sem gênero"
            binding.tvAnoLivro.text     = livro.anoPublicacao?.toString() ?: "—"

            val cor = if (livro.disponivel) R.color.green_500 else R.color.red_400
            binding.tvDisponivel.setTextColor(
                ContextCompat.getColor(binding.root.context, cor)
            )
            binding.tvDisponivel.text = if (livro.disponivel) "Disponível" else "Indisponível"

            binding.root.setOnClickListener { onItemClick(livro) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val binding = ItemLivroBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LivroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class LivroDiffCallback : DiffUtil.ItemCallback<Livro>() {
        override fun areItemsTheSame(old: Livro, new: Livro) = old.id == new.id
        override fun areContentsTheSame(old: Livro, new: Livro) = old == new
    }
}
