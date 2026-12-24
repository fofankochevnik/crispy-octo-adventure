package com.zte.wifihacker

import android.content.Context
import java.io.File

/**
 * Служба для загрузки словарей паролей
 */
class DictionaryLoader(private val context: Context) {

    companion object {
        const val DICT_FILE = "passwords.txt"
        const val COMMON_DICT = "common_passwords.txt"
    }

    fun loadCommonDictionary(): List<String> {
        val file = File(context.filesDir, COMMON_DICT)
        if (!file.exists()) {
            createCommonDictionary(file)
        }
        return file.readLines()
    }

    fun loadCustomDictionary(filename: String): List<String> {
        val file = File(context.filesDir, filename)
        return if (file.exists()) {
            file.readLines()
        } else {
            emptyList()
        }
    }

    fun createCommonDictionary(file: File) {
        val commonPasswords = listOf(
            "12345678",
            "123456789",
            "1234567890",
            "password",
            "1234567",
            "123456",
            "12345",
            "123456789123",
            "qwerty",
            "abc123",
            "111111",
            "123123",
            "123321",
            "dragon",
            "master",
            "sunshine",
            "princess",
            "football",
            "baseball",
            "hello",
            "letmein",
            "welcome",
            "trustno1",
            "admin",
            "monkey",
            "password1",
            "passw0rd",
            "qwerty123",
            "1234qwer",
            "test1234",
            "qwerty1234",
            "admin123",
            "password123",
            "letmein123",
            "welcome123",
            "123456789a",
            "abcd1234",
            "qwerty12345"
        )

        file.writeText(commonPasswords.joinToString("\n"))
    }

    fun savePasswordList(filename: String, passwords: List<String>) {
        val file = File(context.filesDir, filename)
        file.writeText(passwords.joinToString("\n"))
    }
}
