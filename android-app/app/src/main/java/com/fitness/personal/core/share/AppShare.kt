package com.fitness.personal.core.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object AppShare {
    fun shareApk(context: Context) {
        val apk = File(context.cacheDir, "MyLife.apk").also { target ->
            File(context.applicationInfo.sourceDir).copyTo(target, overwrite = true)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apk
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "MyLife 健身训练记录应用")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri("MyLife", uri)
        }
        context.startActivity(Intent.createChooser(intent, "分享 MyLife"))
    }
}
