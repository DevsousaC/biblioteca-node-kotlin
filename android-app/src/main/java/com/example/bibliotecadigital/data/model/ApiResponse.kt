package com.example.bibliotecadigital.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("sucesso")      val sucesso: Boolean   = false,
    @SerializedName("mensagem")     val mensagem: String?  = null,
    @SerializedName("erro")         val erro: String?      = null,
    @SerializedName("dados")        val dados: T?          = null,
    @SerializedName("total")        val total: Int?        = null,
    @SerializedName("pagina")       val pagina: Int?       = null,
    @SerializedName("totalPaginas") val totalPaginas: Int? = null
)
