package br.edu.iftm.contextpriority.ui.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.Priority
import br.edu.iftm.contextpriority.core.Stage
import br.edu.iftm.contextpriority.core.Task
import br.edu.iftm.contextpriority.core.TaskContext
import br.edu.iftm.contextpriority.core.TaskFilter
import br.edu.iftm.contextpriority.ui.components.Choice
import br.edu.iftm.contextpriority.ui.components.EmptyNote
import br.edu.iftm.contextpriority.ui.components.SectionLabel
import br.edu.iftm.contextpriority.ui.components.TaskRow
import br.edu.iftm.contextpriority.ui.components.label
import br.edu.iftm.contextpriority.ui.theme.Palette

/**
 * Lista de pendências com filtros rápidos por status e prioridade.
 *
 * @param model ViewModel da lista.
 * @param padding espaço reservado pela barra de navegação.
 * @param onOpenTask abre a edição de uma pendência.
 */
@Composable
fun TasksScreen(model: TasksViewModel, padding: PaddingValues, onOpenTask: (Long) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf<Task?>(null) }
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
            Text(stringResource(R.string.tasks_title), style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Filters(state.filter, model::toggleStage, model::togglePriority)
        }
        if (state.items.isEmpty() && !state.loading) {
            item {
                EmptyNote(stringResource(if (state.filter == TaskFilter()) R.string.tasks_empty else R.string.tasks_empty_filtered))
            }
        }
        items(state.items, key = { it.id }) { task ->
            TaskRow(
                task = task,
                now = state.now,
                onClick = { onOpenTask(task.id) },
                onAdvance = { model.advance(task) },
                onLongClick = { deleting = task }
            )
        }
    }
    state.blocked?.let { context -> BlockedDialog(context, model::dismissBlocked) }
    deleting?.let { task ->
        DeleteDialog(onConfirm = { model.delete(task); deleting = null }, onDismiss = { deleting = null })
    }
}

/**
 * Filtros de status e de prioridade, cada um numa linha que rola de lado.
 *
 * @param filter filtros escolhidos.
 * @param onStage liga ou desliga um filtro de etapa.
 * @param onPriority liga ou desliga um filtro de prioridade.
 */
@Composable
private fun Filters(filter: TaskFilter, onStage: (Stage) -> Unit, onPriority: (Priority) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        SectionLabel(stringResource(R.string.filter_status))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Stage.entries.forEach { stage ->
                Choice(stringResource(stage.label), filter.stage == stage, { onStage(stage) })
            }
        }
        SectionLabel(stringResource(R.string.filter_priority), Modifier.padding(top = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Priority.entries.forEach { priority ->
                Choice(stringResource(priority.label), filter.priority == priority, { onPriority(priority) })
            }
        }
    }
}

/**
 * Aviso de que o contexto está no limite e não aceita reabrir uma pendência.
 *
 * @param context contexto cheio.
 * @param onDismiss fecha o aviso.
 */
@Composable
private fun BlockedDialog(context: TaskContext, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.SurfaceHigh,
        text = { Text(stringResource(R.string.blocked_message, stringResource(context.label)), style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_ok), color = Palette.Ivory)
            }
        }
    )
}

/**
 * Confirmação antes de apagar uma pendência.
 *
 * @param onConfirm apaga a pendência.
 * @param onDismiss fecha sem apagar.
 */
@Composable
fun DeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.SurfaceHigh,
        title = { Text(stringResource(R.string.delete_confirm_title)) },
        text = { Text(stringResource(R.string.delete_confirm_text), color = Palette.TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_delete), color = Palette.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = Palette.TextSecondary)
            }
        }
    )
}
