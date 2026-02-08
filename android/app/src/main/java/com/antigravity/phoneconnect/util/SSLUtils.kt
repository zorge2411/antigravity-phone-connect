package com.antigravity.phoneconnect.util

import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Utility class for SSL certificate handling.
 * Provides support for self-signed certificates in development.
 */
object SSLUtils {

    /**
     * Creates a TrustManager that accepts all certificates.
     * WARNING: Only use this in development/debug builds!
     */
    fun createTrustManager(): X509TrustManager {
        return object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
                // Accept all client certificates
            }

            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
                // Accept all server certificates
            }

            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return arrayOf()
            }
        }
    }

    /**
     * Creates an SSLSocketFactory that accepts all certificates.
     * WARNING: Only use this in development/debug builds!
     */
    fun createSSLSocketFactory(): SSLSocketFactory? {
        return try {
            val trustAllCerts = arrayOf<TrustManager>(createTrustManager())
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            sslContext.socketFactory
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
