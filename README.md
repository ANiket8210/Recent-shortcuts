# Recent Shortcuts - IntelliJ Platform Plugin

A simple IntelliJ IDEA plugin that tracks and displays recently used keyboard shortcuts.

## Features

- **Tracks Keyboard Shortcuts**: Automatically monitors all keyboard shortcuts you use in the IDE
- **Toolbar Icon**: Click the keyboard icon in the main toolbar to see your recent shortcuts
- **Popup Display**: Shows a clean popup with:
  - Action name
  - Keyboard shortcut (highlighted)
  - Timestamp when it was used
- **Clear History**: Option to clear the shortcut history
- **Keyboard Shortcut**: Press `Alt+Shift+K` to open the popup
- **Tools Menu**: Also accessible from Tools menu

## How It Works

1. The plugin listens to all action events in the IDE
2. When you use a keyboard shortcut, it captures:
   - The action that was performed
   - The keyboard shortcut used
   - The time it was used
3. Click the keyboard icon in the toolbar (or press Alt+Shift+K) to see your recent shortcuts
4. The list shows up to 50 most recent shortcuts

## Installation

1. Build the plugin: `./gradlew buildPlugin`
2. Install from: `build/distributions/recent shortcuts-1.0-SNAPSHOT.zip`
3. Or run in development mode: `./gradlew runIde`

## Plugin Structure

```
src/
├── main/
│   ├── kotlin/
│   │   └── com/example/recent_shortcuts/
│   │       ├── ShortcutInfo.kt           # Data class for shortcut info
│   │       ├── RecentShortcutsService.kt # Service that tracks shortcuts
│   │       ├── ShowRecentShortcutsAction.kt # Action to show popup
│   │       └── RecentShortcutsIcons.kt   # Icons for the plugin
│   └── resources/
│       ├── icons/
│       │   └── recentShortcuts.svg       # Toolbar icon
│       └── META-INF/
│           └── plugin.xml                # Plugin configuration
```

## Building

```bash
# Build the plugin
./gradlew buildPlugin

# Run the IDE with the plugin
./gradlew runIde
```

## Requirements

- IntelliJ IDEA 2025.2.4 or later
- JDK 21

---

$H$H Predefined Run/Debug configurations

Within the default project structure, there is a `.run` directory provided containing predefined *Run/Debug
configurations* that expose corresponding Gradle tasks:

| Configuration name | Description                                                                                                                                                                         |
|--------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Run Plugin         | Runs [`:runIde`][gh:intellij-platform-gradle-plugin-runIde] IntelliJ Platform Gradle Plugin task. Use the *Debug* icon for plugin debugging.                                        |
| Run Tests          | Runs [`:test`][gradle:lifecycle-tasks] Gradle task.                                                                                                                                 |
| Run Verifications  | Runs [`:verifyPlugin`][gh:intellij-platform-gradle-plugin-verifyPlugin] IntelliJ Platform Gradle Plugin task to check the plugin compatibility against the specified IntelliJ IDEs. |

> [!NOTE]
> You can find the logs from the running task in the `idea.log` tab.

## Publishing the plugin

> [!TIP]
> Make sure to follow all guidelines listed in [Publishing a Plugin][docs:publishing] to follow all recommended and
> required steps.

Releasing a plugin to [JetBrains Marketplace](https://plugins.jetbrains.com) is a straightforward operation that uses
the `publishPlugin` Gradle task provided by
the [intellij-platform-gradle-plugin][gh:intellij-platform-gradle-plugin-docs].

You can also upload the plugin to the [JetBrains Plugin Repository](https://plugins.jetbrains.com/plugin/upload)
manually via UI.

## Useful links

- [IntelliJ Platform SDK Plugin SDK][docs]
- [IntelliJ Platform Gradle Plugin Documentation][gh:intellij-platform-gradle-plugin-docs]
- [IntelliJ Platform Explorer][jb:ipe]
- [JetBrains Marketplace Quality Guidelines][jb:quality-guidelines]
- [IntelliJ Platform UI Guidelines][jb:ui-guidelines]
- [JetBrains Marketplace Paid Plugins][jb:paid-plugins]
- [IntelliJ SDK Code Samples][gh:code-samples]

[docs]: https://plugins.jetbrains.com/docs/intellij

[docs:intro]: https://plugins.jetbrains.com/docs/intellij/intellij-platform.html?from=IJPluginTemplate

[docs:plugin.xml]: https://plugins.jetbrains.com/docs/intellij/plugin-configuration-file.html?from=IJPluginTemplate

[docs:publishing]: https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html?from=IJPluginTemplate

[file:plugin.xml]: ./src/main/resources/META-INF/plugin.xml

[gh:code-samples]: https://github.com/JetBrains/intellij-sdk-code-samples

[gh:intellij-platform-gradle-plugin]: https://github.com/JetBrains/intellij-platform-gradle-plugin

[gh:intellij-platform-gradle-plugin-docs]: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html

[gh:intellij-platform-gradle-plugin-runIde]: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-tasks.html#runIde

[gh:intellij-platform-gradle-plugin-verifyPlugin]: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-tasks.html#verifyPlugin

[gradle:lifecycle-tasks]: https://docs.gradle.org/current/userguide/java_plugin.html#lifecycle_tasks

[jb:github]: https://github.com/JetBrains/.github/blob/main/profile/README.md

[jb:forum]: https://platform.jetbrains.com/

[jb:quality-guidelines]: https://plugins.jetbrains.com/docs/marketplace/quality-guidelines.html

[jb:paid-plugins]: https://plugins.jetbrains.com/docs/marketplace/paid-plugins-marketplace.html

[jb:quality-guidelines]: https://plugins.jetbrains.com/docs/marketplace/quality-guidelines.html

[jb:ipe]: https://jb.gg/ipe

[jb:ui-guidelines]: https://jetbrains.github.io/ui