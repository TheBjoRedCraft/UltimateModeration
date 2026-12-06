package dev.thebjoredcraft.ultimatemoderation.util

import kotlinx.coroutines.*
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import org.apache.logging.log4j.util.StackLocatorUtil.getCallerClass
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds


/**
 * Credits to https://github.com/SLNE-Development/surf-api/
 */

private data class TaskLogging(
    val name: String,
    val logger: ComponentLogger,
)

private fun createTaskLogging(
    defaultName: String,
    taskName: String?,
): TaskLogging {
    val normalizedTaskName = taskName?.takeIf { it.isNotBlank() }
    val resolvedName = normalizedTaskName ?: defaultName
    val logger =
        getCallerClass(1)?.let(ComponentLogger::logger) ?: ComponentLogger.logger(defaultName)

    return TaskLogging(
        name = resolvedName,
        logger = logger,
    )
}

private fun CoroutineScope.handleTaskException(
    throwable: Throwable,
    logging: TaskLogging,
    catchExceptions: Boolean,
) {
    if (throwable is CancellationException) {
        ensureActive()
        logging.logger.warn("A Task tried to cancel itself while the job was still active. Ignoring.")
        return
    }

    if (catchExceptions) {
        logging.logger.error("Exception in ${logging.name}", throwable)
    } else {
        throw throwable
    }
}


fun CoroutineScope.runAtFixedRate(
    period: Duration,
    initialDelay: Duration = Duration.ZERO,
    catchExceptions: Boolean = true,
    taskName: String? = null,
    block: suspend CoroutineScope.() -> Unit,
): Job {
    require(period > Duration.ZERO) { "period must be positive" }
    require(initialDelay >= Duration.ZERO) { "initialDelay must not be negative" }

    val logging = createTaskLogging(
        defaultName = "runAtFixedRate",
        taskName = taskName,
    )

    return launch {
        if (initialDelay.isPositive()) {
            delay(initialDelay)
            ensureActive()
        }

        var nextRun = System.nanoTime()
        while (isActive) {
            nextRun += period.inWholeNanoseconds

            try {
                block()
            } catch (throwable: Throwable) {
                handleTaskException(
                    throwable = throwable,
                    logging = logging,
                    catchExceptions = catchExceptions,
                )
            }

            ensureActive()

            val waitNanos = nextRun - System.nanoTime()
            if (waitNanos > 0) {
                delay(waitNanos.nanoseconds)
            }
        }
    }
}