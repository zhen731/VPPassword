package com.cst.richard.vppassword

import android.app.assist.AssistStructure
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveInfo
import android.service.autofill.SaveRequest
import android.text.InputType
import android.view.View
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
class VPAutofillService : AutofillService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private data class ParsedFields(
        var usernameId: AutofillId? = null,
        var passwordId: AutofillId? = null,
        var usernameValue: String? = null,
        var passwordValue: String? = null,
        var webDomain: String? = null,
        var packageName: String? = null
    )

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback
    ) {
        val structure = request.fillContexts.lastOrNull()?.structure ?: run {
            callback.onSuccess(null)
            return
        }

        val fields = parseStructure(structure)
        if (fields.usernameId == null && fields.passwordId == null) {
            callback.onSuccess(null)
            return
        }

        val job = serviceScope.launch {
            try {
                val dao = AppDatabase.getDatabase(applicationContext).passwordDao()
                val entries = dao.getPasswordEntriesOnce().map { SecurityUtils.decryptEntry(it) }
                if (entries.isEmpty()) {
                    callback.onSuccess(null)
                    return@launch
                }

                // Prioritize entries matching web domain or target app package name
                val matchHint = (fields.webDomain ?: fields.packageName ?: "").lowercase()
                val sorted = entries.sortedByDescending { entry ->
                    val name = entry.projectName.lowercase()
                    when {
                        matchHint.isNotEmpty() && (matchHint.contains(name) || name.contains(matchHint)) -> 2
                        matchHint.isNotEmpty() && name.split(" ", ".", "-").any { it.length >= 3 && matchHint.contains(it) } -> 1
                        else -> 0
                    }
                }

                val responseBuilder = FillResponse.Builder()
                sorted.take(20).forEach { entry ->
                    val presentation = RemoteViews(packageName, R.layout.autofill_item).apply {
                        setTextViewText(R.id.autofill_title, entry.projectName.ifBlank { "VPPassword" })
                        setTextViewText(R.id.autofill_subtitle, entry.account.ifBlank { "••••••••" })
                    }

                    val datasetBuilder = Dataset.Builder(presentation)
                    var hasField = false
                    fields.usernameId?.let { id ->
                        if (entry.account.isNotEmpty()) {
                            datasetBuilder.setValue(id, AutofillValue.forText(entry.account))
                            hasField = true
                        }
                    }
                    fields.passwordId?.let { id ->
                        if (entry.password.isNotEmpty()) {
                            datasetBuilder.setValue(id, AutofillValue.forText(entry.password))
                            hasField = true
                        }
                    }
                    if (hasField) {
                        responseBuilder.addDataset(datasetBuilder.build())
                    }
                }

                // Allow Android to prompt saving new credentials back to VPPassword
                val saveIds = listOfNotNull(fields.usernameId, fields.passwordId).toTypedArray()
                if (saveIds.isNotEmpty() && fields.passwordId != null) {
                    val saveType = if (fields.usernameId != null) {
                        SaveInfo.SAVE_DATA_TYPE_USERNAME or SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    } else {
                        SaveInfo.SAVE_DATA_TYPE_PASSWORD
                    }
                    responseBuilder.setSaveInfo(SaveInfo.Builder(saveType, saveIds).build())
                }

                callback.onSuccess(responseBuilder.build())
            } catch (e: Exception) {
                callback.onSuccess(null)
            }
        }

        cancellationSignal.setOnCancelListener { job.cancel() }
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        val structure = request.fillContexts.lastOrNull()?.structure ?: run {
            callback.onSuccess()
            return
        }
        val fields = parseStructure(structure)
        val password = fields.passwordValue?.trim().orEmpty()
        if (password.isEmpty()) {
            callback.onSuccess()
            return
        }

        val account = fields.usernameValue?.trim().orEmpty()
        val projectName = fields.webDomain?.takeIf { it.isNotBlank() }
            ?: fields.packageName?.substringAfterLast('.')?.replaceFirstChar { it.uppercase() }
            ?: "Saved Account"

        serviceScope.launch {
            try {
                val dao = AppDatabase.getDatabase(applicationContext).passwordDao()
                dao.insert(
                    SecurityUtils.encryptEntry(
                        PasswordEntry(
                            projectName = projectName,
                            account = account,
                            password = password,
                            category = 0
                        )
                    )
                )
                callback.onSuccess()
            } catch (e: Exception) {
                callback.onFailure(e.message)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun parseStructure(structure: AssistStructure): ParsedFields {
        val result = ParsedFields(packageName = structure.activityComponent?.packageName)
        for (i in 0 until structure.windowNodeCount) {
            val root = structure.getWindowNodeAt(i).rootViewNode
            traverseNode(root, result)
        }
        return result
    }

    private fun traverseNode(node: AssistStructure.ViewNode, result: ParsedFields) {
        if (result.webDomain == null && !node.webDomain.isNullOrBlank()) {
            result.webDomain = node.webDomain
        }

        val autofillId = node.autofillId
        if (autofillId != null) {
            val hints = node.autofillHints?.map { it.lowercase() } ?: emptyList()
            val idEntry = node.idEntry?.lowercase().orEmpty()
            val hintText = node.hint?.lowercase().orEmpty()
            val inputType = node.inputType
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            val textValue = node.autofillValue?.takeIf { it.isText }?.textValue?.toString()

            val isPassword = hints.any { it.contains(View.AUTOFILL_HINT_PASSWORD) || it.contains("password") } ||
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD ||
                idEntry.contains("pass") || idEntry.contains("pwd") ||
                hintText.contains("password") || hintText.contains("密码")

            val isUsername = !isPassword && (
                hints.any {
                    it.contains(View.AUTOFILL_HINT_USERNAME) ||
                        it.contains(View.AUTOFILL_HINT_EMAIL_ADDRESS) ||
                        it.contains("user") || it.contains("email") || it.contains("phone")
                } ||
                    variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS ||
                    idEntry.contains("user") || idEntry.contains("email") || idEntry.contains("account") || idEntry.contains("login") ||
                    hintText.contains("username") || hintText.contains("email") || hintText.contains("账号") || hintText.contains("邮箱") || hintText.contains("手机")
                )

            if (isPassword && result.passwordId == null) {
                result.passwordId = autofillId
                result.passwordValue = textValue
            } else if (isUsername && result.usernameId == null) {
                result.usernameId = autofillId
                result.usernameValue = textValue
            }
        }

        for (i in 0 until node.childCount) {
            traverseNode(node.getChildAt(i), result)
        }
    }
}
