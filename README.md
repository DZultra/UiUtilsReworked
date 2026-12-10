# UI Utils Reworked

A Minecraft Fabric client mod for debugging server plugin GUIs. It lets you close GUIs without telling the server, de-sync them, hold back or block container clicks, fabricate click packets by hand, chat while a GUI is open and bypass server resource packs.

> [!NOTE]
> UI Utils Reworked is a rework of the original **UI-Utils** mod, with a new config, Mod Menu support and more. It is not affiliated with the authors of the original mod and does **not** contain the network controlling features of its newer closed-source versions.

## Disclaimer

This mod is a debugging tool for server plugin GUIs. Only use it in singleplayer, on servers you own, or on servers whose operator allows it. It is not meant as a duplication or cheating tool. See the [Terms of Use](TERMS.md) for the intended use, your responsibilities and how liability is handled.
Any issue reports or pull requests are welcome and will be considered, but I cannot guarantee that I will be able to fix or implement them.
I will try to keep this mod updated, but I cannot guarantee that it will always be compatible with the latest versions of Minecraft or Fabric API.

## What this mod does

When you open any inventory or container, a column of buttons and a chat field appear in the top left corner of the screen. They are listed here from top to bottom in their default order, which can be changed in the [settings](#configuration):

* **Close without packet** closes your current GUI without sending a `ServerboundContainerClosePacket`, so the server still thinks it is open.
* **De-sync** does the opposite: it closes the GUI server-side while it stays open client-side.
* **Send packets: true/false** sets whether the client sends `ServerboundContainerClickPacket`s and `ServerboundContainerButtonClickPacket`s at all.
* **Delay packets: true/false** holds those packets back while it is on and sends them all at once when it is turned off.
* **Save GUI** stores your current GUI. Press the **Restore Screen** key (`V` by default) to reopen it.
* **Disconnect and send packets** sends all delayed packets and disconnects right afterwards (this can cause race conditions on non-vanilla servers).
* **Fabricate packet** opens a window to build your own click packets (see the [tutorial](#fabricate-packet-tutorial)).
* **Copy GUI Title JSON** copies the title of the current GUI as JSON.
* The **chat box** lets you chat or run commands while a GUI is open.

To the right of the buttons, **Sync Id** and **Revision** show the numbers the client and server use to keep GUI packets in sync. You need them for the [Fabricate packet](#fabricate-packet-tutorial) windows, and they can be hidden in the settings.

Books and lecterns get the same buttons. The sign editor gets **Close without packet** (closes the sign without sending its text) and **Disconnect**, and the in-bed screen gets **Client wake up** (wakes you up client-side only).

The mod can also bypass server resource packs, see [Configuration](#configuration).

## Commands & keybinds

* `/uiutils toggle` turns the whole mod on or off.
* `/uiutils config` opens the settings.
* **Restore Screen** (`V` by default) reopens the GUI stored with **Save GUI**.
* **Open Settings** (unbound by default) opens the settings.

Both keybinds can be changed in the vanilla controls screen under **UI Utils Reworked**. The commands are client-side only and also work from the chat box.

## Configuration

The settings can be changed via YACL (accessible through Mod Menu, `/uiutils config` and the Open Settings keybind) or at `minecraft/config/ui_utils_reworked.json5`. Settings saved by UI Utils Updated (`ui_utils_updated.json5`) are taken over automatically the first time the mod starts.

* Set `enabled` to `false` to turn the whole mod off. No buttons, overlay or chat box are shown, packets are no longer held back or blocked, delayed packets are dropped and resource packs are no longer bypassed. (true by default; every other option only applies while this is `true`)
* Set `showContainerInfo` to `false` to hide the Sync Id and Revision overlay. (true by default)
* Set `containerScreens`, `bookScreens`, `signScreens` or `inBedScreen` to `false` to hide the buttons on container screens, books and lecterns, the sign editor or the in-bed screen. (all true by default)
* Set `keepPacketToggles` to `true` to keep **Send packets** and **Delay packets** as they are when you leave a server. (false by default, so both are reset when you leave; they are always reset when the game restarts, and delayed packets are always dropped when you leave a server)
* Set `resourcePackBypass` to `true` to tell servers that their required resource pack was downloaded and loaded, without actually downloading it. (false by default)
* Set `forceDeny` to `true` to also bypass resource packs the server marks as optional. Try this if you still get kicked. (false by default, only affects packs if `resourcePackBypass` is set to `true`)
* Use the Container Widgets list (`containerWidgets` in the config file) to choose which buttons are shown in container screens, books and lecterns, and in which order from top to bottom. Entries can be moved with the arrows, removed, and added back at the bottom. Only existing widgets can be added and each one is shown once. The possible entries are `CLOSE_WITHOUT_PACKET`, `DE_SYNC`, `SEND_PACKETS`, `DELAY_PACKETS`, `SAVE_GUI`, `DISCONNECT_AND_SEND_PACKETS`, `FABRICATE_PACKET`, `COPY_GUI_TITLE_JSON` and `CHAT_BOX`, which is also the default order.

## Fabricate packet tutorial

The **Fabricate packet** button opens a window with one tab per packet type: **Click Slot** and **Button Click**. The window may not work on macOS. The rest of the mod should.

### Click Slot

`ServerboundContainerClickPacket`s are what the client sends to the server when clicking any slot in a GUI (e.g. shift clicking an item).

The **Click Slot** tab looks like this:

![image](images/click_slot_packet.png)

* Enter the **Sync Id** and **Revision** values you see in the in-game GUI.
* Set **Slot** to the slot you would like to click (starting from 0). You can generally find the slot layout of common GUIs online, e.g. the double chest:

  ![image](images/slots.png)

* Set **Button** to 0 for a left-click or 1 for a right-click (0-8 and 40 are explained below).
* Set **Action** to one of these options:

  ![image](images/click_slot_actions.png)

  * `PICKUP` puts the item in the slot on your cursor or vice versa.
  * `QUICK_MOVE` is a shift click.
  * `SWAP` acts as a hotbar or offhand swap: with **Button** set to 0-8 it swaps the item in **Slot** with that hotbar slot (starting from 0), with **Button** set to 40 it swaps it with your offhand.
  * `CLONE` acts as a middle click to clone items (only works in creative mode).
  * `THROW` drops the item in **Slot**.
  * `QUICK_CRAFT` is a bit complicated, so you will have to experiment yourself or look into some code for it.
  * `PICKUP_ALL` picks up all items matching the item on your cursor, as long as **Slot** is within the bounds of that GUI.
* **Times to send** sets how many times the packet is sent when pressing **Send**.
* The **Delay** checkbox makes the packet follow **Send packets** and **Delay packets** like a normal click.
* **Send** (or pressing Enter in any field) sends the packet and tells you whether it was sent successfully.

Example: clicking **Send** here drops the bedrock item on the ground.

![image](images/click_slot_example.png)

![image](images/click_slot_example_2.png)

### Button Click

`ServerboundContainerButtonClickPacket`s are what the client sends to the server when clicking a button in a GUI (e.g. clicking an enchantment in an enchantment table).

The **Button Click** tab looks like this:

![image](images/button_click_packet.png)

* Enter the **Sync Id** you see in the in-game GUI.
* Set **Button Id** to the button you would like to click (starting from 0).
* **Times to send**, **Delay** and **Send** work like in the Click Slot tab.

Example:

![image](images/enchant.png)

![image](images/enchant_2.png)

![image](images/enchant_3.png)

## Compatibility

| Minecraft Version | Supported                          |
|-------------------|------------------------------------|
| 26.4+             | ✅                                 |
| 26.1.2 - 26.3     | ❌ (older releases, not supported) |

## Dependencies

| Fabric API          | YetAnotherConfigLib   | Mod Menu (Optional) |
|---------------------|-----------------------|---------------------|
| \>=0.169.3+26.4     | \>=3.9.12+26.4-fabric | \>=22.0.0-rc.1      |

## License & Terms

UI Utils Reworked is licensed under [CC BY-NC-SA 4.0](LICENSE): you may share and adapt it for non-commercial purposes, as long as you credit the original, indicate your changes and share your version under the same license. Using the mod is subject to the [Terms of Use](TERMS.md).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
