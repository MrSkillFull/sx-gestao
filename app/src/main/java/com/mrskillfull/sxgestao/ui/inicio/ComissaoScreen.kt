package com.mrskillfull.sxgestao.ui.inicio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrskillfull.sxgestao.R
import com.mrskillfull.sxgestao.model.*
import com.mrskillfull.sxgestao.ui.atendimentos.*
import com.mrskillfull.sxgestao.ui.components.*
import java.time.*

@Composable
fun ComissaoScreen(
    barbeiroId: String,
    semana: Long,
    voltar: () -> Unit,
    vm: PainelViewModel = gestaoViewModel { PainelViewModel(it) },
    detalhe: ((String) -> Unit)? = null,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val segunda = LocalDate.ofEpochDay(semana)

    LaunchedEffect(semana) { vm.semana(segunda) }

    val barbeiro = state.barbeiros.find { it.id == barbeiroId }
    val confirmacao = state.confirmacoes.find { it.barbeiroId == barbeiroId && it.semanaInicioLocal == semana }
    val atendimentosBarbeiro = remember(state.registrosSemana, barbeiroId) {
        state.registrosSemana.filter { it.atendimento.barbeiroId == barbeiroId }
    }
    var desfazer by remember { mutableStateOf(false) }
    val mostrarFeedback = LocalMostrarFeedback.current

    LaunchedEffect(state.mensagem) {
        state.mensagem?.let { mostrarFeedback?.invoke(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SXGestaoTopBar(
            titulo = "Comissão semanal",
            voltar = voltar
        )

        if (state.carregando || state.semana != segunda) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        Erro(state.erro)
        if (mostrarFeedback == null) {
            state.mensagem?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        }

        // Barber Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_barber),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        barbeiro?.nome ?: "Carregando barbeiro…",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    "Período: ${segunda.format(formatoData)} a ${segunda.plusDays(6).format(formatoData)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Summary & Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Situação da apuração",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadge(
                        texto = if (confirmacao == null) "Pendente" else "Confirmada",
                        tipo = if (confirmacao == null) StatusTipo.ALERTA else StatusTipo.SUCESSO
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                if (state.semana == segunda) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                "Valor apurado",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                reais(state.resumo.comissoes[barbeiroId] ?: 0),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Produção na semana",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                reais(state.resumo.faturamentoPorBarbeiro[barbeiroId] ?: 0),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (confirmacao != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Valor confirmado: ${reais(confirmacao.valorConfirmadoCentavos)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val local = LocalDateTime.ofInstant(Instant.ofEpochMilli(confirmacao.confirmadoEmUtcMs), ZoneId.systemDefault())
                        Text(
                            "Confirmada em ${local.format(formatoData)} às ${local.format(formatoHora)} (${ZoneId.systemDefault().id})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = { desfazer = true },
                        enabled = !state.gravando,
                        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Desfazer confirmação", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Button(
                        onClick = { vm.confirmar(barbeiroId, segunda) },
                        enabled = !state.gravando && !state.carregando && barbeiro != null,
                        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text(if (state.gravando) "Confirmando…" else "Confirmar pagamento")
                    }
                }
            }
        }

        // Section: Extrato de atendimentos da semana
        if (state.semana == segunda && !state.carregando) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Atendimentos da semana (${atendimentosBarbeiro.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )

                if (atendimentosBarbeiro.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Nenhum atendimento válido neste período.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    atendimentosBarbeiro.forEach { registro ->
                        val a = registro.atendimento
                        val liquido = RegrasFinanceiras.liquido(registro.itens.map { it.precoAplicadoCentavos to it.descontoCentavos })
                        val comissaoItem = RegrasFinanceiras.comissao(liquido, a.taxaAplicadaBp)
                        val servicosTexto = registro.itens.joinToString(", ") { item ->
                            state.servicos.find { it.id == item.servicoId }?.nome ?: "Serviço"
                        }
                        val cardConteudo: @Composable () -> Unit = {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "${registro.horarioLocal().format(formatoData)} · ${registro.horarioLocal().format(formatoHora)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        servicosTexto,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Líquido: ${reais(liquido)} · Taxa ${decimal(a.taxaAplicadaBp.toLong())}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            reais(comissaoItem),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "comissão",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (detalhe != null) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_chevron_right),
                                            contentDescription = "Ver atendimento",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (detalhe != null) {
                            OutlinedCard(
                                onClick = { detalhe(a.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) { cardConteudo() }
                        } else {
                            OutlinedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) { cardConteudo() }
                        }
                    }
                }
            }
        }
    }

    if (desfazer && confirmacao != null) {
        AlertDialog(
            onDismissRequest = { desfazer = false },
            title = { Text("Desfazer confirmação?") },
            text = {
                Text(
                    "${barbeiro?.nome} · ${segunda.format(formatoData)} a ${segunda.plusDays(6).format(formatoData)} · ${reais(confirmacao.valorConfirmadoCentavos)}. A comissão voltará a ficar pendente. Atendimentos e recebimentos serão preservados."
                )
            },
            confirmButton = {
                TextButton(onClick = { desfazer = false; vm.desfazer(barbeiroId, segunda) }) {
                    Text("Desfazer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { desfazer = false }) { Text("Voltar") }
            }
        )
    }
}
