package br.edu.iftm.contextpriority.ui.auth

import br.edu.iftm.contextpriority.MainDispatcherRule
import br.edu.iftm.contextpriority.core.CredentialError
import br.edu.iftm.contextpriority.data.Account
import br.edu.iftm.contextpriority.data.AuthException
import br.edu.iftm.contextpriority.data.AuthFailure
import br.edu.iftm.contextpriority.data.AuthGateway

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Testes do ViewModel de login e cadastro.
 */
class AuthViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val gateway = FakeGateway()

    /**
     * Dados inválidos mostram os erros sem chamar o Firebase.
     */
    @Test
    fun invalidSignInShowsErrorsWithoutCallingFirebase() {
        val model = AuthViewModel(gateway, AuthMode.SIGN_IN)
        model.onEmailChange("ana")
        model.submit()
        assertEquals(setOf(CredentialError.EMAIL_INVALID, CredentialError.PASSWORD_SHORT), model.state.value.errors)
        assertEquals(0, gateway.calls)
    }

    /**
     * Um login válido guarda a conta e encerra o carregamento.
     */
    @Test
    fun validSignInStoresTheAccount() {
        val model = AuthViewModel(gateway, AuthMode.SIGN_IN)
        model.onEmailChange(" ana@iftm.edu.br ")
        model.onPasswordChange("segredo")
        model.submit()
        assertEquals(Account("uid-1", "Ana"), model.state.value.account)
        assertEquals("ana@iftm.edu.br", gateway.lastEmail)
        assertFalse(model.state.value.loading)
    }

    /**
     * Uma recusa do Firebase aparece como falha, sem conta.
     */
    @Test
    fun rejectedSignInShowsTheFailure() {
        gateway.failure = AuthFailure.INVALID_CREDENTIALS
        val model = AuthViewModel(gateway, AuthMode.SIGN_IN)
        model.onEmailChange("ana@iftm.edu.br")
        model.onPasswordChange("errada1")
        model.submit()
        assertEquals(AuthFailure.INVALID_CREDENTIALS, model.state.value.failure)
        assertNull(model.state.value.account)
        assertFalse(model.state.value.loading)
    }

    /**
     * Depois do primeiro envio, cada edição revalida e apaga a falha anterior.
     */
    @Test
    fun editingAfterSubmitRevalidates() {
        gateway.failure = AuthFailure.NETWORK
        val model = AuthViewModel(gateway, AuthMode.SIGN_IN)
        model.onEmailChange("ana@iftm.edu.br")
        model.onPasswordChange("segredo")
        model.submit()
        model.onPasswordChange("123")
        assertEquals(setOf(CredentialError.PASSWORD_SHORT), model.state.value.errors)
        assertNull(model.state.value.failure)
    }

    /**
     * Antes do primeiro envio, digitar não mostra erros.
     */
    @Test
    fun typingBeforeSubmitShowsNoErrors() {
        val model = AuthViewModel(gateway, AuthMode.SIGN_UP)
        model.onNameChange(" ")
        model.onConfirmationChange("x")
        assertEquals(emptySet<CredentialError>(), model.state.value.errors)
    }

    /**
     * O cadastro confere nome e confirmação, e envia nome e e-mail sem espaços nas pontas.
     */
    @Test
    fun signUpChecksNameAndConfirmation() {
        val model = AuthViewModel(gateway, AuthMode.SIGN_UP)
        model.onEmailChange("ana@iftm.edu.br")
        model.onPasswordChange("segredo")
        model.onConfirmationChange("segredx")
        model.submit()
        assertEquals(setOf(CredentialError.NAME_EMPTY, CredentialError.PASSWORD_MISMATCH), model.state.value.errors)
        model.onNameChange("  Ana ")
        model.onConfirmationChange("segredo")
        model.submit()
        assertEquals("Ana", gateway.lastName)
        assertEquals(Account("uid-1", "Ana"), model.state.value.account)
    }

    /**
     * Gateway falso que responde na hora e registra as chamadas.
     */
    private class FakeGateway : AuthGateway {

        var failure: AuthFailure? = null

        var calls = 0

        var lastEmail: String? = null

        var lastName: String? = null

        override val current: Account? = null

        override val isConfigured: Boolean = true

        /**
         * Responde o login com a falha configurada ou com a conta de teste.
         *
         * @param email e-mail enviado.
         * @param password senha enviada.
         * @return a conta ou a falha.
         */
        override suspend fun signIn(email: String, password: String): Result<Account> {
            calls++
            lastEmail = email
            return answer()
        }

        /**
         * Responde o cadastro com a falha configurada ou com a conta de teste.
         *
         * @param name nome enviado.
         * @param email e-mail enviado.
         * @param password senha enviada.
         * @return a conta ou a falha.
         */
        override suspend fun signUp(name: String, email: String, password: String): Result<Account> {
            calls++
            lastName = name
            lastEmail = email
            return answer()
        }

        /**
         * Não faz nada, não há sessão de verdade.
         */
        override fun signOut() = Unit

        /**
         * Resposta configurada para o teste.
         *
         * @return a falha configurada, ou a conta de teste.
         */
        private fun answer(): Result<Account> =
            failure?.let { Result.failure(AuthException(it)) } ?: Result.success(Account("uid-1", "Ana"))
    }
}
