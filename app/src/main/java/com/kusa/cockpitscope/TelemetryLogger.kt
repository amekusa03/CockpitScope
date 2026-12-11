package com.kusa.cockpitscope

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TelemetryLogger(private val context: Context) {

    private var printWriter: PrintWriter? = null
    private var currentFile: File? = null
    private var isLogging = false

    private var rawPrintWriter: PrintWriter? = null
    private var rawFile: File? = null
    private var isRawLogging = false

    fun startLogging(): String? {
        if (isLogging) return currentFile?.absolutePath

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "telemetry_$timeStamp.csv"
        
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val file = File(dir, fileName)
        
        try {
            val fos = FileOutputStream(file)
            printWriter = PrintWriter(fos)
            printWriter?.println("timestamp,id,value")
            
            currentFile = file
            isLogging = true
            return file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun logData(id: String, value: Float) {
        if (!isLogging) return
        
        val timestamp = System.currentTimeMillis()
        printWriter?.println("$timestamp,$id,$value")
    }

    fun stopLogging() {
        if (!isLogging) return
        
        printWriter?.flush()
        printWriter?.close()
        printWriter = null
        isLogging = false
    }

    fun isLogging(): Boolean = isLogging

    fun startRawLogging(): String? {
        if (isRawLogging) return rawFile?.absolutePath

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "can_sniff_$timeStamp.txt"

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val file = File(dir, fileName)

        try {
            val fos = FileOutputStream(file)
            rawPrintWriter = PrintWriter(fos)
            rawFile = file
            isRawLogging = true
            rawPrintWriter?.println("=== CAN Sniffing Log Started at ${Date()} ===")
            rawPrintWriter?.flush()
            return file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun logRawLine(line: String) {
        if (!isRawLogging) return
        val timestamp = System.currentTimeMillis()
        rawPrintWriter?.println("[$timestamp] $line")
        rawPrintWriter?.flush()
    }

    fun stopRawLogging() {
        if (!isRawLogging) return

        rawPrintWriter?.println("=== CAN Sniffing Log Stopped at ${Date()} ===")
        rawPrintWriter?.flush()
        rawPrintWriter?.close()
        rawPrintWriter = null
        isRawLogging = false
    }

    fun isRawLogging(): Boolean = isRawLogging

    fun getLogs(): List<File> {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        return dir?.listFiles { file -> file.extension == "csv" }?.toList() ?: emptyList()
    }
}
