package com.example.mipt_6praktikosdarbas.data.remote

import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Griežta prieigos kontrolė tinklo lygmenyje:
 * blokuoja bet kokią užklausą į api.meteo.lt, jei nėra prisijungusio Firebase vartotojo.
 */
class AuthInterceptor(
    private val firebaseAuth: FirebaseAuth
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val currentUser = firebaseAuth.currentUser
            ?: throw IOException("Neautorizuota užklausa: prieiga prie api.meteo.lt leidžiama tik prisijungusiems vartotojams.")
        return chain.proceed(chain.request())
    }
}
