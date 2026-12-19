package com.example.gymtracker.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reproduce una animación SVG incluida en `assets` dentro de un WebView transparente,
 * no interactivo y ajustado al contenedor.
 *
 * El SVG puede usar las variables CSS `--ex-figure`, `--ex-detail`, `--ex-accent` y
 * `--ex-bench`; este composable las rellena con los colores del tema actual.
 */
@Composable
fun ExerciseAnimationView(
    assetPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val svg by produceState<String?>(initialValue = null, assetPath) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(assetPath).bufferedReader().use { it.readText() }
            }.getOrNull()
        }
    }

    val scheme = MaterialTheme.colorScheme
    val figure = scheme.onSurface
    // Debe coincidir con el fondo real de la tarjeta para que los "recortes" se lean.
    val detail = scheme.surfaceContainerLowest
    val accent = scheme.primary
    val bench = scheme.outline

    val markup = svg ?: return
    val html = remember(markup, figure, detail, accent, bench) {
        buildAnimationHtml(
            svg = markup,
            figure = figure,
            detail = detail,
            accent = accent,
            bench = bench,
        )
    }

    Box(modifier = modifier.semantics { this.contentDescription = contentDescription }) {
        AndroidView(
            factory = { ctx -> AnimationWebView(ctx) },
            update = { view ->
                if (view.loadedHtml != html) {
                    view.loadedHtml = html
                    view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            onRelease = { view ->
                view.stopLoading()
                view.clearHistory()
                view.destroy()
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
private class AnimationWebView(context: Context) : WebView(context) {

    var loadedHtml: String? = null

    init {
        setBackgroundColor(AndroidColor.TRANSPARENT)
        isScrollbarFadingEnabled = false
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        isNestedScrollingEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        isFocusable = false
        isClickable = false
        isLongClickable = false
        isHapticFeedbackEnabled = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Evita que el renderer se congele como proceso cache mientras la tarjeta
            // está en pantalla (provocaba ANR y frames congelados en el emulador).
            setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
        }

        settings.apply {
            // Solo ejecuta el script local que respeta "reducir movimiento".
            javaScriptEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = true
            cacheMode = WebSettings.LOAD_NO_CACHE
            textZoom = 100
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    isAlgorithmicDarkeningAllowed = false

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ->
                    @Suppress("DEPRECATION")
                    forceDark = WebSettings.FORCE_DARK_OFF
            }
        }
    }
}

private fun buildAnimationHtml(
    svg: String,
    figure: Color,
    detail: Color,
    accent: Color,
    bench: Color,
): String {
    val variables = buildString {
        append("--ex-figure:").append(figure.toCssHex()).append(';')
        append("--ex-detail:").append(detail.toCssHex()).append(';')
        append("--ex-accent:").append(accent.toCssHex()).append(';')
        append("--ex-bench:").append(bench.toCssHex()).append(';')
    }
    return """
        <!DOCTYPE html>
        <html lang="es" style="$variables">
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
        <style>
          /* Algunas versiones de WebView resuelven mal las alturas en % y vh
             (el bloque contenedor queda en 0). El SVG se escala por ancho,
             conservando su relación 340:200. */
          html, body { margin: 0; padding: 0; width: 100%; background: transparent; overflow: visible; }
          body { touch-action: none; }
          body > svg { display: block; width: 100%; height: auto; }
          * { -webkit-user-select: none; user-select: none; -webkit-tap-highlight-color: transparent; }
        </style>
        </head>
        <body>
        $svg
        <script>
          (function () {
            if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
              var svg = document.querySelector('svg');
              if (svg && svg.pauseAnimations) svg.pauseAnimations();
            }
          })();
        </script>
        </body>
        </html>
    """.trimIndent()
}

private fun Color.toCssHex(): String =
    String.format(Locale.ROOT, "#%06X", toArgb() and 0xFFFFFF)
