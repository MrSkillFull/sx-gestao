package com.mrskillfull.sxgestao.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.mrskillfull.sxgestao.model.EscalaFonte
import com.mrskillfull.sxgestao.model.TemaAplicativo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Preferência local do aparelho, independente dos registros e do backup da barbearia. */
class TemaRepository(private val preferencias: SharedPreferences) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences("aparencia", Context.MODE_PRIVATE)
    )

    private val mutableTema = MutableStateFlow(
        TemaAplicativo.doValorSalvo(preferencias.getString("tema", null))
    )
    val tema = mutableTema.asStateFlow()

    private val mutableEscalaFonte = MutableStateFlow(
        EscalaFonte.doValorSalvo(preferencias.getString("escala_fonte", null))
    )
    val escalaFonte = mutableEscalaFonte.asStateFlow()

    fun selecionar(tema: TemaAplicativo) {
        preferencias.edit().putString("tema", tema.name).apply()
        mutableTema.value = tema
    }

    fun selecionarEscalaFonte(escala: EscalaFonte) {
        preferencias.edit().putString("escala_fonte", escala.name).apply()
        mutableEscalaFonte.value = escala
    }
}
