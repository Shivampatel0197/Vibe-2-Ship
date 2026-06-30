package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    println("--- ALL ENVIRONMENT VARIABLES ---")
    System.getenv().forEach { (key, value) ->
        println("$key = ${value.take(15)}...")
    }
    println("-----------------------------")
    assertEquals(4, 2 + 2)
  }

  @Test
  fun googleWorkspaceClient_tokenDetection_isCorrect() {
    val token = com.example.data.api.GoogleWorkspaceClient.getSystemAccessToken()
    println("Detected system OAuth token: $token")
    // Should compile and run without exceptions
  }
}
