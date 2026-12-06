package br.edu.iftm.contextpriority.ui.capacity

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.ContextLoad
import br.edu.iftm.contextpriority.core.Limit
import br.edu.iftm.contextpriority.ui.components.CapacityPips
import br.edu.iftm.contextpriority.ui.components.ContextDot
import br.edu.iftm.contextpriority.ui.components.Panel
import br.edu.iftm.contextpriority.ui.components.SectionLabel
import br.edu.iftm.contextpriority.ui.components.color
import br.edu.iftm.contextpriority.ui.components.label
import br.edu.iftm.contextpriority.ui.theme.Numbers
import br.edu.iftm.contextpriority.ui.theme.Palette

/**
 * Limite de pendências ativas de cada contexto e a conta do usuário.
 *
 * @param model ViewModel da tela.
 * @param padding espaço reservado pela barra de navegação.
 * @param onSignedOut volta ao login depois de sair.
 */
@Composable
fun CapacityScreen(model: CapacityViewModel, padding: PaddingValues, onSignedOut: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.signedOut) {
        if (state.signedOut) {
            onSignedOut()
        }
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        modifier = Modifier.fillMaxWidth().padding(top = padding.calculateTopPadding())
    ) {
        item {
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(stringResource(R.string.capacity_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.capacity_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.TextSecondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        items(state.loads, key = { it.context.name }) { load ->
            LimitCard(load, { model.decrease(load.context) }, { model.increase(load.context) })
        }
        item {
            SectionLabel(stringResource(R.string.section_account), Modifier.padding(top = 16.dp))
        }
        item {
            AccountCard(state.name, model::signOut)
        }
    }
}

/**
 * Cartão de um contexto com o limite ajustável e as ativas de agora.
 *
 * @param load situação do contexto.
 * @param onDecrease diminui o limite.
 * @param onIncrease aumenta o limite.
 */
@Composable
private fun LimitCard(load: ContextLoad, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ContextDot(load.context, 10.dp)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(load.context.label), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Stepper(load.limit, onDecrease, onIncrease)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                CapacityPips(load.active, load.limit.value, load.context.color)
                Spacer(Modifier.width(10.dp))
                Text(
                    pluralStringResource(R.plurals.active_now, load.active, load.active),
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary
                )
            }
            if (load.active > load.limit.value) {
                Text(
                    stringResource(R.string.over_limit),
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/**
 * Botões de menos e mais em volta do limite.
 *
 * @param limit limite atual.
 * @param onDecrease diminui o limite.
 * @param onIncrease aumenta o limite.
 */
@Composable
private fun Stepper(limit: Limit, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    val colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Palette.SurfaceHighest, contentColor = Palette.TextPrimary)
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = onDecrease, enabled = limit.previous() != null, colors = colors) {
            Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.decrease_limit))
        }
        Text(
            limit.value.toString(),
            style = MaterialTheme.typography.titleLarge.merge(Numbers),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 36.dp)
        )
        FilledTonalIconButton(onClick = onIncrease, enabled = limit.next() != null, colors = colors) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.increase_limit))
        }
    }
}

/**
 * Cartão da conta com o nome do usuário e o botão de sair.
 *
 * @param name nome do usuário.
 * @param onSignOut encerra a sessão.
 */
@Composable
private fun AccountCard(name: String, onSignOut: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(18.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onSignOut, border = BorderStroke(1.dp, Palette.Outline)) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Palette.TextSecondary)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_sign_out), color = Palette.TextPrimary)
            }
        }
    }
}
