package com.example.html2apk

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.widget.*
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var preview: WebView
    private var importedHtml: File? = null

    private val pickFile = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 16)
            setBackgroundColor(0xFFF4F7FC.toInt())
        }

        val title = TextView(this).apply {
            text = "HTML2APK Builder"
            textSize = 25f
            setTextColor(0xFF102A56.toInt())
            setTypeface(null, 1)
        }
        outer.addView(title)

        val subtitle = TextView(this).apply {
            text = "HTML / ZIP / Website → Android App"
            textSize = 13f
            setTextColor(0xFF64748B.toInt())
            setPadding(0, 4, 0, 18)
        }
        outer.addView(subtitle)

        val nameInput = EditText(this).apply {
            hint = "App name (e.g. My Website)"
            singleLine = true
        }
        outer.addView(nameInput)

        val packageInput = EditText(this).apply {
            hint = "Package name (e.g. com.example.myapp)"
            setText("com.example.myapp")
            singleLine = true
        }
        outer.addView(packageInput)

        val urlInput = EditText(this).apply {
            hint = "https://example.com"
            singleLine = true
            inputType =  Uri.parse("https://example.com").let { 0x00000011 }
        }
        outer.addView(urlInput)

        val urlButton = button("Load Website") {
            val url = urlInput.text.toString().trim()
            if (url.startsWith("https://") || url.startsWith("http://")) {
                preview.loadUrl(url)
                status.text = "Website loaded for preview. First load needs internet."
            } else {
                status.text = "Enter a valid http:// or https:// address."
            }
        }
        outer.addView(urlButton)

        outer.addView(button("Choose HTML / ZIP File") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                    "text/html", "application/zip", "application/x-zip-compressed"
                ))
            }
            startActivityForResult(intent, pickFile)
        })

        outer.addView(button("Preview Imported HTML") {
            val file = importedHtml
            if (file != null && file.exists()) {
                preview.loadUrl(Uri.fromFile(file).toString())
                status.text = "Local HTML preview loaded."
            } else {
                status.text = "Choose an HTML or ZIP file first."
            }
        })

        outer.addView(button("Build APK") {
            status.text = "Build engine is not included in this starter version. The next development stage must add an Android-compatible compiler, resource packager, DEX tool and APK signer."
        })

        status = TextView(this).apply {
            text = "Ready. Select an HTML file, ZIP file, or website URL."
            textSize = 13f
            setTextColor(0xFF334155.toInt())
            setPadding(0, 12, 0, 12)
        }
        outer.addView(status)

        preview = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        outer.addView(preview, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(outer)
    }

    private fun button(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickFile || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            val displayName = queryName(uri)
            val input = contentResolver.openInputStream(uri) ?: error("Cannot open file")
            val workDir = File(cacheDir, "imported").apply { mkdirs() }

            if (displayName.endsWith(".zip", true)) {
                val zip = ZipInputStream(input)
                var found: File? = null
                var entry = zip.nextEntry
                while (entry != null) {
                    val safeName = entry.name.replace("\\", "/")
                    if (!entry.isDirectory && !safeName.split("/").any { it == ".." }) {
                        val out = File(workDir, safeName)
                        out.parentFile?.mkdirs()
                        FileOutputStream(out).use { output -> zip.copyTo(output) }
                        if (safeName.substringAfterLast("/").equals("index.html", true)) {
                            found = out
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                zip.close()
                importedHtml = found ?: workDir.walkTopDown()
                    .firstOrNull { it.isFile && it.extension.equals("html", true) }
                status.text = if (importedHtml != null)
                    "ZIP extracted. HTML entry point: ${importedHtml!!.name}"
                else "ZIP extracted, but no HTML file was found."
            } else {
                val target = File(workDir, "index.html")
                input.use { source -> FileOutputStream(target).use { source.copyTo(it) } }
                importedHtml = target
                status.text = "HTML file imported successfully."
            }
        } catch (e: Exception) {
            status.text = "Import failed: ${e.message}"
        }
    }

    private fun queryName(uri: Uri): String {
        var name = "upload.html"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) name = cursor.getString(index)
        }
        return name
    }

    override fun onDestroy() {
        if (::preview.isInitialized) preview.destroy()
        super.onDestroy()
    }
}
