package br.edu.iftm.contextpriority.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import br.edu.iftm.contextpriority.R
import br.edu.iftm.contextpriority.core.CredentialError
import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.data.AuthFailure
import br.edu.iftm.contextpriority.ui.components.AppTextField
import br.edu.iftm.contextpriority.ui.components.BrandMark
import br.edu.iftm.contextpriority.ui.components.PrimaryButton
import br.edu.iftm.contextpriority.ui.components.credentialText
import br.edu.iftm.contextpriority.ui.components.message
import br.edu.iftm.contextpriority.ui.theme.Palette

/**
 * Tela de login.
 *
 * @param model ViewModel do login.
 * @param configured false quando o Firebase ainda não foi configurado.
 * @param onSignedIn chamada com a conta depois do login.
 * @param onCreateAccount abre o cadastro.
 */
@Composable
fun SignInScreen(model: AuthViewModel, configured: Boolean, onSignedIn: (Account) -> Unit, onCreateAccount: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.account) {
        state.account?.let(onSignedIn)
    }
    AuthLayout(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        configured = configured,
        failure = state.failure
    ) {
        AppTextField(
            value = state.email,
            onValueChange = model::onEmailChange,
            label = stringResource(R.string.field_email),
            icon = Icons.Outlined.Email,
            error = errorFor(state.errors, CredentialError.EMAIL_INVALID),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        PasswordField(state.password, model::onPasswordChange, stringResource(R.string.field_password), errorFor(state.errors, CredentialError.PASSWORD_SHORT))
        Spacer(Modifier.height(8.dp))
        PrimaryButton(stringResource(R.string.action_sign_in), model::submit, loading = state.loading)
        SwitchLink(stringResource(R.string.no_account), stringResource(R.string.action_sign_up), onCreateAccount)
    }
}

/**
 * Tela de cadastro.
 *
 * @param model ViewModel do cadastro.
 * @param configured false quando o Firebase ainda não foi configurado.
 * @param onSignedUp chamada com a conta depois do cadastro.
 * @param onBack volta para o login.
 */
@Composable
fun SignUpScreen(model: AuthViewModel, configured: Boolean, onSignedUp: (Account) -> Unit, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.account) {
        state.account?.let(onSignedUp)
    }
    AuthLayout(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        configured = configured,
        failure = state.failure
    ) {
        AppTextField(
            value = state.name,
            onValueChange = model::onNameChange,
            label = stringResource(R.string.field_name),
            icon = Icons.Outlined.Person,
            error = errorFor(state.errors, CredentialError.NAME_EMPTY),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        AppTextField(
            value = state.email,
            onValueChange = model::onEmailChange,
            label = stringResource(R.string.field_email),
            icon = Icons.Outlined.Email,
            error = errorFor(state.errors, CredentialError.EMAIL_INVALID),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        PasswordField(state.password, model::onPasswordChange, stringResource(R.string.field_password), errorFor(state.errors, CredentialError.PASSWORD_SHORT))
        PasswordField(
            state.confirmation,
            model::onConfirmationChange,
            stringResource(R.string.field_confirmation),
            errorFor(state.errors, CredentialError.PASSWORD_MISMATCH)
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton(stringResource(R.string.action_sign_up), model::submit, loading = state.loading)
        SwitchLink(stringResource(R.string.has_account), stringResource(R.string.action_sign_in), onBack)
    }
}

/**
 * Estrutura comum do login e do cadastro: marca, título, aviso e campos.
 *
 * @param title título da tela.
 * @param subtitle frase abaixo do título.
 * @param configured false para avisar que o Firebase não foi configurado.
 * @param failure recusa do último envio, se houve.
 * @param fields campos e botões do formulário.
 */
@Composable
private fun AuthLayout(
    title: String,
    subtitle: String,
    configured: Boolean,
    failure: AuthFailure?,
    fields: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMark(52.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.tagline), style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
            }
        }
        Spacer(Modifier.height(36.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = Palette.TextSecondary)
        Spacer(Modifier.height(12.dp))
        if (!configured) {
            Notice(stringResource(AuthFailure.NOT_CONFIGURED.message), Palette.Amber, Palette.AmberContainer)
        } else if (failure != null) {
            Notice(stringResource(failure.message), Palette.Red, Palette.RedContainer)
        }
        fields()
    }
}

/**
 * Campo de senha com o botão de mostrar e ocultar.
 *
 * @param value senha atual.
 * @param onValueChange recebe a senha digitada.
 * @param label rótulo do campo.
 * @param error mensagem de erro, ou null quando o campo está certo.
 */
@Composable
private fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, error: String?) {
    var visible by rememberSaveable { mutableStateOf(false) }
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        icon = Icons.Outlined.Lock,
        error = error,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailing = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(if (visible) R.string.hide_password else R.string.show_password)
                )
            }
        }
    )
}

/**
 * Aviso em destaque acima dos campos.
 *
 * @param text texto do aviso.
 * @param color cor do texto.
 * @param container cor do fundo.
 */
@Composable
private fun Notice(text: String, color: Color, container: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(container)
            .padding(14.dp)
    )
}

/**
 * Pergunta com o link para a outra tela de acesso.
 *
 * @param question pergunta exibida.
 * @param action texto do link.
 * @param onClick ação do link.
 */
@Composable
private fun SwitchLink(question: String, action: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(question, style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
        TextButton(onClick = onClick) {
            Text(action, color = Palette.Ivory, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Mensagem de um problema, quando ele está entre os encontrados.
 *
 * @param errors problemas encontrados.
 * @param error problema procurado.
 * @return o texto do problema, ou null quando ele não aconteceu.
 */
@Composable
private fun errorFor(errors: Set<CredentialError>, error: CredentialError): String? =
    if (error in errors) credentialText(error) else null
