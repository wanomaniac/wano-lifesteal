# 💔 Lifesteal Fabric

<div align="center">

![Fabric](https://img.shields.io/badge/Mod%20Loader-Fabric-dbd0b4?style=for-the-badge&logo=data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAA4AAAAOCAYAAAAfSC3RAAAACXBIWXMAAAsTAAALEwEAmpwYAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAFISURBVHgBjZLNSsNAFIXPmZhNZxJnYlJbUyuKVEQQxI0PoCsX4toX8AVcuXHrA7h0I4gIIlQQpEXUikqt1h+a/kxmMjOZGW9GKLRYPHDhwuF+3HvPBYC/EsYYqKoKhBDQ9R8wDAM8z4Nt24Son19fgKqqcHR0hN1uF2q1GhwfH8Pm5iYSR9uIooiiKKJhGNI0TalUKikdx6F5nqckSaLNZpN+mzABPM+D+XyO/X6fVioVPDg4wNFohLZtI8dxhG3bhGEYklZfkQdN04Asy7BYLKAoCpimCb7vg23bsFgsQBRFYFkWOI4D13UhDMOlxlarlQKCILBarSLP8xgEwRsiCIJSSJIUBM2XKIrg8/MDk8kE5vM5eJ4HnU4HhsMhDAYDCMPws8i/yysShmFAlmUwTRNs2wZVVUFRFJBlGQRBgOl0CpZlxcnzlz/PFQZ/dJ7PWQAAAABJRU5ErkJggg==)
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.20.2%20%7C%201.20.3%20%7C%201.21.6%20%7C%201.21.7-62B47A?style=for-the-badge&logo=minecraft)
![Fabric API](https://img.shields.io/badge/Fabric%20API-0.128.1-dbd0b4?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21+-EC2025?style=for-the-badge&logo=java)

[How to Play](#usage) • [Commands](#commands) • [Recipes](#recipes) • [Server Settings](#configuration)

</div>

---

## 📖 Description

**LifeSteal** provides a refined and customizable version of the classic experience, where if you kill a player, you gain a heart; losing all your hearts will get you banned!

### ✨ Key Features

- **❤️ Heart Stealing**: Gain hearts by eliminating other players
- **💔 Heart Loss**: Lose hearts upon death
- **🧩 Heart Fragments**: Collect fragments to craft full hearts
- **💡 Beacon of Life**: Revive eliminated players who have lost all of their hearts
- **⚙️ Customizable**: Extensive configuration options for server admins
- **🎮 Quality of Life**: Toggle notifications, messages, and sounds

---

## 🎮 Usage

### Heart Mechanics

- **Default Hearts**: Players start with 10 hearts (20 HP)
- **Maximum Hearts**: Can be configured by server admins; defaults to 20
- **Minimum Hearts**: Players with 0 hearts enter a death-banned state
- **Heart Items**: Right-click to consume and gain additional hearts

---

## 🛠️ Commands

### 👤 Player Commands

#### `/withdraw <amount>`
Withdraws hearts from your health and converts them into Heart items
- **Usage**: `/withdraw 3` - Withdraws 3 hearts
- **Permission**: Available to all players
- **Note**: Cannot withdraw below 1 heart

#### `/lifesteal-client <messages|notifications|sounds>`
Toggle client-side quality of life features
- **messages**: Toggle death/kill messages
- **notifications**: Toggle on-screen notifications
- **sounds**: Toggle sound effects

### 🔧 Operator Commands

#### `/revive`
Opens the Beacon of Life interface without requiring the item
- **Permission**: Operator only
- **Usage**: Useful for admins to revive players

#### `/lifesteal-config <info|reload>`
Manage server configuration
- **info**: Display current configuration values
- **reload**: Reload configuration from file
- **Permission**: Operator only

#### `/deathban <player>`
Manually death-ban a player (set their hearts to 0)
- **Permission**: Operator only
- **Usage**: `/deathban PlayerName` - Death-bans the specified player

---

## 📜 Recipes

### 🧩 Heart Fragment
*Collect these to craft full hearts!*

![Heart Fragment Recipe](https://cdn.modrinth.com/data/cached_images/621d3805b670bb7a0c86976a75220c0507946cda.png)

**Crafting Recipe:**
```
D D D
D T D    D = Diamond Block
D D D    T = Totem of Undying
```

### ❤️ Heart
*Consume to gain an additional heart!*

![Heart Recipe](https://cdn.modrinth.com/data/cached_images/634092de2893be263eca1d05b0905d568f365c60.png)

**Crafting Recipe:**
```
N F N    N = Nether Star
F G F    F = Heart Fragment
N F N    G = Enchanted Golden Apple
```
*Makes 1 Heart*

### 🏮 Beacon of Life
*Revive players who have lost all their hearts!*

![Beacon of Life Recipe](https://cdn.modrinth.com/data/cached_images/f48c958b8ca1767abc107e51574ec59aba13ecd8.png)

**Crafting Recipe:**
```
N H N    N = Netherite Block
H R H    H = Heart
N H N    R = Recovery Compass
```

---

## ⚙️ Configuration

The mod includes a comprehensive configuration system for server administrators. Configuration file (`lifesteal-config.json`) is located in the `config` folder.

### 📋 Configuration Options

| Option | Default | Description |
|--------|---------|-------------|
| `maxHearts` | 20 | Maximum hearts a player can have |
| `enableReviveBeacon` | true | Whether the Beacon of Life is enabled |
| `enableDeathPenalty` | true | Whether players lose hearts on death |
| `reviveHearts` | 3 | Hearts given to revived players |
| `deathBanType` | "BAN" | What happens at 0 hearts: "BAN" or "SPECTATOR" |
| `fullHeartOnUse` | true | Whether heart items give full (true) or empty (false) hearts |
| `withdrawFullInventoryAction` | "DROP" | When inventory is full during withdraw: "DROP" or "CANCEL" |

Use `/lifesteal-config reload` to apply changes without restarting the server, or `/lifesteal-config info` to view current settings.

---

## 🚀 Roadmap

### Version 1.2 (Coming Soon)
- ✅ UUID compatibility for `/deathban` command
- ✅ Fix for `/revive` command
- ✅ Recipe customization system

### Version 1.3 (Planned)
- 🔄 Final death customization options
- 🔄 Improved Beacon of Life mechanics

### Version 1.4 (Future)
- 🔄 Enhanced final death sequence
- 🔄 Advanced revive animations

### Version TBD
- 🔄 Improved item textures
- 🔄 Performance optimizations
- 🔄 Timed Revivals
- 🔄 Minimum Heart Count
- 🔄 Heart Gain Config Option
- 🔄 Heart Fragments Toggle
- 🔄 Default Heart Count
---

<div align="center">

</div>
