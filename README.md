# Slot Swap (UNOFFICIAL)

Hold Left Alt and scroll to select a filled inventory slot above your current hotbar slot. Release Alt to request the swap. Scroll back to the hotbar to cancel.

Install on the client with Fabric Loader 0.16.14 or newer, Fabric API, Minecraft 1.21.1 and Java 21. Do not install alongside another version of Slot Swap.

This unofficial build adapts [TurtleArmyMc’s 1.21 source](https://github.com/TurtleArmyMc/Slot-Swap/tree/7fcf7b8b81a2bcf5cc27db5a40776333c471a0d3), with contributions by KosmX. The original project is [on CurseForge](https://www.curseforge.com/minecraft/mc-mods/slot-swap). See NOTICE, LICENSE and COPYING.

Build with Gradle 8.14.3 and Java 21 using `gradle clean build`. Run the isolated client probe with `gradle -b check.gradle clean runClient` before building. It checks row selection and class loading. Live rendering and server swaps have not been tested.

AI assisted with the adaptation, tests and documentation.
