@file:OptIn(ExperimentalTime::class)

package io.github.k0zka.pgloadgenerator

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.newFixedThreadPoolContext
import kotlinx.coroutines.runBlocking
import java.sql.DriverManager
import java.time.LocalDate
import java.util.Date
import java.util.Random
import java.util.UUID
import kotlin.system.measureTimeMillis
import kotlin.time.Clock.System.now
import kotlin.time.ExperimentalTime

enum class Status {
    Working,
    Vacation,
    Retired,
    Dead,
    Lost
}

sealed interface Operation

data class DeleteEmployee(
    val id: UUID
) : Operation

data class UpdateEmployee(
    val id: UUID,
    val status: Status,
    val flags: List<Boolean>
) : Operation

data class InsertEmployee(
    val id: UUID,
    val firstName: String,
    val lastName: String,
    val address: String,
    val status: Status,
    val dob: LocalDate,
    val flags: List<Boolean>
) : Operation

val io = newFixedThreadPoolContext(16, "io")

fun main(args: Array<String>) {
    runBenchmark(
        args[0],
        args[1].toInt(),
        args[2].toInt(),
    )
}

fun runBenchmark(jdbcUrl: String, nrOfInserts: Int, nrOfUpdates: Int) = runBlocking {

    val changesChannel = Channel<Operation>(capacity = 128)
    val logChannel = Channel<Long>(capacity = 128)

    val timeMillis = measureTimeMillis {
        generateUpdates(nrOfInserts, 10, percentageDeletes = 5, changesChannel)
        logChanges(logChannel)
        saveChanges(jdbcUrl, changesChannel, logChannel).forEach { it.join() }
    }
    println("$nrOfInserts inserts took $timeMillis ms")

}

private fun CoroutineScope.logChanges(logChannel: Channel<Long>) {
    launch {
        for (tm in logChannel) {
            println(tm)
        }
    }
}

private fun CoroutineScope.saveChanges(
    jdbcUrl: String,
    changesChannel: Channel<Operation>,
    logChannel: Channel<Long>
): List<Job> {
    return (1..16).map {
        launch(io) {
            val conn = DriverManager.getConnection(jdbcUrl, "postgres", "mysecretpassword")
            val insertStatement = conn.prepareStatement(
                """
                insert into employees(
                    id, firstname, lastname, address, status, dob, flags
                ) values (
                    ?, ?, ?, ?, ?, ?, ?
                )
            """.trimIndent()
            )
            val deleteStatement = conn.prepareStatement(
                """
                delete from employees where id = ?
            """.trimIndent()
            )
            val updateStatement = conn.prepareStatement(
                """
                update employees 
                    set status = ?,
                    flags = ?
                where id = ? 
            """.trimIndent()
            )
            conn.autoCommit = false
            var cntr = 0
            conn.use {
                var timeCntr = now()
                for (operation in changesChannel) {
                    when (operation) {
                        is InsertEmployee -> {
                            insertStatement.setString(1, operation.id.toString())
                            insertStatement.setString(2, operation.firstName)
                            insertStatement.setString(3, operation.lastName)
                            insertStatement.setString(4, operation.address)
                            insertStatement.setString(5, operation.status.toString())
                            insertStatement.setDate(6, java.sql.Date(Date().time))
                            insertStatement.setString(
                                7, flagsToString(operation.flags)
                            )
                            insertStatement.execute()
                        }

                        is DeleteEmployee -> {
                            deleteStatement.setString(1, operation.id.toString())
                            deleteStatement.execute()
                        }

                        is UpdateEmployee -> {
                            updateStatement.setString(1, operation.status.toString())
                            updateStatement.setString(2, flagsToString(operation.flags))
                            updateStatement.setString(3, operation.id.toString())
                            updateStatement.execute()
                        }
                    }
                    cntr++
                    if (cntr % 100 == 0) {
                        conn.commit()
                    }
                    if (cntr % 10000 == 0) {
                        val tm = now().toEpochMilliseconds() - timeCntr.toEpochMilliseconds()
                        timeCntr = now()
                        logChannel.send(tm)
                    }

                }
                conn.commit()
            }
        }
    }
}

private fun flagsToString(flags: List<Boolean>): String = flags
    .map {
        when (it) {
            true -> 1
            false -> 0
        }
    }
    .joinToString(separator = "", prefix = "", postfix = "")

val firstNames = setOf("Anna", "Brian", "Christine", "David", "Ernest", "Franz", "George", "Ivan", "John")

val lastNames = setOf("Hogyishivjak", "Soros", "Kenedy", "Churchill", "Merkel", "Holz", "Grabowsky")

val booleanDigits = setOf(0, 1)

val addressChars = setOf(' ', ',') + (0..9).map { it.toString().get(0) }.toSet() + ('a'..'z').toSet() + ('A'..'Z').toSet()

private fun CoroutineScope.generateUpdates(
    nrOfInserts: Int,
    percentageUpdates: Int = 0,
    percentageDeletes: Int = 0,
    changesChannel: Channel<Operation>
) {
    launch {
        val random = Random()
        val delayedJobs = mutableListOf<Job>()
        repeat(nrOfInserts) {
            val id = UUID.randomUUID()
            changesChannel.send(
                InsertEmployee(
                    id = id,
                    firstName = firstNames.random(),
                    lastName = lastNames.random(),
                    status = Status.values().random(),
                    address = buildString {
                        repeat(10 + random.nextInt(100)) { append(addressChars.random()) }
                    },
                    dob = LocalDate.now().minusDays(random.nextLong(35000)),
                    flags = buildList { repeat(128) { add(booleanDigits.random() == 0) } }
                )
            )
            if (random.nextInt(100) < percentageUpdates) {
                delayedJobs.add(
                    launch {
                        delay(1000 + random.nextLong(6000))
                        changesChannel.send(
                            UpdateEmployee(
                                id = id,
                                status = Status.values().random(),
                                flags = buildList { repeat(128) { add(booleanDigits.random() == 0) } }
                            )
                        )
                    }
                )
            } else if (random.nextInt(100) < percentageDeletes) {
                delayedJobs.add(
                    launch {
                        delay(1000 + random.nextLong(6000))
                        changesChannel.send(
                            DeleteEmployee(
                                id = id
                            )
                        )
                    }
                )
            }
        }
        delayedJobs.forEach { it.join() }
        changesChannel.close()
    }
}

