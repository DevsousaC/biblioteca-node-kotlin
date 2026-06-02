package com.example.bibliotecadigital.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bibliotecadigital.data.model.Autor
import com.example.bibliotecadigital.databinding.ItemAutorBinding

class AutorAdapter(
    private val onItemClick: (Autor) -> Unit
) : ListAdapter<Autor, AutorAdapter.AutorViewHolder>(AutorDiffCallback()) {

    inner class AutorViewHolder(
        private val binding: ItemAutorBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(autor: Autor) {
            binding.tvNomeAutor.text         = autor.nome
            binding.tvEmailAutor.text        = autor.email
            binding.tvNacionalidade.text     = autor.nacionalidade ?: "Não informada"
            binding.root.setOnClickListener  { onItemClick(autor) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AutorViewHolder {
        val binding = ItemAutorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AutorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AutorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private class AutorDiffCallback : DiffUtil.ItemCallback<Autor>() {
        override fun areItemsTheSame(old: Autor, new: Autor) = old.id == new.id
        override fun areContentsTheSame(old: Autor, new: Autor) = old == new
    }
}
