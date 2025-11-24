# BiS (Best in Slot) Finder Plugin

A RuneLite plugin that helps players find the best gear upgrades for their character.

## Current Functionality

### Core Features
- **Slot-Based Search**: Select any equipment slot (Head, Cape, Amulet, Weapon, Body, etc.) to find upgrades
- **Combat Style Filtering**: Filter items by Melee, Ranged, or Magic combat styles
- **Item Information Display**: View detailed stats including:
  - All offensive bonuses (Slash, Crush, Stab, Magic, Ranged)
  - Attack speed
  - Strength bonuses
  - Magic damage percentage
- **Source Information**: See where items can be obtained:
  - Monster drops with rarity
  - Shop locations with prices
- **Wiki Integration**: Click any item to open its OSRS Wiki page
- **Right-Click Integration**: Right-click equipment in-game to quickly search for upgrades

### Technical Implementation
- Modern Gradle build system for easy development
- Uses RuneLite's `latest.release` dependency for compatibility
- Asynchronous wiki scraping for item sources
- Custom UI with collapsible item panels
- Efficient item image loading from game cache

## Installation

### For Development
1. Clone the repository:
   ```bash
   git clone https://github.com/glukt/BiS-Plugin.git
   cd BiS-Plugin
   ```

2. Build and run:
   ```bash
   ./gradlew build
   ./gradlew run
   ```

### For Users
- Install via RuneLite's Plugin Hub (once submitted)
- Or manually add as an external plugin

## Planned Improvements

### High Priority
1. **Player Requirement Checking** 🎯
   - Track player's current stats (Attack, Strength, Defence, etc.)
   - Check quest completion status
   - Implement "Meets Requirements" toggle to filter items:
     - **Meets Requirements**: Only show items the player can currently equip
     - **All**: Show all upgrades regardless of requirements
   - Display requirement badges on items (e.g., "Requires 75 Attack")

2. **Enhanced Wiki Integration** 📚
   - Learn from `loot-lookup` plugin's wiki parsing techniques
   - Extract requirement information directly from wiki
   - More efficient item data retrieval
   - Cache wiki data to reduce network requests

3. **Smart Recommendations** 🧠
   - Calculate DPS (Damage Per Second) for different setups
   - Recommend gear based on player's current combat stats
   - Suggest quest unlocks for high-value items
   - Priority ranking (best bang-for-buck upgrades)

### Medium Priority
4. **Current Equipment Comparison**
   - Show side-by-side stats with currently equipped item
   - Highlight stat changes (green for improvements, red for downgrades)
   - "Equip" button to swap items directly

5. **Budget Filtering**
   - Set maximum GP budget for recommendations
   - Mark items as "Free" (quest rewards, minigame rewards)
   - Alternative cheap options for ironman accounts

6. **Build Presets**
   - Save favorite gear setups (e.g., "Slayer Melee", "Zulrah Range")
   - One-click view of complete gear progression paths
   - Share builds with friends via import/export

### Low Priority
7. **UI/UX Improvements**
   - Item tooltips with detailed breakdowns
   - Search/filter by item name
   - Sort options (by DPS, by cost, by difficulty to obtain)
   - Dark mode refinements

8. **Advanced Features**
   - Prayer/potion boost calculations
   - PvM boss-specific recommendations
   - PvP gear suggestions
   - Accuracy calculator integration

## Contributing

Contributions are welcome! Please:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## Credits

- Inspired by the OSRS community's gear progression guides
- Wiki data sourced from [OSRS Wiki](https://oldschool.runescape.wiki/)
- Built with [RuneLite](https://runelite.net/) plugin framework

## License

This project is licensed under the BSD 2-Clause License - see LICENSE file for details.
