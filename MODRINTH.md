A Minecraft Fabric client mod for debugging server plugin GUIs. It lets you close GUIs without telling the server, de-sync them, hold back or block container clicks, fabricate click packets by hand, chat while a GUI is open and bypass server resource packs.

> **Note:** UI Utils Reworked is a rework of the original **UI-Utils** mod, with a new config, Mod Menu support and more. It is not affiliated with the authors of the original mod and does **not** contain the network controlling features of its newer closed-source versions.

## Disclaimer

This mod is a debugging tool for server plugin GUIs. Only use it in singleplayer, on servers you own, or on servers whose operator allows it. It is not meant as a duplication or cheating tool. See the [Terms of Use](https://github.com/DZultra/UiUtilsReworked/blob/latest/TERMS.md) for the intended use, your responsibilities and how liability is handled.

Issue reports and pull requests on [GitHub](https://github.com/DZultra/UiUtilsReworked) are welcome and will be considered, but I cannot guarantee that I will be able to fix or implement them. I will try to keep this mod updated, but I cannot guarantee that it will always be compatible with the latest versions of Minecraft or Fabric API.

## What this mod does
 
When you open any inventory or container, a column of buttons and a chat field appear in the top left corner of the screen. They are listed here from top to bottom in their default order, which can be changed in the settings:

* **Close without packet** closes your current GUI without sending a `ServerboundContainerClosePacket`, so the server still thinks it is open.
* **De-sync** does the opposite: it closes the GUI server-side while it stays open client-side.
* **Send packets: true/false** sets whether the client sends `ServerboundContainerClickPacket`s and `ServerboundContainerButtonClickPacket`s at all.
* **Delay packets: true/false** holds those packets back while it is on and sends them all at once when it is turned off.
* **Save GUI** stores your current GUI. Press the **Restore Screen** key (`V` by default) to reopen it.
* **Disconnect and send packets** sends all delayed packets and disconnects right afterward (this can cause race conditions on non-vanilla servers).
* **Fabricate packet** opens a window to build your own click and button click packets.
* **Copy GUI Title JSON** copies the title of the current GUI as JSON.
* The **chat box** lets you chat or run commands while a GUI is open.

In the bottom left corner, **Drop cursor item: true/false** sets whether clicking one of the mod's buttons or the chat box while an item is on your cursor drops that item (newer Minecraft versions do that) or keeps it on the cursor like the original UI-Utils did. Clicking the toggle itself never drops the item. It is off by default and reset when you leave a server or restart the game.

To the right of the buttons, **Sync Id** and **Revision** show the numbers the client and server use to keep GUI packets in sync. You need them for the Fabricate packet window, and they can be hidden in the settings.

Books and lecterns get the same buttons. The sign editor gets **Close without packet** (closes the sign without sending its text) and **Disconnect**, and the in-bed screen gets **Client wake up** (wakes you up client-side only).

Hold the **Reach Containers** key (unbound by default, so set it in the controls screen first) to see and open containers through walls. While it is held, chests, barrels, shulker boxes, ender chests, hoppers, furnaces, dispensers, droppers, crafters, brewing stands, chest boats and minecarts with a chest or hopper within 16 blocks are outlined: white for the one you are aiming at, green for those in reach, orange for those too far away and red for those that can't be opened because something blocks them, such as a chest under a solid block. Locked containers can't be recognized. A right click opens the white one, even with blocks or entities in between. Your reach stays the normal one, and attacking and mining still stop at the wall. Servers may block this or not allow it.

The mod can also bypass server resource packs (see Configuration below).

## Compatibility

| Minecraft Version      | Supported                          |
|------------------------|------------------------------------|
| {{proper_mc_version}}+ | ✅                                 |
| 26.1.2 - 26.4          | ❌ (older releases, not supported) |

## Dependencies

| Fabric API                | YetAnotherConfigLib | Mod Menu (Optional) |
|---------------------------|---------------------|---------------------|
| \>={{fabric_api_version}} | \>={{yacl}}         | \>={{mod_menu}}     |

## Commands & keybinds

* `/uiutils toggle` turns the whole mod on or off.
* `/uiutils config` opens the settings.
* **Restore Screen** (`V` by default) reopens the GUI stored with **Save GUI**.
* **Open Settings** (unbound by default) opens the settings.
* **Reach Containers** (unbound by default) shows and opens containers through walls while it is held.

All keybinds can be changed in the vanilla controls screen under **UI Utils Reworked**. The commands are client-side only and also work from the chat box.

## Configuration

The settings can be changed via YACL (accessible through Mod Menu, `/uiutils config` and the Open Settings keybind) or at `minecraft/config/ui_utils_reworked.json5`.

* Set `enabled` to `false` to turn the whole mod off. No buttons, overlay or chat box are shown, packets are no longer held back or blocked, delayed packets are dropped, resource packs are no longer bypassed and the Reach Containers key does nothing. (true by default; every other option only applies while this is `true`)
* Set `showContainerInfo` to `false` to hide the Sync Id and Revision overlay. (true by default)
* Set `containerScreens`, `bookScreens`, `signScreens` or `inBedScreen` to `false` to hide the buttons on container screens, books and lecterns, the sign editor or the in-bed screen. (all true by default)
* Set `keepPacketToggles` to `true` to keep **Send packets** and **Delay packets** as they are when you leave a server. (false by default, so both are reset when you leave; they are always reset when the game restarts, and delayed packets are always dropped when you leave a server)
* Set `resourcePackBypass` to `true` to tell servers that their required resource pack was downloaded and loaded, without actually downloading it. (false by default)
* Set `forceDeny` to `true` to also bypass resource packs the server marks as optional. Try this if you still get kicked. (false by default, only affects packs if `resourcePackBypass` is set to `true`)
* Use the Container Widgets list (`containerWidgets` in the config file) to choose which buttons are shown in container screens, books and lecterns, and in which order from top to bottom. Entries can be moved with the arrows, removed, and added back at the bottom. Only existing widgets can be added and each one is shown once. The possible entries are `CLOSE_WITHOUT_PACKET`, `DE_SYNC`, `SEND_PACKETS`, `DELAY_PACKETS`, `SAVE_GUI`, `DISCONNECT_AND_SEND_PACKETS`, `FABRICATE_PACKET`, `COPY_GUI_TITLE_JSON` and `CHAT_BOX`, which is also the default order.

## License & Terms

UI Utils Reworked is licensed under the [MIT License](https://github.com/DZultra/UiUtilsReworked/blob/latest/LICENSE): you may use, copy, modify and distribute it, including commercially, as long as you include the copyright notice and the license text. Using the mod is subject to the [Terms of Use](https://github.com/DZultra/UiUtilsReworked/blob/latest/TERMS.md).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
