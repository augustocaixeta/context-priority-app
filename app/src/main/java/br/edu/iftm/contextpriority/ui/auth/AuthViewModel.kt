package br.edu.iftm.contextpriority.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import br.edu.iftm.contextpriority.core.CredentialError
import br.edu.iftm.contextpriority.core.checkSignIn
import br.edu.iftm.contextpriority.core.checkSignUp
import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.data.AuthException
import br.edu.iftm.contextpriority.data.AuthFailure
import br.edu.iftm.contextpriority.data.AuthGateway

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

/**
 * Formulário atendido pela tela.
 */
enum class AuthMode {
    SIGN_IN,
    SIGN_UP
}

/**
 * Estado da tela de login ou cadastro.
 *
 * @property name nome digitado, usado só no cadastro.
 * @property email e-mail digitado.
 * @property password senha digitada.
 * @property confirmation repetição da senha, usada só no cadastro.
 * @property errors problemas nos campos, mostrados depois do primeiro envio.
 * @property failure recusa do Firebase no último envio, se houve.
 * @property loading true enquanto o Firebase responde.
 * @property account conta autenticada, preenchida quando a tela deve seguir para o painel.
 */
data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val errors: Set<CredentialError> = emptySet(),
    val failure: AuthFailure? = null,
    val loading: Boolean = false,
    val account: Account? = null
)

/**
 * Valida os campos e conversa com o Firebase no login e no cadastro.
 *
 * @param gateway entrada e saída da sessão.
 * @param mode formulário atendido.
 */
class AuthViewModel(private val gateway: AuthGateway, private val mode: AuthMode) : ViewModel() {

    private val mutableState = MutableStateFlow(AuthUiState())

    private var submitted = false

    /**
     * Estado observado pela tela.
     */
    val state: StateFlow<AuthUiState> = mutableState.asStateFlow()

    /**
     * Atualiza o nome digitado.
     *
     * @param value novo texto.
     */
    fun onNameChange(value: String) = edit { it.copy(name = value) }

    /**
     * Atualiza o e-mail digitado.
     *
     * @param value novo texto.
     */
    fun onEmailChange(value: String) = edit { it.copy(email = value) }

    /**
     * Atualiza a senha digitada.
     *
     * @param value novo texto.
     */
    fun onPasswordChange(value: String) = edit { it.copy(password = value) }

    /**
     * Atualiza a repetição da senha.
     *
     * @param value novo texto.
     */
    fun onConfirmationChange(value: String) = edit { it.copy(confirmation = value) }

    /**
     * Valida os campos e, sem problemas, envia ao Firebase.
     */
    fun submit() {
        submitted = true
        val current = mutableState.updateAndGet { it.copy(errors = problemsIn(it), failure = null) }
        if (current.errors.isNotEmpty() || current.loading) {
            return
        }
        mutableState.update { it.copy(loading = true) }
        viewModelScope.launch {
            val result = send(current)
            mutableState.update {
                it.copy(loading = false, account = result.getOrNull(), failure = result.exceptionOrNull()?.let(::failureOf))
            }
        }
    }

    /**
     * Aplica uma edição, apaga a falha anterior e, depois do primeiro envio, revalida os campos.
     *
     * @param change alteração no estado.
     */
    private fun edit(change: (AuthUiState) -> AuthUiState) {
        mutableState.update { current ->
            val next = change(current).copy(failure = null)
            if (submitted) next.copy(errors = problemsIn(next)) else next
        }
    }

    /**
     * Problemas nos campos do formulário atendido.
     *
     * @param state estado com os campos.
     * @return os problemas encontrados.
     */
    private fun problemsIn(state: AuthUiState): Set<CredentialError> = when (mode) {
        AuthMode.SIGN_IN -> checkSignIn(state.email, state.password)
        AuthMode.SIGN_UP -> checkSignUp(state.name, state.email, state.password, state.confirmation)
    }

    /**
     * Envia os campos ao Firebase, sem os espaços das pontas do nome e do e-mail.
     *
     * @param state estado com os campos já validados.
     * @return a conta, ou a falha.
     */
    private suspend fun send(state: AuthUiState): Result<Account> = when (mode) {
        AuthMode.SIGN_IN -> gateway.signIn(state.email.trim(), state.password)
        AuthMode.SIGN_UP -> gateway.signUp(state.name.trim(), state.email.trim(), state.password)
    }
}

/**
 * Motivo de uma falha devolvida pelo gateway.
 *
 * @param throwable falha recebida.
 * @return o motivo, ou [AuthFailure.UNKNOWN] quando a falha não veio do gateway.
 */
private fun failureOf(throwable: Throwable): AuthFailure = (throwable as? AuthException)?.failure ?: AuthFailure.UNKNOWN
