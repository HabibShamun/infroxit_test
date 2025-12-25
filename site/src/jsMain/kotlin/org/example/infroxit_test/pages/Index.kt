package org.example.infroxit_test.pages

import androidx.compose.runtime.*
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxHeight
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.core.Page
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.*

/* ✅ DTO */
data class TaskDTO(
    val id: String,
    val text: String,
    val done: Boolean
)

@Page
@Composable
fun Index() {

    var taskText by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<TaskDTO>() }
    val scope = rememberCoroutineScope()


    fun refreshTasks() {
        scope.launch {
            val res = kotlinx.browser.window
                .fetch("http://localhost:3000/todoItems")
                .await()

            if (!res.ok) return@launch

            val json = res.text().await()
            val arr = js("JSON.parse(json)")

            console.log(arr) // 🔍 DEBUG (safe to keep)

            tasks.clear()
            val len = arr.length as Int

            for (i in 0 until len) {
                val item = arr[i]
                tasks.add(
                    TaskDTO(
                        id = item._id as String,   // 🔥 IMPORTANT
                        text = item.text as String,
                        done = item.done as Boolean
                    )
                )
            }
        }
    }


    LaunchedEffect(Unit) {
        refreshTasks()
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .textAlign(com.varabyte.kobweb.compose.css.TextAlign.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        H2(attrs = { style { fontSize(24.px); marginBottom(16.px) } }) {
            Text("Todo App")
        }

        /* INPUT */
        Input(
            type = InputType.Text,
            attrs = {
                style {
                    width(400.px)
                    height(36.px)
                    marginBottom(12.px)
                }
                placeholder("Enter a task")
                onInput { taskText = it.value }
            }
        )

        /* ADD BUTTON */
        Button(
            attrs = {
                style {
                    width(120.px)
                    height(36.px)
                    marginBottom(24.px)
                }
                onClick {
                    val text = taskText.trim()
                    if (text.isEmpty()) return@onClick

                    scope.launch {
                        val payload = js("{}")
                        payload.text = text
                        payload.done = false

                        val res = kotlinx.browser.window.fetch(
                            "http://localhost:3000/todoItems",
                            js("""
                                {
                                  method: "POST",
                                  headers: { "Content-Type": "application/json" },
                                  body: JSON.stringify(payload)
                                }
                            """)

                        ).await()

                        if (res.ok) {
                            taskText = ""
                            refreshTasks()
                        }
                    }
                }
            }
        ) {
            Text("Add Task")
        }



    }
    Div(
    ) {
        Ul {
            tasks.forEach { task ->
                Li(attrs = {
                    style {
                        marginBottom(8.px)
                        listStyle("number")

                    }
                }) {
                    Text(task.text)

                    Button(
                        attrs = {
                            style {
                                marginLeft(12.px)
                                height(28.px)
                            }
                            onClick {
                                scope.launch {
                                    val res = kotlinx.browser.window.fetch(
                                        "http://localhost:3000/todoItems/${task.id}",
                                        js("""{ method: "DELETE" }""")
                                    ).await()

                                    if (res.ok) refreshTasks()
                                }
                            }
                        }
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }


}
