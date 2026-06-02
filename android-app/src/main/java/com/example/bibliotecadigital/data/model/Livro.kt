package com.example.bibliotecadigital.data.model

import com.google.gson.annotations.SerializedName

data class Livro(
    @SerializedName("_id")           val id: String?        = null,
    @SerializedName("titulo")        val titulo: String     = "",
    @SerializedName("autor")         val autor: Any?        = null, // String (ID) ou Autor (populado)
    @SerializedName("isbn")          val isbn: String       = "",
    @SerializedName("genero")        val genero: String?    = null,
    @SerializedName("anoPublicacao") val anoPublicacao: Int? = null,
    @SerializedName("disponivel")    val disponivel: Boolean = true,
    @SerializedName("sinopse")       val sinopse: String?   = null,
    @SerializedName("criadoEm")      val criadoEm: String?  = null,
    @SerializedName("atualizadoEm")  val atualizadoEm: String? = null
) {
    // Helper: retorna o nome do autor se estiver populado
    fun nomeAutor(): String {
        return when (autor) {
            is Map<*, *> -> autor["nome"]?.toString() ?: "Desconhecido"
            is Autor     -> autor.nome
            else         -> "Desconhecido"
        }
    }
    // Helper: retorna o ID do autor (seja string direta ou objeto)
    fun autorId(): String? {
        return when (autor) {
            is Map<*, *> -> autor["_id"]?.toString()
            is String    -> autor
            is Autor     -> autor.id
            else         -> null
        }
    }
}
