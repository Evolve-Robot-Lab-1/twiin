package com.evolve.twiin.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.evolve.twiin.data.model.ConversationContext
import com.evolve.twiin.data.repository.TwiinRepository
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TwiinAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var repository: TwiinRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gson = Gson()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                handleWindowChange(event)
            }
        }
    }

    private fun handleWindowChange(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        // Only process messaging apps
        if (!isMessagingApp(packageName)) return

        scope.launch {
            try {
                val rootNode = rootInActiveWindow ?: return@launch
                val conversationText = extractConversationText(rootNode)

                if (conversationText.isNotEmpty()) {
                    saveConversationContext(
                        packageName = packageName,
                        messages = conversationText
                    )
                }

                rootNode.recycle()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun extractConversationText(node: AccessibilityNodeInfo): List<String> {
        val messages = mutableListOf<String>()

        fun traverse(node: AccessibilityNodeInfo) {
            // Look for text fields that likely contain messages
            if (node.className?.contains("TextView") == true) {
                val text = node.text?.toString()
                if (!text.isNullOrBlank() && text.length > 3 && text.length < 500) {
                    // Filter out UI elements, timestamps, etc.
                    if (!isUIElement(text)) {
                        messages.add(text)
                    }
                }
            }

            // Recursively check children
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { child ->
                    traverse(child)
                    child.recycle()
                }
            }
        }

        traverse(node)
        return messages.takeLast(10) // Keep last 10 messages
    }

    private fun isUIElement(text: String): Boolean {
        val uiPatterns = listOf(
            "Type a message",
            "Send",
            "Attach",
            "Camera",
            "Gallery",
            "Online",
            "Offline",
            "Typing..."
        )
        return uiPatterns.any { text.contains(it, ignoreCase = true) }
    }

    private suspend fun saveConversationContext(
        packageName: String,
        messages: List<String>
    ) {
        val conversationId = "${packageName}_${System.currentTimeMillis() / 60000}" // Group by minute

        val context = ConversationContext(
            conversationId = conversationId,
            appPackage = packageName,
            lastMessage = messages.lastOrNull(),
            lastMessageTimestamp = System.currentTimeMillis(),
            messageHistory = gson.toJson(messages)
        )

        repository.saveConversationContext(context)
    }

    private fun isMessagingApp(packageName: String): Boolean {
        val messagingApps = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.facebook.orca",
            "com.instagram.android",
            "com.twitter.android",
            "com.google.android.apps.messaging",
            "com.android.mms",
            "org.telegram.messenger",
            "com.snapchat.android",
            "com.discord"
        )
        return messagingApps.contains(packageName)
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cleanup if needed
    }
}
