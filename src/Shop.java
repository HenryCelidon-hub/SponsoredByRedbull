import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Shop {

    private final List<Item> permanentStock;
    private final List<Item> exclusiveStock;
    private final Random random = new Random();

    public Shop() {
        permanentStock = new ArrayList<>();
        exclusiveStock = new ArrayList<>();

        createPermanentStock();
        refreshExclusiveStock();
    }

    private void createPermanentStock() {

        permanentStock.add(new Potion(
                "Health Potion",
                "Restores 50 health.",
                PotionType.HEALTH,
                50
        ));

        permanentStock.add(new Potion(
                "Mana Potion",
                "Restores 40 mana.",
                PotionType.MANA,
                40
        ));
    }

    /**
     * Replaces the rotating exclusive items.
     */
    public void refreshExclusiveStock() {

        exclusiveStock.clear();

        // The exclusive weapon is selected from the player's class
        // when the shop is opened through getExclusiveWeapon().
        exclusiveStock.add(new Armor(
                "Reinforced Armor",
                "Strong exclusive armor.",
                Rarity.RARE
        ));

        exclusiveStock.add(new Armor(
                "Legendary Armor",
                "Extremely powerful armor.",
                Rarity.LEGENDARY
        ));
    }

    public List<Item> getPermanentStock() {
        return Collections.unmodifiableList(permanentStock);
    }

    public List<Item> getExclusiveStock() {
        return Collections.unmodifiableList(exclusiveStock);
    }

    /**
     * Creates a weapon that matches the player's character class.
     */
    public Weapon getExclusiveWeapon(Character player) {

        WeaponType type;
        String name;

        if (player instanceof Warrior) {
            type = WeaponType.SWORD;
            name = "Champion's Sword";
        } else if (player instanceof Mage) {
            type = WeaponType.STAFF;
            name = "Archmage Staff";
        } else {
            type = WeaponType.BOW;
            name = "Dragon Hunter Bow";
        }

        return new Weapon(
                name,
                "A powerful exclusive weapon.",
                type,
                Rarity.LEGENDARY
        );
    }

    /**
     * Returns the purchase price of an item.
     */
    public int getPrice(Item item) {

        if (item instanceof Potion) {
            Potion potion = (Potion) item;

            if (potion.getType() == PotionType.HEALTH) {
                return 100;
            }

            return 125;
        }

        if (item instanceof Weapon) {
            Rarity rarity = ((Weapon) item).getRarity();

            switch (rarity) {
                case COMMON: return 250;
                case UNCOMMON: return 750;
                case RARE: return 2500;
                case LEGENDARY: return 10000;
            }
        }

        if (item instanceof Armor) {
            Rarity rarity = ((Armor) item).getRarity();

            switch (rarity) {
                case COMMON: return 200;
                case UNCOMMON: return 600;
                case RARE: return 2000;
                case LEGENDARY: return 8000;
            }
        }

        return 0;
    }

    /**
     * Attempts to purchase an item.
     */
    public boolean purchase(Item item, Character player) {

        if (item == null) {
            return false;
        }

        Inventory inventory = player.getInventory();

        if (inventory.containsDuplicate(item)) {
            return false;
        }

        // Check class compatibility before charging the player.
        if (item instanceof Weapon) {
            Weapon weapon = (Weapon) item;

            if (player instanceof Warrior
                    && weapon.getType() != WeaponType.SWORD) {
                return false;
            }

            if (player instanceof Mage
                    && weapon.getType() != WeaponType.STAFF) {
                return false;
            }

            if (player instanceof Archer
                    && weapon.getType() != WeaponType.BOW) {
                return false;
            }
        }

        int price = getPrice(item);

        if (price <= 0 || !player.spendGold(price)) {
            return false;
        }

        if (item instanceof Weapon) {
            inventory.addWeapon((Weapon) item);
        } else if (item instanceof Armor) {
            inventory.addArmor((Armor) item);
        } else if (item instanceof Potion) {
            inventory.addPotion((Potion) item);
        }

        return true;
    }
}