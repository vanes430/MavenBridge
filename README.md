<div align="center">

# 🌉 MavenBridge

![Platform](https://img.shields.io/badge/Platform-Spigot%20|%20Folia%20|%20Velocity-blue)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![License](https://img.shields.io/badge/License-GPLv3-lightgrey)

**MavenBridge** is a powerful utility plugin designed for server administrators and developers. It allows you to run **Apache Maven** builds directly from your Minecraft server console (Spigot, Folia, or Velocity) without needing to access the host shell.

This is particularly useful for:
*   Compiling plugins directly on the server.
*   Updating projects from source automatically.
*   Managing dependencies via Maven commands.

</div>

---

## ✨ Features

*   **🚀 Automated Setup**: Automatically fetches and installs the latest stable version of Apache Maven from official sources.
*   **🌐 Cross-Platform**: Fully compatible with **Spigot**, **Paper**, **Folia**, and **Velocity**.
*   **🧠 Smart Context**: 
    *   Intelligently detects if you are pointing to a directory or a `pom.xml` file.
    *   Executes commands relative to the provided path or defaults to the server root.
*   **🛡️ Safety & Control**: 
    *   **Timeout**: Prevent hung builds from freezing resources with configurable timeouts.
    *   **Permissions**: Secured behind the `mavenbridge.admin` permission.
*   **🤫 Quiet Mode**: Use `--suppress` to hide verbose build logs and only see the final result.
*   **🔄 Auto-Maintenance**: Checks for Maven updates on every startup and cleans up outdated versions automatically.
*   **📂 Isolated Workspace**: Installs Maven in the server root (`/mavenbridge/maven`) to keep your setup clean.

---

## 📥 Installation

1.  **Download** the appropriate JAR for your platform:
    *   **Spigot / Paper / Folia**: `mavenbridge-spigot-1.0.0.jar`
    *   **Velocity**: `mavenbridge-velocity-1.0.0.jar`
2.  **Drop** the file into your server's `plugins/` directory.
3.  **Restart** your server.
4.  **Initialize** Maven by running:
    ```bash
    /mvn setup
    ```

---

## 🛠️ Commands & Usage

All commands require the **`mavenbridge.admin`** permission.

### 1. Setup
Downloads and configures the Maven environment. Required only on the first run or for updates.
```bash
/mvn setup
```

### 2. Execute Maven Commands
The main command structure is straightforward:
```bash
/mvn cmd <maven-args...>
```

*   **`<maven-args...>`**: Arguments you would normally pass to Maven (e.g., `clean install`, `-f plugins/MyPlugin/pom.xml`).

### 🚩 Flags (Plugin Specific)

| Flag | Description |
| :--- | :--- |
| `--timeout=<seconds>` | Forcefully terminates the process if it exceeds the specified time limit. |
| `--suppress` | Hides the real-time build logs from the console. |

---

## 💡 Examples

### Basic Version Check
```bash
/mvn cmd --version
```

### Build a Plugin (Using Maven's -f flag)
```bash
/mvn cmd clean install -f MyPlugin/pom.xml
```

### Build with Safety Timeout
```bash
/mvn cmd --timeout=120 clean install -f MyPlugin/pom.xml
```

### Silent Build
```bash
/mvn cmd --suppress clean install
```

---

## 📂 Directory Structure

The plugin creates its own directory in the server root to store the Maven binaries, keeping your server organized.

```text
server-root/
├── mavenbridge/
│   └── maven/
│       └── apache-maven-3.9.12/   <-- The Maven installation
├── plugins/
│   └── mavenbridge-spigot-1.0.0.jar
└── ...
```

---

## 🏗️ Building from Source

To build this project yourself, you need **JDK 17** or higher and **Maven**.

```bash
git clone https://github.com/vanes430/MavenBridge.git
cd MavenBridge
mvn clean install
```

The compiled JARs will be located in:
*   `target/mavenbridge-spigot-1.0.0.jar`
*   `target/mavenbridge-velocity-1.0.0.jar`

---

## 📝 License

This project is licensed under the **GNU General Public License v3.0**.
