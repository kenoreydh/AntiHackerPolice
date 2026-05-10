# 👮 AntiHackerPolice
> **"Proactive security driven by your own community."**

**AntiHackerPolice** is an innovative moderation management plugin for Paper (1.21.2+) that transforms your trusted players into a dedicated police force. Through an invisible patrolling system, tactical teleports, and economic rewards, this plugin turns hacker surveillance into a dynamic and rewarding gameplay experience.

---

## ✨ Core Features

### 🕵️ Patrol & Raid System
By using `/policia iniciar`, players enter a specialized state managed by the `RaidManager`. Officers can monitor suspicious users without interfering with normal gameplay, allowing for clean observation of potential hacks or rule-breaking.

### 🛡️ Tactical Random Teleport (TP)
The `/policia tp` function allows officers to jump between players quickly, making it easy to maintain constant supervision across different areas of the server.

### 💰 Rewards & Ranks (Vault)
Good work pays off! The plugin integrates with **Vault** to allow administrators to grant monetary rewards to officers for their work. It also features a **progressive ranking system** (Cadet, Sergeant, etc.) based on the number of valid reports.

### 📊 Leaderboard & Statistics
An integrated leaderboard system that showcases the most effective officers on the server. You can check the `/policia top` in real-time to see who is leading the force.

---

## 📋 Command List

| Command | Alias | Function | Permission |
| :--- | :--- | :--- | :--- |
| `/policia` | `/police` | Opens the main menu (GUI). | `antihackerpolice.use` |
| `/policia iniciar` | - | Starts patrol/raid mode. | `antihackerpolice.use` |
| `/policia detener` | - | Ends the current patrol. | `antihackerpolice.use` |
| `/policia tp` | - | Randomly teleports to a player. | `antihackerpolice.use` |
| `/policia stats` | - | View your rank and reports. | `antihackerpolice.use` |
| `/policia top` | - | Displays the Top 10 officers. | `antihackerpolice.use` |
| `/policia recargar` | - | Reloads the configuration. | `antihackerpolice.admin` |
| `/modpagar <p> <m>` | - | Pays a reward to an officer. | `antihackerpolice.admin` |

---

## 📊 PlaceholderAPI Variables
You can use these variables in holograms or the Tab list:
*   `%ahp_detenciones%`: Total valid reports.
*   `%ahp_rango%`: Name of the officer's current rank.

---

## ⚙️ Installation & Requirements
1.  **Core:** Paper 26.1.X (Versions 1.21.2 or higher).
2.  **Dependencies:** [Vault](https://www.spigotmc.org/resources/vault.343/) (Required) and [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) (Optional).

---

> ### 💡 Why use this plugin?
> Unlike automated anti-cheats, AntiHackerPolice leverages the human factor. Your veteran players know your server better than anyone; give them the tools to protect it and reward them for their service.
