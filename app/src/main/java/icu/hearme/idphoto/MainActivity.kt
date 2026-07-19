package icu.hearme.idphoto

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import icu.hearme.idphoto.fram.NavHosts
import icu.hearme.idphoto.model.IDViewModel
import icu.hearme.idphoto.page.PaperPrintApp
import icu.hearme.idphoto.page.PdfBookletPrintApp
import icu.hearme.idphoto.ui.theme.证件照Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val intentAction = intent?.action
            val mimeType = intent?.type

            when {
                (intentAction == Intent.ACTION_VIEW || intentAction == Intent.ACTION_SEND) && mimeType == "application/pdf" -> {
                    val targetPdfUri = extractUriFromIntent(intent)
                    if (targetPdfUri != null) {
                        PdfBookletPrintApp(pdfUri = targetPdfUri)
                    } else {
                        MySootheApp()
                    }
                }

                intentAction == Intent.ACTION_SEND && mimeType?.startsWith("image/") == true -> {
                    val uri = extractUriFromIntent(intent)
                    uri?.let { PaperPrintApp(listOf(it)) } ?: MySootheApp()
                }

                intentAction == Intent.ACTION_SEND_MULTIPLE && mimeType?.startsWith("image/") == true -> {
                    val uris = extractMultipleUrisFromIntent(intent)
                    uris?.let { PaperPrintApp(it) } ?: MySootheApp()
                }

                else -> {
                    MySootheApp()
                }
            }
        }
    }

    private fun extractUriFromIntent(intent: Intent?): Uri? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_VIEW) {
            return intent.data
        }
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else -> @Suppress("DEPRECATION")
            intent.getParcelableExtra<Parcelable>(Intent.EXTRA_STREAM) as? Uri
        }
    }

    private fun extractMultipleUrisFromIntent(intent: Intent?): List<Uri>? {
        if (intent == null) return null
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else -> @Suppress("DEPRECATION") {
                intent.getParcelableArrayListExtra<Parcelable>(Intent.EXTRA_STREAM)
                    ?.filterIsInstance<Uri>()
                    ?: emptyList()
            }
        }
    }
}

@Composable
fun MySootheApp(){
    val navController = rememberNavController()
    val viewModel: IDViewModel = viewModel()

    证件照Theme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavHosts(viewModel, modifier = Modifier.padding(innerPadding), navController)
        }
    }
}
