import java.time.Instant

// Using a sealed class is the perfect a unified type system for our nodes.
sealed class FileSystemNode(
    var name: String,
    val parent: DirectoryNode?
) {
    val creationTime: Instant = Instant.now()
    var lastModifiedTime: Instant = Instant.now()

    // Dynamically generate the full path by traversing up to the root.
    val path: String
        get() {
            if (parent == null) return "/"
            if (parent.parent == null) return "/$name"
            return "${parent.path}/$name"
        }
}

class FileNode(
    name: String,
    parent: DirectoryNode,
    var content: String = ""
) : FileSystemNode(name, parent)

class DirectoryNode(
    name: String,
    parent: DirectoryNode?
) : FileSystemNode(name, parent) {
    // Use a Map for O(1) average time complexity for child lookups.
    val children: MutableMap<String, FileSystemNode> = mutableMapOf()
}

class FileSystem {
    private val root = DirectoryNode("/", null)

    /**
     * Finds a node based on its absolute path.
     * Returns null if the node is not found.
     */
    private fun findNode(path: String): FileSystemNode? {
        if (path == "/") return root

        // Split the path into components, removing empty strings from start/end slashes.
        val components = path.split('/').filter { it.isNotEmpty() }
        var currentNode: DirectoryNode = root

        for ((index, component) in components.withIndex()) {
            val child = currentNode.children[component]

            if (child == null) {
                return null // Path component not found
            }

            if (child is DirectoryNode) {
                currentNode = child
            } else if (index < components.size - 1) {
                // Found a file in the middle of a path
                throw IllegalArgumentException("Error: '${child.path}' is a file, not a directory.")
            }
        }
        return currentNode.children[components.last()]
    }

    /**
     * Creates a new directory at the specified path.
     * Example: /home/user
     */
    fun mkdir(path: String) {
        val parentPath = path.substringBeforeLast('/')
        val dirName = path.substringAfterLast('/')

        if (dirName.isEmpty()) throw IllegalArgumentException("Directory name cannot be empty.")

        val parentNode = findNode(if (parentPath.isEmpty()) "/" else parentPath)
            ?: throw NoSuchElementException("Error: Parent directory '$parentPath' does not exist.")

        if (parentNode !is DirectoryNode) {
            throw IllegalArgumentException("Error: '${parentNode.path}' is not a directory.")
        }

        if (parentNode.children.containsKey(dirName)) {
            throw FileAlreadyExistsException(java.io.File(path), reason = "An item with that name already exists.")
        }

        val newDir = DirectoryNode(dirName, parentNode)
        parentNode.children[dirName] = newDir
    }

    /**
     * Creates a new file at the specified path.
     * Example: /home/user/file.txt
     */
    fun touch(path: String, content: String = "") {
        val parentPath = path.substringBeforeLast('/')
        val fileName = path.substringAfterLast('/')

        if (fileName.isEmpty()) throw IllegalArgumentException("File name cannot be empty.")

        val parentNode = findNode(if (parentPath.isEmpty()) "/" else parentPath)
            ?: throw NoSuchElementException("Error: Parent directory '$parentPath' does not exist.")

        if (parentNode !is DirectoryNode) {
            throw IllegalArgumentException("Error: '${parentNode.path}' is not a directory.")
        }

        if (parentNode.children.containsKey(fileName)) {
            // Or we could update the content if it's a file. For now, we throw.
            throw FileAlreadyExistsException(java.io.File(path), reason = "An item with that name already exists.")
        }

        val newFile = FileNode(fileName, parentNode, content)
        parentNode.children[fileName] = newFile
    }

    /**
     * Lists the contents of a directory.
     */
    fun ls(path: String): List<String> {
        val node = findNode(path) ?: throw NoSuchElementException("Error: '$path' not found.")

        if (node !is DirectoryNode) {
            return listOf(node.name) // If ls is on a file, just show the file name
        }

        return node.children.keys.sorted()
    }

    /**
     * Prints the content of a file.
     */
    fun cat(path: String): String {
        val node = findNode(path) ?: throw NoSuchElementException("Error: '$path' not found.")

        if (node !is FileNode) {
            throw IllegalArgumentException("Error: '${node.path}' is a directory.")
        }

        return node.content
    }

    // Add this method inside your FileSystem class

    /**
     * Removes a file or directory at the specified path.
     *
     * @param path The absolute path to the file or directory to remove.
     * @param recursive If true, removes a directory and all its contents.
     * If false, the directory must be empty to be removed.
     * @throws NoSuchElementException if the path does not exist.
     * @throws IllegalArgumentException if an attempt is made to remove the root directory.
     * @throws DirectoryNotEmptyException if trying to remove a non-empty directory with recursive=false.
     */
    fun rm(path: String, recursive: Boolean = false) {
        // 1. Find the node to remove. Throw if it doesn't exist.
        val nodeToRemove = findNode(path)
            ?: throw NoSuchElementException("Error: Cannot remove '$path'. File or directory not found.")

        // 2. Prevent removing the root directory. This is a critical safety check.
        if (nodeToRemove == root) {
            throw IllegalArgumentException("Error: Cannot remove the root directory '/'.")
        }

        // 3. Get the parent. It's guaranteed to exist because we blocked root removal.
        // The '!!' is safe here because only the root has a null parent.
        val parent = nodeToRemove.parent!!

        // 4. Handle the case for non-recursive directory removal
        if (nodeToRemove is DirectoryNode && !recursive) {
            if (nodeToRemove.children.isNotEmpty()) {
                throw DirectoryNotEmptyException("Error: Cannot remove directory '${nodeToRemove.path}'. It is not empty.")
            }
        }

        // 5. If all checks pass, remove the node from its parent's children map.
        // This works for files, empty directories, and recursive directory deletion.
        // For recursive deletion, the garbage collector will deallocate the entire subtree
        // since it's no longer referenced from the root.
        parent.children.remove(nodeToRemove.name)
        parent.lastModifiedTime = Instant.now() // Update parent's modification time

        println("Successfully removed '${nodeToRemove.path}'")
    }
}

fun main() {
    println("Welcome to File System Api low level design journey with me. Let's begin then!!")

    val fs = FileSystem()
    try {
        // Setup the file system structure
        fs.mkdir("/home")
        fs.mkdir("/home/user")
        fs.touch("/home/user/file1.txt", "Hello World")
        fs.touch("/home/user/file2.txt", "This is a test.")
        fs.mkdir("/home/guest")
        fs.touch("/home/guest/notes.txt")

        println("Initial contents of /home/user: ${fs.ls("/home/user")}")

        // --- Test Cases for rm ---

        // 1. Successfully remove a file
        fs.rm("/home/user/file2.txt")
        println("Contents of /home/user after removing file: ${fs.ls("/home/user")}")

        // 2. Attempt to remove a NON-EMPTY directory without recursive flag (SHOULD FAIL)
        println("\nAttempting to remove /home (non-recursively)...")
        try {
            fs.rm("/home")
        } catch (e: DirectoryNotEmptyException) {
            println("CAUGHT EXPECTED ERROR: ${e.message}")
        }
        println("Contents of /: ${fs.ls("/")}") // Should still contain 'home'

        // 3. Successfully remove an EMPTY directory (create one first)
        fs.mkdir("/tmp")
        println("\nContents of / before removing tmp: ${fs.ls("/")}")
        fs.rm("/tmp")
        println("Contents of / after removing tmp: ${fs.ls("/")}")


        // 4. Successfully remove a NON-EMPTY directory WITH recursive flag
        println("\nAttempting to remove /home (recursively)...")
        println("Contents of / before recursive rm: ${fs.ls("/")}")
        fs.rm("/home", recursive = true)
        println("Contents of / after recursive rm: ${fs.ls("/")}")

    } catch (e: Exception) {
        println("\nAn unexpected operation failed: ${e.message}")
    }
}