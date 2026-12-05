package com.mrskillfull.sxgestao.ui.configuracoes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mrskillfull.sxgestao.data.repository.TemaRepository
import com.mrskillfull.sxgestao.model.EscalaFonte
import com.mrskillfull.sxgestao.model.TemaAplicativo

class TemaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TemaRepository(application)
    val tema = repository.tema
    val escalaFonte = repository.escalaFonte

    fun selecionar(tema: TemaAplicativo) = repository.selecionar(tema)
    fun selecionarEscalaFonte(escala: EscalaFonte) = repository.selecionarEscalaFonte(escala)
}
