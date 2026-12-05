package com.mrskillfull.sxgestao.model

enum class EscalaFonte(val fator: Float, val rotulo: String) {
    PADRAO(1.0f, "Padrão (100%)"),
    AMPLIADA(1.15f, "Ampliada (115%)"),
    GRANDE(1.30f, "Grande (130%)");

    companion object {
        fun doValorSalvo(valor: String?): EscalaFonte =
            entries.firstOrNull { it.name == valor } ?: PADRAO
    }
}
