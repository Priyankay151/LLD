import java.io.File
import java.io.PrintWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

/**
 * Minimal Logging Library - Interview Implementation (40 minutes)
 * 
 * Core Requirements:
 * 1. Multiple log levels with hierarchy
 * 2. Thread-safe logging
 * 3. Multiple destinations (Console, File)
 * 4. Basic formatting
 * 5. Simple configuration
 */

// ============================================================================
// Core Data Types
// ============================================================================

enum class LogLevel(val priority: Int) {
    DEBUG(0), INFO(1), WARN(2), ERROR(3);
    
    fun shouldLog(configLevel: LogLevel): Boolean = this.priority >= configLevel.priority
}

data class LogEntry(
    val timestamp: LocalDateTime,
    val level: LogLevel,
    val logger: String,
    val message: String,
    val exception: Throwable? = null
)

// ============================================================================
// Destination Interface & Implementations
// ============================================================================

interface LogDestination {
    fun write(entry: LogEntry)
    fun close()
}

class ConsoleDestination : LogDestination {
    override fun write(entry: LogEntry) {
        val formatted = formatEntry(entry)
        when (entry.level) {
            LogLevel.ERROR -> System.err.println(formatted)
            else -> println(formatted)
        }
    }
    
    override fun close() {} // Nothing to close
    
    private fun formatEntry(entry: LogEntry): String {
        val timestamp = entry.timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        val message = "[$timestamp] [${entry.level}] ${entry.logger}: ${entry.message}"
        return if (entry.exception != null) {
            "$message\n${entry.exception.stackTraceToString()}"
        } else message
    }
}

class FileDestination(private val filePath: String) : LogDestination {
    private val writer: PrintWriter = PrintWriter(File(filePath).bufferedWriter())
    
    @Synchronized
    override fun write(entry: LogEntry) {
        val formatted = formatEntry(entry)
        writer.println(formatted)
        writer.flush() // Ensure immediate write
    }
    
    @Synchronized
    override fun close() {
        writer.close()
    }
    
    private fun formatEntry(entry: LogEntry): String {
        val timestamp = entry.timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val message = "[$timestamp] [${entry.level}] ${entry.logger}: ${entry.message}"
        return if (entry.exception != null) {
            "$message\n${entry.exception.stackTraceToString()}"
        } else message
    }
}

// ============================================================================
// Core Logger Implementation
// ============================================================================

class Logger private constructor(
    private val name: String,
    private val level: LogLevel,
    private val destinations: List<LogDestination>
) {
    companion object {
        private val loggers = ConcurrentHashMap<String, Logger>()
        
        fun getLogger(
            name: String, 
            level: LogLevel = LogLevel.INFO,
            destinations: List<LogDestination> = listOf(ConsoleDestination())
        ): Logger {
            return loggers.computeIfAbsent(name) { Logger(it, level, destinations) }
        }
        
        fun shutdown() {
            loggers.values.forEach { logger ->
                logger.destinations.forEach { it.close() }
            }
            loggers.clear()
        }
    }
    
    fun debug(message: String, exception: Throwable? = null) = log(LogLevel.DEBUG, message, exception)
    fun info(message: String, exception: Throwable? = null) = log(LogLevel.INFO, message, exception)
    fun warn(message: String, exception: Throwable? = null) = log(LogLevel.WARN, message, exception)
    fun error(message: String, exception: Throwable? = null) = log(LogLevel.ERROR, message, exception)
    
    private fun log(logLevel: LogLevel, message: String, exception: Throwable? = null) {
        if (!logLevel.shouldLog(level)) return
        
        val entry = LogEntry(
            timestamp = LocalDateTime.now(),
            level = logLevel,
            logger = name,
            message = message,
            exception = exception
        )
        
        // Write to all destinations (thread-safe)
        destinations.forEach { destination ->
            try {
                destination.write(entry)
            } catch (e: Exception) {
                // Fallback to console if destination fails
                System.err.println("Failed to write to destination: ${e.message}")
            }
        }
    }
}

// ============================================================================
// Factory for Easy Configuration
// ============================================================================

object LoggerFactory {
    
    fun console(name: String, level: LogLevel = LogLevel.INFO): Logger {
        return Logger.getLogger(name, level, listOf(ConsoleDestination()))
    }
    
    fun file(name: String, filePath: String, level: LogLevel = LogLevel.INFO): Logger {
        return Logger.getLogger(name, level, listOf(FileDestination(filePath)))
    }
    
    fun hybrid(name: String, filePath: String, level: LogLevel = LogLevel.INFO): Logger {
        return Logger.getLogger(
            name, 
            level, 
            listOf(ConsoleDestination(), FileDestination(filePath))
        )
    }
}

// ============================================================================
// Usage Examples
// ============================================================================

fun main() {
    // Basic usage
    val logger = LoggerFactory.console("MyApp")
    
    logger.info("Application started")
    logger.warn("This is a warning")
    logger.error("An error occurred", RuntimeException("Test exception"))
    
    // File logging
    val fileLogger = LoggerFactory.file("FileApp", "app.log")
    fileLogger.info("This goes to file")
    
    // Hybrid logging (console + file)
    val hybridLogger = LoggerFactory.hybrid("HybridApp", "hybrid.log")
    hybridLogger.error("This goes to both console and file")
    
    // Cleanup
    Logger.shutdown()
}
