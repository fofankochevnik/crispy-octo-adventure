package com.zte.wifihacker.utils

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Загрузка словарей для словарных атак.
 */
object DictionaryLoader {
    
    const val DEFAULT_WORDLIST = "/usr/share/dict/words"
    const val RUS_WORDLIST = "dict-rus.txt"
    const val TOP1000 = "top1000.txt"
    
    /**
     * Загрузка слов из файла.
     */
    fun loadDictionary(context: Context, resourceName: String): List<String> {
        return try {
            val words = mutableListOf<String>()
            val inputStream = context.assets.open(resourceName)
            
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val cleaned = line?.trim()?.removeSurrounding("\"")?.removeSurrounding("'") ?: continue
                    if (cleaned.isNotEmpty()) {
                        words.add(cleaned.lowercase())
                    }
                }
            }
            words
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * Загрузка слова по порядку.
     */
    fun getWordAt(index: Int, list: List<String>): String {
        return if (index >= 0 && index < list.size) {
            list[index]
        } else {
            list[0]
        }
    }
    
    /**
     * Генерация слов с заменой одной буквы.
     */
    fun mutateWord(word: String, characterSet: String = "abcdefghijklmnopqrstuvwxyz"): List<String> {
        val words = mutableListOf<String>()
        
        for (i in word.indices) {
            for (char in characterSet) {
                val mutated = word.toCharArray()
                mutated[i] = char
                words.add(String(mutated).lowercase())
            }
        }
        
        return words.distinct()
    }
}
