package com.example.bibliotecadigital.data.network

import com.example.bibliotecadigital.data.model.ApiResponse
import com.example.bibliotecadigital.data.model.Autor
import com.example.bibliotecadigital.data.model.Livro
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ─── AUTORES ─────────────────────────────────────────────────────────────

    /** GET /api/autores — lista todos os autores */
    @GET("autores")
    suspend fun listarAutores(
        @Query("nome")          nome: String?          = null,
        @Query("nacionalidade") nacionalidade: String? = null,
        @Query("page")          page: Int              = 1,
        @Query("limit")         limit: Int             = 50
    ): Response<ApiResponse<List<Autor>>>

    /** GET /api/autores/:id — busca autor por ID */
    @GET("autores/{id}")
    suspend fun buscarAutor(
        @Path("id") id: String
    ): Response<ApiResponse<Autor>>

    /** POST /api/autores — cria novo autor */
    @POST("autores")
    suspend fun criarAutor(
        @Body autor: Autor
    ): Response<ApiResponse<Autor>>

    /** PUT /api/autores/:id — atualiza autor */
    @PUT("autores/{id}")
    suspend fun atualizarAutor(
        @Path("id") id: String,
        @Body autor: Autor
    ): Response<ApiResponse<Autor>>

    /** DELETE /api/autores/:id — remove autor */
    @DELETE("autores/{id}")
    suspend fun deletarAutor(
        @Path("id") id: String
    ): Response<ApiResponse<Any>>

    // ─── LIVROS ──────────────────────────────────────────────────────────────

    /** GET /api/livros — lista todos os livros */
    @GET("livros")
    suspend fun listarLivros(
        @Query("titulo")    titulo: String?    = null,
        @Query("genero")    genero: String?    = null,
        @Query("disponivel") disponivel: Boolean? = null,
        @Query("page")      page: Int          = 1,
        @Query("limit")     limit: Int         = 50
    ): Response<ApiResponse<List<Livro>>>

    /** GET /api/livros/:id — busca livro por ID (com autor populado) */
    @GET("livros/{id}")
    suspend fun buscarLivro(
        @Path("id") id: String
    ): Response<ApiResponse<Livro>>

    /** POST /api/livros — cria novo livro */
    @POST("livros")
    suspend fun criarLivro(
        @Body livro: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<Livro>>

    /** PUT /api/livros/:id — atualiza livro */
    @PUT("livros/{id}")
    suspend fun atualizarLivro(
        @Path("id") id: String,
        @Body livro: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<Livro>>

    /** DELETE /api/livros/:id — remove livro */
    @DELETE("livros/{id}")
    suspend fun deletarLivro(
        @Path("id") id: String
    ): Response<ApiResponse<Any>>
}
