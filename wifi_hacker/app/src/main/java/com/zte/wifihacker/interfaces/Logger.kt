package com.zte.wifihacker.interfaces

/**
 * Интерфейс логгера для отладки и пользовательских сообщений.
 */
interface Logger {
    fun info(message: String)
    fun warning(message: String)
    fun error(message: String)
    fun success(message: String)
    fun phase(phaseName: String, message: String)
}
