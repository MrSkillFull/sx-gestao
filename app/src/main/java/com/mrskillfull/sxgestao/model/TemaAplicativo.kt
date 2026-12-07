package com.mrskillfull.sxgestao.model

enum class TemaAplicativo {
    SISTEMA, LARANJA, PRETO, CLARO;

    companion object {
        fun doValorSalvo(valor: String?): TemaAplicativo =
            entries.firstOrNull { it.name == valor } ?: SISTEMA
    }
}
