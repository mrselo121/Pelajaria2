package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.navigation.PelajariaNavGraph
import com.example.ui.theme.PelajariaTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private val appCheckInitLock = Any()

@Volatile
private var isAppCheckProviderInstalled = false

fun configureAppCheck(context: Context, intent: Intent?) {
    synchronized(appCheckInitLock) {
        if (isAppCheckProviderInstalled) {
            Log.d(TAG, "App Check provider already installed; skipping duplicate installAppCheckProviderFactory() call.")
            return
        }

        try {
            val appContext = context.applicationContext ?: context
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }

            val firebaseApp = FirebaseApp.getInstance()
            val firebaseAppCheck = FirebaseAppCheck.getInstance()
            val buildType = if (BuildConfig.DEBUG) "debug" else "release"
            Log.d(
                TAG,
                "Initializing Firebase App Check: buildType=$buildType packageName=${appContext.packageName} projectId=${firebaseApp.options.projectId}",
            )

            if (BuildConfig.DEBUG) {
                val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
                if (!debugToken.isNullOrEmpty()) {
                    val persistenceKey = firebaseApp.persistenceKey
                    val prefs = appContext.getSharedPreferences(
                        "$DEBUG_STORE_PREFIX$persistenceKey",
                        Context.MODE_PRIVATE
                    )
                    prefs.edit()
                        .putString(DEBUG_SECRET_KEY, debugToken)
                        .commit()
                    Log.d(TAG, "App Check debug secret configured successfully from intent extra.")
                } else {
                    Log.w(TAG, "No debug token found in Intent extra. DebugAppCheckProviderFactory will use local debug secret. Check Logcat for 'Enter this debug secret' if App Check fails.")
                }

                firebaseAppCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                isAppCheckProviderInstalled = true
                Log.d(TAG, "Provider installed: DebugAppCheckProviderFactory (buildType=debug).")
            } else {
                val resId = appContext.resources.getIdentifier(
                    RECAPTCHA_SITE_KEY_RES,
                    "string",
                    appContext.packageName
                )
                if (resId == 0) {
                    Log.e(
                        TAG,
                        "App Check release setup failed: string resource '$RECAPTCHA_SITE_KEY_RES' not found in package '${appContext.packageName}'.",
                    )
                    return
                }

                val siteKey = appContext.getString(resId).trim()
                if (siteKey.isEmpty()) {
                    Log.e(
                        TAG,
                        "App Check release setup failed: string resource '$RECAPTCHA_SITE_KEY_RES' is blank.",
                    )
                    return
                }

                firebaseAppCheck.installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                isAppCheckProviderInstalled = true
                Log.d(
                    TAG,
                    "Provider installed: RecaptchaAppCheckProviderFactory (buildType=release, siteKeyConfigured=true, siteKeyLength=${siteKey.length}).",
                )
            }

            // Safe diagnostics: Check token acquisition status without exposing token contents
            firebaseAppCheck.getAppCheckToken(false)
                .addOnSuccessListener { tokenResult ->
                    Log.d(
                        TAG,
                        "Startup App Check token check succeeded: tokenLength=${tokenResult.token.length} expireTimeMillis=${tokenResult.expireTimeMillis}",
                    )
                }
                .addOnFailureListener { e ->
                    Log.e(
                        TAG,
                        "Startup App Check token check failed: type=${e.javaClass.name} message=${e.localizedMessage}",
                        e,
                    )
                }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase App Check: type=${e.javaClass.name} message=${e.localizedMessage}", e)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            PelajariaTheme {
                PelajariaNavGraph()
            }
        }
    }
}
