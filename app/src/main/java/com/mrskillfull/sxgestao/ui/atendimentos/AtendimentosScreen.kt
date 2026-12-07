package com.mrskillfull.sxgestao.ui.atendimentos

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrskillfull.sxgestao.R
import com.mrskillfull.sxgestao.data.repository.FormaPagamento
import com.mrskillfull.sxgestao.model.*
import com.mrskillfull.sxgestao.ui.components.*
import java.time.LocalDate

private enum class FiltroPeriodo(val rotulo: String) {
    TODOS("Todos"),
    HOJE("Hoje"),
    SEMANA("Esta semana"),
}

@Composable
fun AtendimentosScreen(
    novo: () -> Unit = {},
    detalhe: (String) -> Unit = {},
    vm: HistoricoViewModel = gestaoViewModel { HistoricoViewModel(it) }
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var filtroPeriodo by rememberSaveable { mutableStateOf(FiltroPeriodo.TODOS) }
    var filtroBarbeiroId by rememberSaveable { mutableStateOf<String?>(null) }
    var ocultarCancelados by rememberSaveable { mutableStateOf(false) }

    val hoje = remember { LocalDate.now() }
    val semanaAtual = remember(hoje) { CalendarioFinanceiro.semana(hoje) }

    val filtrados = remember(state.registros, filtroPeriodo, filtroBarbeiroId, ocultarCancelados, hoje, semanaAtual) {
        state.registros.filter { registro ->
            val a = registro.atendimento
            val passaPeriodo = when (filtroPeriodo) {
                FiltroPeriodo.TODOS -> true
                FiltroPeriodo.HOJE -> a.diaLocal == hoje.toEpochDay()
                FiltroPeriodo.SEMANA -> a.semanaInicioLocal == semanaAtual
            }
            val passaBarbeiro = filtroBarbeiroId == null || a.barbeiroId == filtroBarbeiroId
            val passaCancelado = !ocultarCancelados || !a.cancelado
            passaPeriodo && passaBarbeiro && passaCancelado
        }
    }

    val agrupados = remember(filtrados) {
        filtrados.groupBy { it.horarioLocal().toLocalDate() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SXGestaoTopBar(
                titulo = "Atendimentos",
                subtitulo = stringResource(R.string.atendimentos_description)
            )
        }

        item {
            Button(
                onClick = novo,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Novo atendimento", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (state.registros.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FiltroPeriodo.entries.forEach { periodo ->
                            FilterChip(
                                selected = filtroPeriodo == periodo,
                                onClick = { filtroPeriodo = periodo },
                                label = { Text(periodo.rotulo) }
                            )
                        }
                        FilterChip(
                            selected = ocultarCancelados,
                            onClick = { ocultarCancelados = !ocultarCancelados },
                            label = { Text("Ocultar cancelados") }
                        )
                    }

                    if (state.barbeiros.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filtroBarbeiroId == null,
                                onClick = { filtroBarbeiroId = null },
                                label = { Text("Todos os barbeiros") }
                            )
                            state.barbeiros.forEach { barbeiro ->
                                FilterChip(
                                    selected = filtroBarbeiroId == barbeiro.id,
                                    onClick = {
                                        filtroBarbeiroId = if (filtroBarbeiroId == barbeiro.id) null else barbeiro.id
                                    },
                                    label = { Text(barbeiro.nome) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.carregando) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        if (state.erro != null) {
            item {
                Erro(state.erro)
                TextButton(onClick = vm::carregar) { Text("Tentar novamente") }
            }
        }

        if (!state.carregando && state.registros.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_receipt),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            "Nenhum atendimento registrado",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Registre os atendimentos realizados na barbearia para acompanhar os relatórios.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (!state.carregando && filtrados.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Nenhum atendimento encontrado para este filtro.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                filtroPeriodo = FiltroPeriodo.TODOS
                                filtroBarbeiroId = null
                                ocultarCancelados = false
                            }
                        ) {
                            Text("Limpar filtros")
                        }
                    }
                }
            }
        }

        agrupados.forEach { (dia, registrosDoDia) ->
            val validosDoDia = registrosDoDia.filterNot { it.atendimento.cancelado }
            val totalDia = RegrasFinanceiras.soma(
                validosDoDia.map { r -> RegrasFinanceiras.liquido(r.itens.map { it.precoAplicadoCentavos to it.descontoCentavos }) }
            )
            val rotuloDia = when (dia) {
                hoje -> "Hoje · ${dia.format(formatoData)}"
                hoje.minusDays(1) -> "Ontem · ${dia.format(formatoData)}"
                else -> dia.format(formatoData)
            }

            item(key = "header_${dia.toEpochDay()}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        rotuloDia,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "${validosDoDia.size} válidos · ${reais(totalDia)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(registrosDoDia, key = { it.atendimento.id }) { registro ->
                val a = registro.atendimento
                val barbeiroNome = state.barbeiros.find { it.id == a.barbeiroId }?.nome ?: "Barbeiro"
                val totalCentavos = RegrasFinanceiras.liquido(registro.itens.map { it.precoAplicadoCentavos to it.descontoCentavos })
                val servicosResumo = registro.itens.joinToString(", ") { item ->
                    state.servicos.find { it.id == item.servicoId }?.nome ?: "Serviço"
                }
                val pagamentoResumo = when {
                    registro.pagamentos.isEmpty() -> "Gratuito"
                    registro.pagamentos.size == 1 -> FormaPagamento.valueOf(registro.pagamentos.single().forma).rotulo()
                    else -> registro.pagamentos.joinToString(" + ") { FormaPagamento.valueOf(it.forma).rotulo() }
                }

                OutlinedCard(
                    onClick = { detalhe(a.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_receipt),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "${registro.horarioLocal().format(formatoData)} · ${registro.horarioLocal().format(formatoHora)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatusBadge(
                                        texto = if (a.cancelado) "Cancelado" else "Registrado",
                                        tipo = if (a.cancelado) StatusTipo.MUTED else StatusTipo.SUCESSO
                                    )
                                }
                                Text(
                                    barbeiroNome,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "$servicosResumo · $pagamentoResumo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    reais(totalCentavos),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = "Ver detalhe",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
