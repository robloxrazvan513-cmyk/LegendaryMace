# LegendaryMace

Plugin Paper pentru Minecraft 1.21.4, compilare cu Java 21.

## Build
1. Instaleaza JDK 21 si Maven.
2. Din folderul proiectului ruleaza: `mvn clean package`
3. JAR-ul va aparea in `target/LegendaryMace-1.0.0.jar`.
4. Copiaza JAR-ul in folderul `plugins` al serverului Paper 1.21.4.

## Comenzi
- `/mace` sau `/mace help`
- `/mace give <player>`
- `/mace effects`
- `/mace seteffect <sonic|lightning|soul|random>`
- `/mace random`
- `/mace toggle`
- `/mace reload`

## Utilizare
Tine Legendary Mace in mana si loveste o entitate. Pentru meniul de efecte, tine mace-ul si foloseste Shift + click dreapta.

## Permisiuni
- `legendarymace.admin` (OP)
- `legendarymace.give` (OP)
- `legendarymace.gui` (toata lumea)
- `legendarymace.effects` (OP)
- `legendarymace.reload` (OP)

Nota: sursa este adaugata in repository; compilarea JAR nu a fost efectuata aici.
