package br.edu.iftm.contextpriority.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException

import kotlinx.coroutines.test.runTest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Testes da autenticação sem Firebase configurado e da tradução dos erros do Firebase.
 */
class AuthTest {

    /**
     * Sem o google-services.json, nenhuma sessão existe e todo envio responde que falta configurar.
     */
    @Test
    fun unconfiguredGatewayRefusesEverything() = runTest {
        val gateway = UnconfiguredAuthGateway
        assertFalse(gateway.isConfigured)
        assertNull(gateway.current)
        assertEquals(AuthFailure.NOT_CONFIGURED, failureIn(gateway.signIn("ana@iftm.edu.br", "segredo")))
        assertEquals(AuthFailure.NOT_CONFIGURED, failureIn(gateway.signUp("Ana", "ana@iftm.edu.br", "segredo")))
        gateway.signOut()
    }

    /**
     * O nome do perfil é usado quando existe, e o começo do e-mail quando não existe.
     */
    @Test
    fun displayNameFallsBackToTheEmail() {
        assertEquals("Ana", displayNameOf("Ana", "ana@iftm.edu.br"))
        assertEquals("ana", displayNameOf(" ", "ana@iftm.edu.br"))
        assertEquals("ana", displayNameOf(null, "ana@iftm.edu.br"))
        assertEquals("", displayNameOf(null, null))
    }

    /**
     * Falta de rede e excesso de tentativas são reconhecidos pelo tipo da exceção.
     */
    @Test
    fun networkAndThrottlingAreRecognized() {
        assertEquals(AuthFailure.NETWORK, failureOf(FirebaseNetworkException("offline")))
        assertEquals(AuthFailure.TOO_MANY_REQUESTS, failureOf(FirebaseTooManyRequestsException("slow down")))
    }

    /**
     * Os códigos do Firebase viram o motivo correspondente, e um código desconhecido vira falha genérica.
     */
    @Test
    fun firebaseCodesBecomeFailures() {
        assertEquals(AuthFailure.INVALID_CREDENTIALS, failureOf(FirebaseAuthException("ERROR_INVALID_CREDENTIAL", "x")))
        assertEquals(AuthFailure.EMAIL_IN_USE, failureOf(FirebaseAuthException("ERROR_EMAIL_ALREADY_IN_USE", "x")))
        assertEquals(AuthFailure.WEAK_PASSWORD, failureOf(FirebaseAuthException("ERROR_WEAK_PASSWORD", "x")))
        assertEquals(AuthFailure.UNKNOWN, failureOf(FirebaseAuthException("ERROR_SOMETHING_NEW", "x")))
        assertEquals(AuthFailure.UNKNOWN, failureOf(IllegalStateException()))
    }

    /**
     * O resultado convertido mantém o sucesso e a falha já traduzida, e traduz as demais.
     */
    @Test
    fun resultsAreTranslatedOnce() {
        val success = Result.success(1)
        assertSame(success.getOrNull(), success.asAuthResult().getOrNull())
        val known = AuthException(AuthFailure.EMAIL_IN_USE)
        assertSame(known, Result.failure<Int>(known).asAuthResult().exceptionOrNull())
        assertEquals(AuthFailure.NETWORK, failureIn(Result.failure<Int>(FirebaseNetworkException("offline")).asAuthResult()))
    }

    /**
     * Motivo guardado em um resultado com falha.
     *
     * @param result resultado avaliado.
     * @return o motivo, ou null quando o resultado não é uma falha de autenticação.
     */
    private fun failureIn(result: Result<*>): AuthFailure? = (result.exceptionOrNull() as? AuthException)?.failure
}
