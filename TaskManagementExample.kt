import kotlinx.coroutines.*

/**
 * Example demonstrating the Asynchronous Task Management Library
 */

/**
 * Example task implementation for data processing
 */
class DataProcessingTask(
    override val id: String,
    override val dependencies: Set<String> = emptySet(),
    private val data: String
) : Task {
    
    override suspend fun execute(): String {
        // Simulate some processing time
        delay(1000)
        val processed = "Processed: $data"
        println("    📊 DataProcessingTask '$id' processed: $data")
        return processed
    }
}

/**
 * Example task for file operations
 */
class FileOperationTask(
    override val id: String,
    override val dependencies: Set<String> = emptySet(),
    private val operation: String
) : Task {
    
    override suspend fun execute(): String {
        // Simulate file I/O time
        delay(500)
        val result = "FileOp: $operation completed"
        println("    📁 FileOperationTask '$id' completed: $operation")
        return result
    }
}

/**
 * Example task for API calls
 */
class ApiCallTask(
    override val id: String,
    override val dependencies: Set<String> = emptySet(),
    private val endpoint: String
) : Task {
    
    override suspend fun execute(): Map<String, Any> {
        // Simulate API call latency
        delay(1500)
        val response = mapOf(
            "status" to "success",
            "endpoint" to endpoint,
            "data" to "API response data"
        )
        println("    🌐 ApiCallTask '$id' called: $endpoint")
        return response
    }
}

/**
 * Example demonstrating the task management library
 */
suspend fun main() {
    println("🚀 Starting Asynchronous Task Management Library Demo\n")
    
    try {
        // Example 1: Simple tasks without dependencies
        println("=== Example 1: Simple Tasks (No Dependencies) ===")
        setupSimpleTasksExample()
        val result1 = TaskRunner.runAllTasks()
        println("Result: $result1\n")
        TaskManager.clear()
        
        delay(1000)
        
        // Example 2: Complex dependency chain
        println("=== Example 2: Complex Dependency Chain ===")
        setupComplexDependencyExample()
        val result2 = TaskRunner.runAllTasks()
        println("Result: $result2\n")
        TaskManager.clear()
        
        delay(1000)
        
        // Example 3: Using lambda-based tasks
        println("=== Example 3: Lambda-based Tasks ===")
        setupLambdaTasksExample()
        val result3 = TaskRunner.runAllTasks()
        println("Result: $result3\n")
        TaskManager.clear()
        
        delay(1000)
        
        // Example 4: Error handling
        println("=== Example 4: Error Handling ===")
        setupErrorHandlingExample()
        val result4 = TaskRunner.runAllTasks()
        println("Result: $result4\n")
        
    } catch (e: Exception) {
        println("❌ Error in main execution: ${e.message}")
        e.printStackTrace()
    }
}

/**
 * Setup simple tasks without dependencies
 */
fun setupSimpleTasksExample() {
    println("Adding 3 independent tasks...")
    
    TaskManager.addTask(DataProcessingTask("process-user-data", emptySet(), "user_profiles.csv"))
    TaskManager.addTask(DataProcessingTask("process-sales-data", emptySet(), "sales_report.json"))
    TaskManager.addTask(FileOperationTask("backup-logs", emptySet(), "backup system logs"))
}

/**
 * Setup complex dependency chain
 */
fun setupComplexDependencyExample() {
    println("Setting up complex dependency chain...")
    
    // Level 1: Independent foundational tasks
    TaskManager.addTask(FileOperationTask("read-config", emptySet(), "read configuration file"))
    TaskManager.addTask(ApiCallTask("fetch-credentials", emptySet(), "/auth/credentials"))
    
    // Level 2: Tasks that depend on Level 1
    TaskManager.addTask(DataProcessingTask(
        "initialize-db", 
        setOf("read-config", "fetch-credentials"), 
        "database initialization"
    ))
    TaskManager.addTask(ApiCallTask(
        "setup-monitoring",
        setOf("read-config"),
        "/monitoring/setup"
    ))
    
    // Level 3: Tasks that depend on Level 2
    TaskManager.addTask(DataProcessingTask(
        "migrate-data",
        setOf("initialize-db"),
        "user data migration"
    ))
    TaskManager.addTask(FileOperationTask(
        "generate-report",
        setOf("migrate-data", "setup-monitoring"),
        "generate system status report"
    ))
    
    // Level 4: Final task
    TaskManager.addTask(ApiCallTask(
        "notify-completion",
        setOf("generate-report"),
        "/notifications/send"
    ))
    
    println("Dependency chain created:")
    println("  read-config ──┐")
    println("  fetch-credentials ──┼─→ initialize-db ─→ migrate-data ──┐")
    println("                     └─→ setup-monitoring ──────────────┼─→ generate-report ─→ notify-completion")
}

/**
 * Setup lambda-based tasks for simple use cases
 */
fun setupLambdaTasksExample() {
    println("Creating lambda-based tasks...")
    
    TaskManager.addTask("calculate-stats", emptySet()) {
        delay(800)
        val stats = mapOf("users" to 1250, "revenue" to 50000, "growth" to 15.5)
        println("    📈 Calculated statistics: $stats")
        stats
    }
    
    TaskManager.addTask("generate-charts", setOf("calculate-stats")) {
        delay(1200)
        println("    📊 Generated charts based on statistics")
        "charts_generated.png"
    }
    
    TaskManager.addTask("send-email", setOf("generate-charts")) {
        delay(600)
        println("    📧 Sent email with charts attached")
        "email_sent_successfully"
    }
    
    TaskManager.addTask("update-dashboard", setOf("calculate-stats")) {
        delay(900)
        println("    📱 Updated live dashboard")
        "dashboard_updated"
    }
}

/**
 * Setup example with error handling
 */
fun setupErrorHandlingExample() {
    println("Setting up tasks with potential failures...")
    
    TaskManager.addTask("reliable-task") {
        delay(500)
        println("    ✅ Reliable task completed successfully")
        "success"
    }
    
    TaskManager.addTask("failing-task") {
        delay(300)
        println("    💥 Simulating task failure...")
        throw RuntimeException("Simulated failure in task")
    }
    
    TaskManager.addTask("dependent-on-failure", setOf("failing-task")) {
        delay(200)
        println("    ⚠️  This should not execute due to failed dependency")
        "should_not_reach_here"
    }
    
    TaskManager.addTask("independent-task") {
        delay(700)
        println("    ✅ Independent task completed despite other failures")
        "completed_independently"
    }
}

/**
 * Utility function to demonstrate getting task results
 */
suspend fun demonstrateResultRetrieval() {
    println("\n=== Result Retrieval Demo ===")
    
    TaskManager.addTask("data-producer") {
        delay(1000)
        val result = "Important data: ${System.currentTimeMillis()}"
        println("    🏭 Produced: $result")
        result
    }
    
    TaskManager.addTask("data-consumer", setOf("data-producer")) {
        val producedData = TaskManager.getTaskResult("data-producer")
        println("    🍽️  Consumed: $producedData")
        "Processed: $producedData"
    }
    
    TaskRunner.runAllTasks()
    
    // Get final results
    val producerResult = TaskManager.getTaskResult("data-producer")
    val consumerResult = TaskManager.getTaskResult("data-consumer")
    
    println("Producer result: $producerResult")
    println("Consumer result: $consumerResult")
}
