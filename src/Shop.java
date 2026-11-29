
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Shop {

    private static final int EXPLORATIONS_PER_ROTATION = 10;

    private final List<Item> permanentStock;
    private final List<Item> exclusiveStock;
    private final Random random = new Random();

    private final Character player;

    private int explorationsSinceRefresh;

    public Shop(Character player) {
        if (player == null) {
            throw new IllegalArgumentException(
                    "Shop requires a valid player."
            );
        }

        this.player = player;

        permanentStock = new ArrayList<>();
        exclusiveStock = new ArrayList<>();

        createPermanentStock();
        refreshExclusiveStock();
    }

    /**
     * Creates items that are always available.
     */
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
     * Returns permanent stock available to this character.
     * Mana Potions are only available to Mages.
     */
    public List<Item> getPermanentStock() {

        List<Item> availableItems = new ArrayList<>();

        for (Item item : permanentStock) {

            if (item instanceof Potion) {
                Potion potion = (Potion) item;

                if (potion.getType() == PotionType.MANA
                        && !(player instanceof Mage)) {
                    continue;
                }
            }

            availableItems.add(item);
        }

        return Collections.unmodifiableList(availableItems);
    }

    /**
     * Returns the current exclusive stock.
     */
    public List<Item> getExclusiveStock() {
        return Collections.unmodifiableList(exclusiveStock);
    }

    /**
     * Generates a new selection of exclusive items.
     */
    public void refreshExclusiveStock() {

        exclusiveStock.clear();

        // Always include a weapon matching the player's class.
        exclusiveStock.add(createExclusiveWeapon());

        // Randomly select two different armor rarities.
        List<Rarity> armorRarities = new ArrayList<>();

        armorRarities.add(Rarity.UNCOMMON);
        armorRarities.add(Rarity.RARE);
        armorRarities.add(Rarity.LEGENDARY);

        Collections.shuffle(armorRarities, random);

        exclusiveStock.add(
                createExclusiveArmor(armorRarities.get(0))
        );

        exclusiveStock.add(
                createExclusiveArmor(armorRarities.get(1))
        );

        // Reset the exploration counter.
        explorationsSinceRefresh = 0;
    }

    /**
     * Creates an exclusive weapon matching the player's class.
     */
    private Weapon createExclusiveWeapon() {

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
                "A powerful weapon available only in the exclusive shop.",
                type,
                Rarity.LEGENDARY
        );
    }

    /**
     * Creates exclusive armor with the specified rarity.
     */
    private Armor createExclusiveArmor(Rarity rarity) {

        String name;

        switch (rarity) {
            case UNCOMMON:
                name = "Reinforced Armor";
                break;

            case RARE:
                name = "Knight's Armor";
                break;

            case LEGENDARY:
                name = "Legendary Armor";
                break;

            default:
                name = "Basic Armor";
        }

        return new Armor(
                name,
                "Exclusive armor with " + rarity + " quality.",
                rarity
        );
    }

    /**
     * Records one completed exploration.
     *
     * Refreshes exclusive stock after 10 explorations.
     *
     * @return true if the stock was refreshed.
     */
    public boolean recordExploration() {

        explorationsSinceRefresh++;

        if (explorationsSinceRefresh >= EXPLORATIONS_PER_ROTATION) {
            refreshExclusiveStock();
            return true;
        }

        return false;
    }

    /**
     * Returns how many explorations remain before stock refreshes.
     */
    public int getExplorationsUntilRefresh() {

        return Math.max(
                0,
                EXPLORATIONS_PER_ROTATION - explorationsSinceRefresh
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

            if (potion.getType() == PotionType.MANA) {
                return 125;
            }
        }

        if (item instanceof Weapon) {
            Rarity rarity = ((Weapon) item).getRarity();

            switch (rarity) {
                case COMMON:
                    return 250;
                case UNCOMMON:
                    return 750;
                case RARE:
                    return 2500;
                case LEGENDARY:
                    return 10000;
            }
        }

        if (item instanceof Armor) {
            Rarity rarity = ((Armor) item).getRarity();

            switch (rarity) {
                case COMMON:
                    return 200;
                case UNCOMMON:
                    return 600;
                case RARE:
                    return 2000;
                case LEGENDARY:
                    return 8000;
            }
        }

        return 0;
    }

    /**
     * Checks whether the exact item object is currently in stock.
     */
    private boolean isInStock(Item item) {

        for (Item stockItem : permanentStock) {
            if (stockItem == item) {
                return true;
            }
        }

        for (Item stockItem : exclusiveStock) {
            if (stockItem == item) {
                return true;
            }
        }

        return false;
    }

    /**
     * Attempts to purchase an item for this shop's character.
     *
     * @return true if the purchase succeeds.
     */
    public boolean purchase(Item item) {

        if (item == null || !isInStock(item)) {
            return false;
        }

        Inventory inventory = player.getInventory();

        // Weapons and armor cannot be purchased twice.
        // Potions can be purchased in unlimited quantities.
        if ((item instanceof Weapon || item instanceof Armor)
                && inventory.containsDuplicate(item)) {
            return false;
        }

        // Check weapon compatibility before charging the player.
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

        // Only Mages can purchase Mana Potions.
        if (item instanceof Potion) {

            Potion potion = (Potion) item;

            if (potion.getType() == PotionType.MANA
                    && !(player instanceof Mage)) {
                return false;
            }
        }

        int price = getPrice(item);

        // Do not complete the purchase if the player cannot afford it.
        if (price <= 0 || !player.spendGold(price)) {
            return false;
        }

        // Add the purchased item to the player's inventory.
        if (item instanceof Weapon) {
            inventory.addWeapon((Weapon) item);

        } else if (item instanceof Armor) {
            inventory.addArmor((Armor) item);

        } else if (item instanceof Potion) {
            inventory.addPotion((Potion) item);
        }

        // Exclusive items disappear after purchase.
        // Permanent items remain available.
        exclusiveStock.remove(item);

        return true;
    }
}
