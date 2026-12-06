package br.edu.iftm.contextpriority.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.Summary
import br.edu.iftm.contextpriority.ui.components.CapacityPips
import br.edu.iftm.contextpriority.ui.components.ContextDot
import br.edu.iftm.contextpriority.ui.components.EmptyNote
import br.edu.iftm.contextpriority.ui.components.Panel
import br.edu.iftm.contextpriority.ui.components.Pill
import br.edu.iftm.contextpriority.ui.components.ProgressTrack
import br.edu.iftm.contextpriority.ui.components.SectionLabel
import br.edu.iftm.contextpriority.ui.components.TaskRow
import br.edu.iftm.contextpriority.ui.components.color
import br.edu.iftm.contextpriority.ui.components.label
import br.edu.iftm.contextpriority.ui.components.longDate
import br.edu.iftm.contextpriority.ui.theme.Numbers
import br.edu.iftm.contextpriority.ui.theme.Palette

/**
 * Painel inicial com o resumo global, a carga de cada contexto e o que pede atenção.
 *
 * @param model ViewModel do painel.
 * @param padding espaço reservado pela barra de navegação.
 * @param onOpenTask abre a edição de uma pendência.
 */
@Composable
fun DashboardScreen(model: DashboardViewModel, padding: PaddingValues, onOpenTask: (Long) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = padding.calculateBottomPadding() + 96.dp
        ),
        modifier = Modifier.fillMaxWidth().padding(top = padding.calculateTopPadding())
    ) {
        item {
            Header(state.name, if (state.loading) "" else longDate(state.now))
        }
        item {
            SummaryCard(state.summary)
        }
        item {
            SectionLabel(stringResource(R.string.section_contexts), Modifier.padding(top = 12.dp, bottom = 2.dp))
        }
        items(state.loads, key = { it.context.name }) { load ->
            ContextCard(load)
        }
        item {
            SectionLabel(stringResource(R.string.section_attention), Modifier.padding(top = 12.dp, bottom = 2.dp))
        }
        if (state.attention.isEmpty()) {
            item {
                EmptyNote(stringResource(R.string.attention_empty))
            }
        }
        items(state.attention, key = { it.id }) { task ->
            TaskRow(task, state.now, onClick = { onOpenTask(task.id) })
        }
    }
}

/**
 * Saudação com o primeiro nome do usuário e a data de hoje.
 *
 * @param name nome do usuário.
 * @param date data por extenso.
 */
@Composable
private fun Header(name: String, date: String) {
    Column(Modifier.padding(bottom = 8.dp)) {
        Text(date, style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
        Spacer(Modifier.height(2.dp))
        Text(stringResource(R.string.greeting, name.substringBefore(' ')), style = MaterialTheme.typography.headlineMedium)
    }
}

/**
 * Cartão com os indicadores consolidados e a barra da taxa de resolução.
 *
 * @param summary indicadores consolidados.
 */
@Composable
private fun SummaryCard(summary: Summary) {
    Panel(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp).height(78.dp)) {
            Stat(summary.open.toString(), stringResource(R.string.summary_open), Modifier.weight(1f))
            Divider()
            Stat(summary.doneThisWeek.toString(), stringResource(R.string.summary_done_week), Modifier.weight(1.3f).padding(start = 16.dp))
            Divider()
            Stat(
                stringResource(R.string.percent, summary.resolutionRate),
                stringResource(R.string.summary_resolution),
                Modifier.weight(1f).padding(start = 16.dp)
            )
        }
        ProgressTrack(
            fraction = summary.resolutionRate / 100f,
            color = Palette.Ivory,
            height = 4.dp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
        )
    }
}

/**
 * Um indicador do resumo: número grande e legenda.
 *
 * @param value número exibido.
 * @param caption legenda abaixo do número.
 * @param modifier modificador aplicado ao indicador.
 */
@Composable
private fun Stat(value: String, caption: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.displaySmall.merge(Numbers))
        Spacer(Modifier.height(4.dp))
        Text(caption, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary, maxLines = 2)
    }
}

/**
 * Linha vertical fina entre os indicadores.
 */
@Composable
private fun Divider() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(Palette.Outline))
}

/**
 * Cartão de um contexto: vagas em uso, progresso das concluídas e alertas de prazo.
 *
 * @param load situação do contexto.
 */
@Composable
private fun ContextCard(load: ContextLoad) {
    val accent = load.context.color
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ContextDot(load.context, 10.dp)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(load.context.label), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    stringResource(R.string.progress_done, load.percentDone),
                    style = MaterialTheme.typography.labelMedium.merge(Numbers),
                    color = Palette.TextSecondary
                )
            }
            ProgressTrack(load.percentDone / 100f, accent)
            Row(verticalAlignment = Alignment.CenterVertically) {
                CapacityPips(load.active, load.limit.value, accent)
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.capacity_usage, load.active, load.limit.value),
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                if (load.isFull) {
                    Pill(stringResource(R.string.capacity_full), accent, Palette.SurfaceHighest)
                }
            }
            Alerts(load)
        }
    }
}

/**
 * Alertas de prazo do contexto, ou a confirmação de que tudo está em dia.
 *
 * @param load situação do contexto.
 */
@Composable
private fun Alerts(load: ContextLoad) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (load.overdue > 0) {
            Pill(pluralStringResource(R.plurals.overdue_count, load.overdue, load.overdue), Palette.Red, Palette.RedContainer)
        }
        if (load.dueSoon > 0) {
            Pill(pluralStringResource(R.plurals.due_soon_count, load.dueSoon, load.dueSoon), Palette.Amber, Palette.AmberContainer)
        }
        if (load.overdue == 0 && load.dueSoon == 0) {
            Pill(stringResource(R.string.all_on_track), Palette.Green, Palette.GreenContainer)
        }
    }
}
