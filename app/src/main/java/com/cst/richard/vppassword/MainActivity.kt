package com.cst.richard.vppassword

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import com.cst.richard.vppassword.ui.AppLanguage
import com.cst.richard.vppassword.ui.VPPasswordApp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.lastPickedUri = uri
            viewModel.pickBackground(uri)
        }
    }

    private val importDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    val content = reader.readText()
                    if (content.startsWith("VPP_ENCRYPTED:")) {
                        viewModel.updatePendingImport(content.removePrefix("VPP_ENCRYPTED:"))
                    } else {
                        viewModel.importData(
                            content,
                            onComplete = { size ->
                                Toast.makeText(
                                    this,
                                    AppLanguage.t(
                                        "Successfully imported $size records",
                                        "成功导入 $size 条",
                                        "成功導入 $size 條",
                                        "$size 件のレコードをインポートしました",
                                        "$size enregistrements importés",
                                        "$size Datensätze importiert",
                                        "${size}개 항목을 가져왔습니다",
                                        "Se importaron $size registros"
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onError = {
                                Toast.makeText(
                                    this,
                                    AppLanguage.t(
                                        "Parsing or import failed",
                                        "解析或导入失败",
                                        "解析或導入失敗",
                                        "解析またはインポートに失敗しました",
                                        "Échec de l'analyse ou de l'importation",
                                        "Parsing oder Import fehlgeschlagen",
                                        "파싱 또는 가져오기 실패",
                                        "Fallo al analizar o importar"
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    AppLanguage.t(
                        "Import failed", "导入失败", "導入失敗", "インポートに失敗しました",
                        "Échec de l'importation", "Import fehlgeschlagen", "가져오기 실패", "Importación fallida"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private val exportDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    contentResolver.openOutputStream(uri)?.let { os ->
                        viewModel.writeExportToStream(os) {
                            Toast.makeText(
                                this,
                                AppLanguage.t(
                                    "File exported", "文件已导出", "文件已導出", "ファイルをエクスポートしました",
                                    "Fichier exporté", "Datei exportiert", "파일을 내보냈습니다", "Archivo exportado"
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        AppLanguage.t(
                            "Export failed", "导出失败", "導出失敗", "エクスポートに失敗しました",
                            "Échec de l'exportation", "Export fehlgeschlagen", "내보내기 실패", "Exportación fallida"
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        setHighRefreshRate()
        setContent {
            val allowScreenshots by viewModel.allowScreenshots.collectAsState()
            LaunchedEffect(allowScreenshots) {
                if (allowScreenshots) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            VPPasswordApp(
                viewModel = viewModel,
                onPickImageTrigger = {
                    pickImageLauncher.launch(arrayOf("image/*"))
                },
                onExportTrigger = { format, entries, pwd, destination ->
                    viewModel.prepareExport(format, entries, pwd) {
                        val (ext, mime) = when (format) {
                            MainViewModel.ExportFormat.JSON,
                            MainViewModel.ExportFormat.JSON_ENCRYPTED -> "json" to "application/json"
                            MainViewModel.ExportFormat.CSV,
                            MainViewModel.ExportFormat.CSV_ENCRYPTED -> "csv" to "text/csv"
                            MainViewModel.ExportFormat.MARKDOWN -> "md" to "text/markdown"
                            MainViewModel.ExportFormat.PDF -> "pdf" to "application/pdf"
                        }
                        val dateStr = SimpleDateFormat("dd_MM", Locale.getDefault()).format(Date())
                        val fileName = "vppwd_$dateStr.$ext"

                        if (destination == MainViewModel.ExportDestination.SHARE) {
                            shareExportFile(fileName, mime)
                        } else {
                            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = mime
                                putExtra(Intent.EXTRA_TITLE, fileName)
                            }
                            exportDocumentLauncher.launch(intent)
                        }
                    }
                },
                onImportTrigger = {
                    importDocumentLauncher.launch(arrayOf("*/*"))
                }
            )
        }
    }

    private fun shareExportFile(fileName: String, mime: String) {
        try {
            val exportDir = File(cacheDir, "exports").apply { if (!exists()) mkdirs() }
            val file = File(exportDir, fileName)
            viewModel.writeExportToStream(file.outputStream()) {
                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, AppLanguage.t("Share Backup", "分享备份")))
            }
        } catch (e: Exception) {
            Toast.makeText(
                this,
                AppLanguage.t("Share failed", "分享失败") + ": ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Suppress("DEPRECATION")
    private fun setHighRefreshRate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    this.display
                } else {
                    windowManager.defaultDisplay
                }
                val maxMode = display?.supportedModes?.maxByOrNull { it.refreshRate } ?: return
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = maxMode.modeId
                }
            }
        } catch (_: Exception) {
        }
    }
}
