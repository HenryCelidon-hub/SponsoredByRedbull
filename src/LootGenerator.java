import java.util.Random;
import java.util.Scanner;

public class LootGenerator {
    private final Random random = new Random();

    private Rarity generateRarity(int level) {
        int roll = random.nextInt(100);
        if (level >= 10 && roll < 3) return Rarity.LEGENDARY;
        if (level >= 6 && roll < 15) return Rarity.RARE;
        if (level >= 3 && roll < 40) return Rarity.UNCOMMON;
        return Rarity.COMMON;
    }

    public Item generateItem(int level, Character player) {
        int roll = random.nextInt(100);
        if (roll < 40) {
            WeaponType type = player instanceof Warrior ? WeaponType.SWORD
                    : player instanceof Mage ? WeaponType.STAFF : WeaponType.BOW;
            String name = player instanceof Warrior ? "Sword"
                    : player instanceof Mage ? "Staff" : "Bow";
            return new Weapon(name, "A weapon discovered during exploration.",
                    type, generateRarity(level));
        }
        if (roll < 70)
            return new Armor("Armor", "Protective equipment.", generateRarity(level));
        if (player instanceof Mage && random.nextBoolean())
            return new Potion("Mana Potion", "Restores 40 mana.", PotionType.MANA, 40);
        return new Potion("Health Potion", "Restores 50 health.", PotionType.HEALTH, 50);
    }

    public void addToInventory(Item item, Character player) {
        if (item instanceof Weapon) player.getInventory().addWeapon((Weapon)item);
        else if (item instanceof Armor) player.getInventory().addArmor((Armor)item);
        else if (item instanceof Potion) player.getInventory().addPotion((Potion)item);
    }

    /** Returns zero, one, or two chest rewards according to the existing probabilities. */
    public Item[] generateChestItems(Character player) {
        int roll = random.nextInt(100);
        if (roll < 20) return new Item[0];
        Item first = generateItem(player.getLevel(), player);
        if (roll < 50) return new Item[]{first};
        return new Item[]{first, generateItem(player.getLevel(), player)};
    }

    /** Returns an enemy drop, or null when the enemy drops nothing. */
    public Item generateEnemyDrop(Enemy enemy, Character player) {
        if (random.nextInt(100) >= 40) return null;
        return generateItem(enemy.getLevel(), player);
    }

    public void openChest(Character player, Scanner scanner) {
        System.out.println("\\nYou discovered a treasure chest!");
        Item[] items = generateChestItems(player);
        if (items.length == 0) {
            System.out.println("The chest is empty!");
        } else if (items.length == 1) {
            addToInventory(items[0], player);
            System.out.println("You received " + items[0].getName() + "!");
        } else {
            System.out.println("1. " + items[0].getName());
            System.out.println("2. " + items[1].getName());
            System.out.print("Choose an item: ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (choice >= 0 && choice < 2) addToInventory(items[choice], player);
            } catch (NumberFormatException ignored) { }
        }
    }
}
