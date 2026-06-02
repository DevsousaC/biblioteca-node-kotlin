package com.example.bibliotecadigital.util

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.ProgressBar
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

// ── Snackbar helpers ─────────────────────────────────────────────────────────
fun View.snackbar(msg: String, length: Int = Snackbar.LENGTH_LONG) {
    Snackbar.make(this, msg, length).show()
}

fun View.snackbarErro(msg: String) {
    Snackbar.make(this, "❌ $msg", Snackbar.LENGTH_LONG).show()
}

fun View.snackbarSucesso(msg: String) {
    Snackbar.make(this, "✅ $msg", Snackbar.LENGTH_SHORT).show()
}

// ── Dialog de confirmação ─────────────────────────────────────────────────────
fun Context.dialogConfirmacao(
    titulo: String,
    mensagem: String,
    textoBotaoConfirmar: String = "Confirmar",
    onConfirmar: () -> Unit
) {
    AlertDialog.Builder(this)
        .setTitle(titulo)
        .setMessage(mensagem)
        .setPositiveButton(textoBotaoConfirmar) { _, _ -> onConfirmar() }
        .setNegativeButton("Cancelar", null)
        .show()
}

// ── Requisição segura com tratamento de erro ─────────────────────────────────
fun <T> LifecycleOwner.requisicaoSegura(
    rootView: View,
    loading: ProgressBar? = null,
    chamada: suspend () -> Response<T>,
    onSucesso: (T) -> Unit,
    onErro: ((String) -> Unit)? = null
) {
    lifecycleScope.launch {
        loading?.visibility = View.VISIBLE
        try {
            val response = withContext(Dispatchers.IO) { chamada() }
            if (response.isSuccessful && response.body() != null) {
                onSucesso(response.body()!!)
            } else {
                val msg = "Erro ${response.code()}: ${response.message()}"
                onErro?.invoke(msg) ?: rootView.snackbarErro(msg)
            }
        } catch (e: IOException) {
            val msg = "Sem conexão com o servidor. Verifique se o backend está rodando."
            onErro?.invoke(msg) ?: rootView.snackbarErro(msg)
        } catch (e: Exception) {
            val msg = "Erro inesperado: ${e.localizedMessage}"
            onErro?.invoke(msg) ?: rootView.snackbarErro(msg)
        } finally {
            loading?.visibility = View.GONE
        }
    }
}

// ── Visibilidade ─────────────────────────────────────────────────────────────
fun View.visivel()    { visibility = View.VISIBLE }
fun View.invisivel()  { visibility = View.INVISIBLE }
fun View.sumido()     { visibility = View.GONE }
