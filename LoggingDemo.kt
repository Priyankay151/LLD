/**
 * Quick Demo - 5 minutes to show the library works
 */

fun runQuickDemo() {
    println("=== Logging Library Demo ===")
    
    // 1. Basic console logging
    val logger = LoggerFactory.console("DemoApp", LogLevel.DEBUG)
    logger.debug("Debug message")
    logger.info("User logged in successfully")
    logger.warn("Cache miss detected")
    logger.error("Database connection failed", RuntimeException("Connection timeout"))
    
    // 2. File logging
    val fileLogger = LoggerFactory.file("FileApp", "demo.log", LogLevel.INFO)
    fileLogger.info("This message goes to file")
    fileLogger.error("File operation failed")
    
    // 3. Hybrid logging (both console and file)
    val hybridLogger = LoggerFactory.hybrid("HybridApp", "hybrid.log")
    hybridLogger.warn("This appears in both console and file")
    
    // 4. Log level filtering demonstration
    val infoLogger = LoggerFactory.console("FilterDemo", LogLevel.INFO)
    infoLogger.debug("This won't appear (below INFO level)")
    infoLogger.info("This will appear")
    infoLogger.error("This will definitely appear")
    
    // Cleanup
    Logger.shutdown()
    println("Demo completed - check demo.log and hybrid.log files")
}

fun main() {
    runQuickDemo()
}
