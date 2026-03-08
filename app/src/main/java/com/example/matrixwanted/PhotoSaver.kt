package com.example.matrixwanted

import android.content.Context
import android.os.Environment
import java.io.File

object PhotoSaver {
    private const val FOLDER_NAME = "wanteds"
    private const val BASE_NAME = "murder"

    fun getNextFileName(context: Context): String {
        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val wantedDir = File(picturesDir, FOLDER_NAME)
        if (!wantedDir.exists()) wantedDir.mkdirs()

        var index = 1
        while (File(wantedDir, "${BASE_NAME}$index.png").exists()) {
            index++
        }
        return File(wantedDir, "${BASE_NAME}$index.png").absolutePath
    }
}