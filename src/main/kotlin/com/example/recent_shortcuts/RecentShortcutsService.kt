package com.example.recent_shortcuts

import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.ex.AnActionListener
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.keymap.KeymapManager
import com.intellij.util.xmlb.annotations.XCollection
import java.util.concurrent.CopyOnWriteArrayList
import javax.swing.KeyStroke

/**
 * Serializable bean for a single shortcut entry.
 * Must have a no-arg constructor and mutable fields for XML serialization.
 */
class ShortcutInfoBean {
    var actionId: String = ""
    var actionText: String = ""
    var shortcutText: String = ""
    var timestampMillis: Long = 0L

    fun toShortcutInfo() = ShortcutInfo(
        actionId = actionId,
        actionText = actionText,
        shortcutText = shortcutText,
        timestampMillis = timestampMillis
    )

    companion object {
        fun from(info: ShortcutInfo) = ShortcutInfoBean().also {
            it.actionId = info.actionId
            it.actionText = info.actionText
            it.shortcutText = info.shortcutText
            it.timestampMillis = info.timestampMillis
        }
    }
}

/**
 * Persistent state container for the service.
 */
class RecentShortcutsState {
    @XCollection(style = XCollection.Style.v2)
    var shortcuts: MutableList<ShortcutInfoBean> = mutableListOf()
}

/**
 * Application-level service that tracks recently used keyboard shortcuts
 * and persists them across IDE sessions.
 */
@Service(Service.Level.APP)
@State(
    name = "RecentShortcutsService",
    storages = [Storage("recentShortcuts.xml")]
)
class RecentShortcutsService : PersistentStateComponent<RecentShortcutsState>, Disposable {

    private val recentShortcuts = CopyOnWriteArrayList<ShortcutInfo>()
    private val maxShortcuts = 50
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    init {
        // Subscribe to action events to track shortcut usage
        val connection = ApplicationManager.getApplication().messageBus.connect(this)
        connection.subscribe(AnActionListener.TOPIC, object : AnActionListener {
            override fun beforeActionPerformed(action: AnAction, event: AnActionEvent) {
                trackAction(action, event)
            }
        })
    }

    // --- PersistentStateComponent ---

    override fun getState(): RecentShortcutsState {
        val state = RecentShortcutsState()
        state.shortcuts = recentShortcuts.map { ShortcutInfoBean.from(it) }.toMutableList()
        return state
    }

    override fun loadState(state: RecentShortcutsState) {
        recentShortcuts.clear()
        recentShortcuts.addAll(state.shortcuts.map { it.toShortcutInfo() })
    }

    private fun trackAction(action: AnAction, event: AnActionEvent) {
        val actionManager = ActionManager.getInstance()
        val actionId = actionManager.getId(action) ?: return

        // Skip our own action to avoid cluttering the list
        if (actionId == "RecentShortcuts.ShowPopup") return

        // Get the shortcut for this action
        val keymap = KeymapManager.getInstance().activeKeymap
        val shortcuts = keymap.getShortcuts(actionId)

        if (shortcuts.isEmpty()) return

        // Get the first keyboard shortcut
        val shortcutText = shortcuts
            .filterIsInstance<com.intellij.openapi.actionSystem.KeyboardShortcut>()
            .firstOrNull()
            ?.let { keyboardShortcut ->
                buildString {
                    append(getKeyStrokeText(keyboardShortcut.firstKeyStroke))
                    keyboardShortcut.secondKeyStroke?.let {
                        append(", ")
                        append(getKeyStrokeText(it))
                    }
                }
            } ?: return

        val actionText = action.templatePresentation.text ?: actionId

        val shortcutInfo = ShortcutInfo(
            actionId = actionId,
            actionText = actionText,
            shortcutText = shortcutText
        )

        // If the shortcut already exists in the list, remove it so it can be re-added at the top
        recentShortcuts.removeIf { it.actionId == actionId }

        // Add to the beginning of the list
        recentShortcuts.add(0, shortcutInfo)

        // Keep only the most recent shortcuts
        while (recentShortcuts.size > maxShortcuts) {
            recentShortcuts.removeAt(recentShortcuts.size - 1)
        }

        // Notify listeners
        notifyListeners()
    }

    private fun getKeyStrokeText(keyStroke: KeyStroke): String {
        val modifiers = StringBuilder()
        val modifiersMask = keyStroke.modifiers

        if (modifiersMask and java.awt.event.InputEvent.CTRL_DOWN_MASK != 0) {
            modifiers.append("Ctrl+")
        }
        if (modifiersMask and java.awt.event.InputEvent.ALT_DOWN_MASK != 0) {
            modifiers.append("Alt+")
        }
        if (modifiersMask and java.awt.event.InputEvent.SHIFT_DOWN_MASK != 0) {
            modifiers.append("Shift+")
        }
        if (modifiersMask and java.awt.event.InputEvent.META_DOWN_MASK != 0) {
            modifiers.append("Meta+")
        }

        val keyText = java.awt.event.KeyEvent.getKeyText(keyStroke.keyCode)
        return modifiers.toString() + keyText
    }

    fun getRecentShortcuts(): List<ShortcutInfo> {
        return recentShortcuts.toList()
    }

    fun clearShortcuts() {
        recentShortcuts.clear()
        notifyListeners()
    }

    fun addListener(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyListeners() {
        listeners.forEach { it.invoke() }
    }

    override fun dispose() {
        recentShortcuts.clear()
        listeners.clear()
    }

    companion object {
        fun getInstance(): RecentShortcutsService {
            return ApplicationManager.getApplication().getService(RecentShortcutsService::class.java)
        }
    }
}

