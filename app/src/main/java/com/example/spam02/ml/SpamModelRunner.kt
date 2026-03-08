package com.artex.droidaudit.ml

import android.content.Context
import android.util.Log
import com.artex.droidaudit.data.ThreatLevel
import org.json.JSONObject
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

class SpamModelRunner(context: Context) {

    private var interpreter: Interpreter? = null
    private val vocab = mutableMapOf<String, Int>()

    val isReady: Boolean
        get() = interpreter != null && vocab.isNotEmpty()

    init {
        try {
            // 1. Load the Model manually using the core Interpreter
            val modelBuffer = loadModelFile(context, "spam_classifier.tflite")
            interpreter = Interpreter(modelBuffer)

            // 2. Load the Vocabulary Dictionary
            loadVocabulary(context)
            Log.d("SpamModelRunner", "Model and Vocabulary loaded successfully")
        } catch (e: Exception) {
            Log.e("SpamModelRunner", "Failed to load model or vocab: ${e.message}")
        }
    }

    // 🔥 NEW: Reads the raw .tflite file from the assets folder into memory
    private fun loadModelFile(context: Context, modelName: String): ByteBuffer {
        val fileDescriptor = context.assets.openFd(modelName)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun loadVocabulary(context: Context) {
        try {
            val jsonString = context.assets.open("vocab.json").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)

            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                vocab[key] = jsonObject.getInt(key)
            }
        } catch (e: Exception) {
            Log.e("SpamModelRunner", "Error parsing vocab.json", e)
        }
    }

    fun classifyText(text: String): ThreatLevel {
        if (interpreter == null || vocab.isEmpty()) {
            Log.e("SpamModelRunner", "CRITICAL: ML Model or Vocab is offline! Defaulting to SAFE.")
            return ThreatLevel.SAFE
        }

        // 1. Convert text to mathematical array [100 features]
        val tokenizedArray = tokenizeAndPad(text)

        // 2. Prepare Inputs and Outputs for the Interpreter
        // Model expects input shape [1, 100] and outputs shape [1, 1]
        val inputArray = arrayOf(tokenizedArray)
        val outputArray = arrayOf(FloatArray(1))

        return try {
            // 3. Run Inference directly on the arrays!
            interpreter!!.run(inputArray, outputArray)

            // Extract the single spam score from the output array
            val spamScore = outputArray[0][0]

            Log.d("SpamModelRunner", "Text: '$text' | Spam Score: $spamScore")

            // 4. Threshold Evaluation (Sigmoid output is 0.0 to 1.0)
            if (spamScore > 0.40f) {
                ThreatLevel.SPAM
            } else {
                ThreatLevel.SAFE
            }

        } catch (e: Exception) {
            Log.e("SpamModelRunner", "Inference failed! Error: ${e.message}")
            ThreatLevel.SAFE
        }
    }

    private fun tokenizeAndPad(text: String): FloatArray {
        val maxLen = 100
        val result = FloatArray(maxLen) { 0f }

        val words = text.lowercase().split(Regex("\\W+")).filter { it.isNotEmpty() }

        val tokens = mutableListOf<Float>()
        for (word in words) {
            val tokenId = vocab[word]
            if (tokenId != null && tokenId < 10000) {
                tokens.add(tokenId.toFloat())
            }
        }

        val startIndex = maxOf(0, tokens.size - maxLen)
        val truncatedTokens = tokens.subList(startIndex, tokens.size)

        val paddingOffset = maxLen - truncatedTokens.size
        for (i in truncatedTokens.indices) {
            result[paddingOffset + i] = truncatedTokens[i]
        }

        return result
    }

    fun closeModel() {
        interpreter?.close()
    }
}