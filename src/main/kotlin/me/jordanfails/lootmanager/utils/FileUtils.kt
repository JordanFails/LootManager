package me.jordanfails.lootmanager.utils

import java.io.File
import java.io.IOException

object FileUtils {
    @JvmStatic
    fun createFile(file: File): Boolean {
        try {
            return file.createNewFile()
        } catch (e: IOException) {
            throw RuntimeException(e)
        }
    }

    @JvmStatic
    fun deleteFile(file: File): Boolean {
        return file.delete()
    }

    @JvmStatic
    fun truncateFile(file: File): Boolean {
        deleteFile(file)
        return createFile(file)
    }
}