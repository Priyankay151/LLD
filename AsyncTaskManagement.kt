import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Represents a task that can be executed asynchronously
 */
interface Task {
    val id: String
    val dependencies: Set<String>
    
    /**
     * Execute the task logic
     * @return Any result from task execution
     */
    suspend fun execute(): Any?
}

/**
 * Represents the current status of a task
 */
enum class TaskStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED
}

/**
 * Internal representation of a task with metadata
 */
data class TaskWrapper(
    val task: Task,
    val status: TaskStatus = TaskStatus.PENDING,
    val result: CompletableDeferred<Any?> = CompletableDeferred(),
    val error: Throwable? = null
)

/**
 * Global singleton task manager that maintains the task queue
 */
object TaskManager {
    private val tasks = ConcurrentHashMap<String, TaskWrapper>()
    private val taskIdGenerator = AtomicLong(0)
    
    /**
     * Add a task to the global queue
     * @param task The task to add
     * @throws IllegalArgumentException if task has circular dependencies
     */
    fun addTask(task: Task) {
        validateNoCycles(task)
        tasks[task.id] = TaskWrapper(task)
        println("Task '${task.id}' added to queue with dependencies: ${task.dependencies}")
    }
    
    /**
     * Add a simple task without dependencies using a lambda
     */
    fun addTask(id: String, dependencies: Set<String> = emptySet(), execution: suspend () -> Any?): Task {
        val task = object : Task {
            override val id = id
            override val dependencies = dependencies
            override suspend fun execute(): Any? = execution()
        }
        addTask(task)
        return task
    }
    
    /**
     * Generate a unique task ID
     */
    fun generateTaskId(): String = "task-${taskIdGenerator.incrementAndGet()}"
    
    /**
     * Get all tasks (for internal use by TaskRunner)
     */
    internal fun getAllTasks(): Map<String, TaskWrapper> = tasks.toMap()
    
    /**
     * Update task status (for internal use by TaskRunner)
     */
    internal fun updateTaskStatus(taskId: String, status: TaskStatus, error: Throwable? = null) {
        tasks[taskId]?.let { wrapper ->
            tasks[taskId] = wrapper.copy(status = status, error = error)
        }
    }
    
    /**
     * Mark task as completed with result (for internal use by TaskRunner)
     */
    internal fun completeTask(taskId: String, result: Any?) {
        tasks[taskId]?.let { wrapper ->
            tasks[taskId] = wrapper.copy(status = TaskStatus.COMPLETED)
            wrapper.result.complete(result)
        }
    }
    
    /**
     * Mark task as failed (for internal use by TaskRunner)
     */
    internal fun failTask(taskId: String, error: Throwable) {
        tasks[taskId]?.let { wrapper ->
            tasks[taskId] = wrapper.copy(status = TaskStatus.FAILED, error = error)
            wrapper.result.completeExceptionally(error)
        }
    }
    
    /**
     * Get task result (blocks until task completes)
     */
    suspend fun getTaskResult(taskId: String): Any? {
        return tasks[taskId]?.result?.await()
    }
    
    /**
     * Get current status of a task
     */
    fun getTaskStatus(taskId: String): TaskStatus? {
        return tasks[taskId]?.status
    }
    
    /**
     * Clear all tasks (useful for testing)
     */
    fun clear() {
        tasks.clear()
        taskIdGenerator.set(0)
    }
    
    /**
     * Validate that adding this task won't create circular dependencies
     */
    private fun validateNoCycles(newTask: Task) {
        val visited = mutableSetOf<String>()
        val recursionStack = mutableSetOf<String>()
        
        fun hasCycle(taskId: String): Boolean {
            if (recursionStack.contains(taskId)) return true
            if (visited.contains(taskId)) return false
            
            visited.add(taskId)
            recursionStack.add(taskId)
            
            val dependencies = if (taskId == newTask.id) {
                newTask.dependencies
            } else {
                tasks[taskId]?.task?.dependencies ?: emptySet()
            }
            
            for (dep in dependencies) {
                if (hasCycle(dep)) return true
            }
            
            recursionStack.remove(taskId)
            return false
        }
        
        if (hasCycle(newTask.id)) {
            throw IllegalArgumentException("Adding task '${newTask.id}' would create a circular dependency")
        }
    }
}

/**
 * Main task runner that executes tasks respecting their dependencies
 */
object TaskRunner {
    
    /**
     * Execute all tasks in the queue respecting dependencies
     * This method runs once and processes all tasks until completion
     */
    suspend fun runAllTasks(): TaskExecutionResult = withContext(Dispatchers.Default) {
        val tasks = TaskManager.getAllTasks()
        
        if (tasks.isEmpty()) {
            println("No tasks to execute")
            return@withContext TaskExecutionResult(emptyList(), emptyList())
        }
        
        println("Starting task execution with ${tasks.size} tasks")
        
        // Get execution order using topological sort
        val executionOrder = topologicalSort(tasks)
        println("Execution order determined: ${executionOrder.joinToString(" -> ")}")
        
        val completedTasks = mutableListOf<String>()
        val failedTasks = mutableListOf<String>()
        
        // Execute tasks in dependency order
        for (taskId in executionOrder) {
            try {
                executeTaskWithDependencies(taskId, tasks)
                completedTasks.add(taskId)
                println("✓ Task '$taskId' completed successfully")
            } catch (e: Exception) {
                TaskManager.failTask(taskId, e)
                failedTasks.add(taskId)
                println("✗ Task '$taskId' failed: ${e.message}")
            }
        }
        
        println("Task execution completed. Success: ${completedTasks.size}, Failed: ${failedTasks.size}")
        TaskExecutionResult(completedTasks, failedTasks)
    }
    
    /**
     * Execute a single task after ensuring its dependencies are completed
     */
    private suspend fun executeTaskWithDependencies(taskId: String, allTasks: Map<String, TaskWrapper>) {
        val wrapper = allTasks[taskId] ?: throw IllegalStateException("Task '$taskId' not found")
        
        // Wait for all dependencies to complete
        for (depId in wrapper.task.dependencies) {
            val depWrapper = allTasks[depId] ?: throw IllegalStateException("Dependency '$depId' not found")
            
            when (depWrapper.status) {
                TaskStatus.FAILED -> throw IllegalStateException("Dependency '$depId' failed")
                TaskStatus.COMPLETED -> continue // Already done
                else -> {
                    // Wait for dependency to complete
                    try {
                        depWrapper.result.await()
                    } catch (e: Exception) {
                        throw IllegalStateException("Dependency '$depId' failed: ${e.message}", e)
                    }
                }
            }
        }
        
        // Execute the task
        TaskManager.updateTaskStatus(taskId, TaskStatus.RUNNING)
        println("→ Executing task '$taskId'...")
        
        try {
            val result = wrapper.task.execute()
            TaskManager.completeTask(taskId, result)
        } catch (e: Exception) {
            TaskManager.failTask(taskId, e)
            throw e
        }
    }
    
    /**
     * Perform topological sort to determine execution order
     */
    private fun topologicalSort(tasks: Map<String, TaskWrapper>): List<String> {
        val inDegree = mutableMapOf<String, Int>()
        val graph = mutableMapOf<String, MutableSet<String>>()
        
        // Initialize graph and in-degree count
        for (taskId in tasks.keys) {
            inDegree[taskId] = 0
            graph[taskId] = mutableSetOf()
        }
        
        // Build the graph and calculate in-degrees
        for ((taskId, wrapper) in tasks) {
            for (dep in wrapper.task.dependencies) {
                if (!tasks.containsKey(dep)) {
                    throw IllegalStateException("Task '$taskId' depends on unknown task '$dep'")
                }
                graph[dep]!!.add(taskId)
                inDegree[taskId] = inDegree[taskId]!! + 1
            }
        }
        
        // Topological sort using Kahn's algorithm
        val queue = ArrayDeque<String>()
        val result = mutableListOf<String>()
        
        // Start with tasks that have no dependencies
        for ((taskId, degree) in inDegree) {
            if (degree == 0) {
                queue.add(taskId)
            }
        }
        
        while (queue.isNotEmpty()) {
            val currentTask = queue.removeFirst()
            result.add(currentTask)
            
            // Reduce in-degree for dependent tasks
            for (dependent in graph[currentTask]!!) {
                inDegree[dependent] = inDegree[dependent]!! - 1
                if (inDegree[dependent] == 0) {
                    queue.add(dependent)
                }
            }
        }
        
        // Check for circular dependencies
        if (result.size != tasks.size) {
            throw IllegalStateException("Circular dependency detected in task graph")
        }
        
        return result
    }
}

/**
 * Result of task execution
 */
data class TaskExecutionResult(
    val completedTasks: List<String>,
    val failedTasks: List<String>
) {
    val totalTasks = completedTasks.size + failedTasks.size
    val successRate = if (totalTasks > 0) completedTasks.size.toDouble() / totalTasks else 0.0
    
    fun isAllSuccessful() = failedTasks.isEmpty() && completedTasks.isNotEmpty()
    
    override fun toString(): String {
        return "TaskExecutionResult(completed=${completedTasks.size}, failed=${failedTasks.size}, success_rate=${String.format("%.2f", successRate * 100)}%)"
    }
}

