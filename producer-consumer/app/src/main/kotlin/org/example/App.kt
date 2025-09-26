package org.example

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.*

data class JobItem(val id: Int)

suspend fun main() = coroutineScope {
    val queue = Channel<JobItem>(capacity = 100)

    val producer = launch(Dispatchers.Default) {
        repeat(1_000) { i ->
            val item = JobItem(i)
            queue.send(item)
        }
        queue.close()
    }

    val consumers = List(4) { idx ->
        launch(Dispatchers.IO) {
            for (item in queue) {
                process(item, workerId = idx)
            }
        }
    }

    producer.join()
    consumers.joinAll()
}

suspend fun process(item: JobItem, workerId: Int) {
    delay(5)
    println("worker $workerId processed ${item.id}")
}
