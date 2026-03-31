package com.example.recent_shortcuts

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import javax.swing.*

/**
 * Action that shows a popup with recently used keyboard shortcuts.
 * This action is triggered by clicking the toolbar icon.
 */
class ShowRecentShortcutsAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val service = RecentShortcutsService.getInstance()
        val shortcuts = service.getRecentShortcuts()

        val panel = JPanel(BorderLayout())
        panel.border = JBUI.Borders.empty(8)

        if (shortcuts.isEmpty()) {
            val emptyLabel = JBLabel("No keyboard shortcuts used yet.")
            emptyLabel.border = JBUI.Borders.empty(20)
            panel.add(emptyLabel, BorderLayout.CENTER)
        } else {
            // Create list model and list
            val listModel = DefaultListModel<ShortcutInfo>()
            shortcuts.forEach { listModel.addElement(it) }

            val list = JBList(listModel)
            list.cellRenderer = ShortcutCellRenderer()
            list.selectionMode = ListSelectionModel.SINGLE_SELECTION

            val scrollPane = JBScrollPane(list)
            scrollPane.preferredSize = Dimension(400, 300)
            scrollPane.border = JBUI.Borders.empty()

            // Header
            val headerPanel = JPanel(BorderLayout())
            headerPanel.border = JBUI.Borders.emptyBottom(8)
            val headerLabel = JBLabel("Recently Used Keyboard Shortcuts")
            headerLabel.font = headerLabel.font.deriveFont(java.awt.Font.BOLD)
            headerPanel.add(headerLabel, BorderLayout.WEST)

            val countLabel = JBLabel("(${shortcuts.size} shortcuts)")
            countLabel.foreground = JBUI.CurrentTheme.Label.disabledForeground()
            headerPanel.add(countLabel, BorderLayout.EAST)

            panel.add(headerPanel, BorderLayout.NORTH)
            panel.add(scrollPane, BorderLayout.CENTER)

            // Clear button
            val clearButton = JButton("Clear History")
            clearButton.addActionListener {
                service.clearShortcuts()
                listModel.clear()
            }
            val buttonPanel = JPanel(BorderLayout())
            buttonPanel.border = JBUI.Borders.emptyTop(8)
            buttonPanel.add(clearButton, BorderLayout.EAST)
            panel.add(buttonPanel, BorderLayout.SOUTH)
        }

        val popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(panel, null)
            .setTitle("Recent Shortcuts")
            .setMovable(true)
            .setResizable(true)
            .setRequestFocus(true)
            .createPopup()

        if (e.inputEvent != null) {
            popup.showUnderneathOf(e.inputEvent!!.component)
        } else {
            popup.showInFocusCenter()
        }
    }

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = true
        val service = RecentShortcutsService.getInstance()
        val count = service.getRecentShortcuts().size
        e.presentation.description = if (count > 0) {
            "Show $count recently used keyboard shortcuts"
        } else {
            "Show recently used keyboard shortcuts"
        }
    }

    /**
     * Custom cell renderer for the shortcuts list.
     */
    private class ShortcutCellRenderer : ListCellRenderer<ShortcutInfo> {
        override fun getListCellRendererComponent(
            list: JList<out ShortcutInfo>?,
            value: ShortcutInfo?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean
        ): Component {
            val panel = JPanel(BorderLayout())
            panel.border = JBUI.Borders.empty(4, 8)

            if (value != null) {
                // Left side: Action name
                val actionLabel = JBLabel(value.actionText)
                if (isSelected) {
                    actionLabel.foreground = list?.selectionForeground
                }

                // Right side: Shortcut and time
                val rightPanel = JPanel(BorderLayout())
                rightPanel.isOpaque = false

                val shortcutLabel = JBLabel(value.shortcutText)
                shortcutLabel.font = shortcutLabel.font.deriveFont(java.awt.Font.BOLD)
                if (isSelected) {
                    shortcutLabel.foreground = list?.selectionForeground
                } else {
                    shortcutLabel.foreground = JBUI.CurrentTheme.Link.Foreground.ENABLED
                }

                val timeLabel = JBLabel(" (${value.getFormattedTime()})")
                timeLabel.foreground = if (isSelected) {
                    list?.selectionForeground
                } else {
                    JBUI.CurrentTheme.Label.disabledForeground()
                }
                timeLabel.font = timeLabel.font.deriveFont(timeLabel.font.size - 2f)

                rightPanel.add(shortcutLabel, BorderLayout.CENTER)
                rightPanel.add(timeLabel, BorderLayout.EAST)

                panel.add(actionLabel, BorderLayout.WEST)
                panel.add(rightPanel, BorderLayout.EAST)

                if (isSelected) {
                    panel.background = list?.selectionBackground
                } else {
                    panel.background = list?.background
                }
            }

            return panel
        }
    }
}

