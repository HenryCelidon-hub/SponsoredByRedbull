import java.util.Random;
import java.util.Scanner;

public class Exploration {
    private final Character player;
    private final Scanner scanner;
    private final Random random = new Random();
    private final LootGenerator lootGenerator = new LootGenerator();

    public Exploration(Character player, Scanner scanner) {
        this.player = player;
        this.scanner = scanner;
    }

    /** Generates an event for the Swing interface without reading console input. */
    public ExplorationEvent exploreForGui(Biome biome) {
        if (player.getHealth() <= 0) {
            return new ExplorationEvent(
                    ExplorationEvent.Type.NOTHING,
                    null,
                    null,
                    "You cannot explore while defeated."
            );
        }

        int roll = random.nextInt(100);

        if (roll < biome.getEnemyChance()) {
            String[] enemies = biome.getEnemies();
            String name = enemies[random.nextInt(enemies.length)];

            int min = Math.max(1, player.getLevel() - 5);
            int max = player.getLevel() + 3;
            int level = random.nextInt(max - min + 1) + min;

            Enemy enemy = new Enemy(name, level);

            return new ExplorationEvent(
                    ExplorationEvent.Type.ENCOUNTER,
                    enemy,
                    null,
                    "A level " + level + " " + name + " appears!"
            );
        }

        if (roll < biome.getEnemyChance() + biome.getTreasureChance()) {
            int goldReward = awardChestGold();
            Item[] chestItems = lootGenerator.generateChestItems(player);

            return new ExplorationEvent(
                    ExplorationEvent.Type.TREASURE,
                    null,
                    chestItems,
                    "You discovered a treasure chest with "
                            + goldReward + " gold!"
            );
        }

        return new ExplorationEvent(
                ExplorationEvent.Type.NOTHING,
                null,
                null,
                "You explored the " + biome + " but found nothing."
        );
    }

    public int awardChestItem(Item item) {
        return lootGenerator.addToInventory(item, player);
    }

    public Item generateEnemyDrop(Enemy enemy) {
        return lootGenerator.generateEnemyDrop(enemy, player);
    }

    // Original console exploration flow.
    public void explore(Biome biome) {
        if (scanner == null) {
            throw new IllegalStateException(
                    "Console exploration requires a Scanner."
            );
        }

        ExplorationEvent event = exploreForGui(biome);
        System.out.println(event.getMessage());

        if (event.getType() == ExplorationEvent.Type.ENCOUNTER) {
            Combat combat = new Combat(player, event.getEnemy(), scanner);
            CombatResult result = combat.start();

            if (result == CombatResult.VICTORY) {
                Item drop = generateEnemyDrop(event.getEnemy());

                if (drop != null) {
                    awardChestItem(drop);
                    System.out.println("Enemy dropped " + drop.getName() + "!");
                } else {
                    System.out.println("The enemy dropped no items.");
                }
            }
        } else if (event.getType() == ExplorationEvent.Type.TREASURE) {
            lootGenerator.openChest(player, scanner, event.getItems());
        }
    }

    public int awardChestGold() {
        int goldReward = 25 + (player.getLevel() * 25);
        player.addGold(goldReward);
        return goldReward;
    }
}
