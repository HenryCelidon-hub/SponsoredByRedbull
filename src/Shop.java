
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Shop catalog containing permanent supplies and rotating exclusive items.
 */
public class Shop {

    private static final int EXPLORATIONS_PER_ROTATION = 10;

    private final List<Item> permanentStock = new ArrayList<>();
    private final List<Item> rotatingStock = new ArrayList<>();
    private final Random random = new Random();

    private int explorationsSinceRefresh = 0;

    public Shop() {
        buildPermanentStock();
        refreshRotatingStock();
    }

    /**
     * Creates items that are always available in the shop.
     */
    private void buildPermanentStock() {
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

        permanentStock.add(new Weapon(
                "Sword",
                "A dependable sword.",
                WeaponType.SWORD,
                Rarity.COMMON
        ));

        permanentStock.add(new Weapon(
                "Staff",
                "A simple magic staff.",
                WeaponType.STAFF,
                Rarity.COMMON
        ));

        permanentStock.add(new Weapon(
                "Bow",
                "A simple hunting bow.",
                WeaponType.BOW,
                Rarity.COMMON
        ));

        permanentStock.add(new Armor(
                "Cloth Armor",
                "Basic protective clothing.",
                Rarity.COMMON
        ));
    }

    /**
     * Replaces the exclusive stock with three random higher-rarity items.
     * Also resets the exploration countdown.
     */
    public void refreshRotatingStock() {
        rotatingStock.clear();

        Rarity[] rarities = {
                Rarity.UNCOMMON,
                Rarity.RARE,
                Rarity.LEGENDARY
        };

        for (int i = 0; i < 3; i++) {

            Rarity rarity = rarities[random.nextInt(rarities.length)];

            switch (random.nextInt(4)) {

                case 0:
                    rotatingStock.add(new Weapon(
                            "Exclusive Sword",
                            "Limited shop weapon.",
                            WeaponType.SWORD,
                            rarity
                    ));
                    break;

                case 1:
                    rotatingStock.add(new Weapon(
                            "Exclusive Staff",
                            "Limited shop weapon.",
                            WeaponType.STAFF,
                            rarity
                    ));
                    break;

                case 2:
                    rotatingStock.add(new Weapon(
                            "Exclusive Bow",
                            "Limited shop weapon.",
                            WeaponType.BOW,
                            rarity
                    ));
                    break;

                default:
                    rotatingStock.add(new Armor(
                            "Exclusive Armor",
                            "Limited shop armor.",
                            rarity
                    ));
                    break;
            }
        }

        explorationsSinceRefresh = 0;
    }

    /**
     * Returns permanent stock without allowing outside modification.
     */
    public List<Item> getPermanentStock() {
        return Collections.unmodifiableList(permanentStock);
    }

    /**
     * Returns exclusive stock without allowing outside modification.
     */
    public List<Item> getRotatingStock() {
        return Collections.unmodifiableList(rotatingStock);
    }

    /**
     * Returns a combined list of all shop items.
     */
    public List<Item> getAllStock() {
        List<Item> all = new ArrayList<>(permanentStock);

        all.addAll(rotatingStock);

        return Collections.unmodifiableList(all);
    }

    /**
     * Checks whether an item is currently available for purchase.
     */
    public boolean isAvailable(Item item) {
        return item != null
                && (permanentStock.contains(item)
                || rotatingStock.contains(item));
    }

    /**
     * Returns the purchase price of an item.
     */
    public int getPrice(Item item) {

        if (item instanceof Potion) {
            return ((Potion) item).getType() == PotionType.MANA
                    ? 30 : 25;
        }

        int rarityValue = rarityValue(item);

        if (item instanceof Weapon) {
            return rarityValue * 2;
        }

        return rarityValue * 2 + 20;
    }

    /**
     * Returns the amount of gold earned when selling equipment.
     */
    public static int getSellValue(Item item) {

        if (item instanceof Potion) {
            return ((Potion) item).getType() == PotionType.MANA
                    ? 10 : 8;
        }

        int value = rarityValue(item);

        return Math.max(5, value / 2);
    }

    /**
     * Converts rarity into its base monetary value.
     */
    private static int rarityValue(Item item) {

        Rarity rarity = item instanceof Weapon
                ? ((Weapon) item).getRarity()
                : ((Armor) item).getRarity();

        switch (rarity) {

            case COMMON:
                return 10;

            case UNCOMMON:
                return 30;

            case RARE:
                return 75;

            case LEGENDARY:
                return 200;

            default:
                return 10;
        }
    }

    /**
     * Records one completed exploration.
     *
     * After ten explorations, exclusive stock is replaced.
     *
     * @return true if the exclusive stock was refreshed
     */
    public boolean recordExploration() {

        explorationsSinceRefresh++;

        if (explorationsSinceRefresh >= EXPLORATIONS_PER_ROTATION) {

            refreshRotatingStock();

            return true;
        }

        return false;
    }

    /**
     * Returns the number of explorations remaining before stock refreshes.
     */
    public int getExplorationsUntilRefresh() {
        return EXPLORATIONS_PER_ROTATION - explorationsSinceRefresh;
    }

    /**
     * Attempts to purchase an item from the shop.
     */
    public boolean purchase(Item stockItem, Character player) {

        if (player == null || !isAvailable(stockItem)) {
            return false;
        }

        // Only Mages can purchase mana potions.
        if (stockItem instanceof Potion
                && ((Potion) stockItem).getType() == PotionType.MANA
                && !(player instanceof Mage)) {

            return false;
        }

        // Check whether the weapon is compatible with the character.
        if (stockItem instanceof Weapon
                && !isCompatible((Weapon) stockItem, player)) {

            return false;
        }

        Item purchased = copyItem(stockItem);

        // Potions can be purchased repeatedly.
        // Weapons and armor cannot be duplicated.
        if (!(purchased instanceof Potion)
                && player.getInventory().containsDuplicate(purchased)) {

            return false;
        }

        int price = getPrice(stockItem);

        // Make sure the player can afford the item.
        if (!player.spendGold(price)) {
            return false;
        }

        // Add the purchased item to inventory.
        if(purchased instanceof Weapon) {
            player.getInventory().addWeapon((Weapon) purchased);
        } 
        else if(purchased instanceof Armor) {
            player.getInventory().addArmor((Armor) purchased);
        } 
        else if(purchased instanceof Potion) {
            player.getInventory().addPotion((Potion) purchased);
        } 
        
        //player.getInventory().addItem(purchased);

        // Permanent items remain available.
        // Purchased exclusive items are removed from rotating stock.
        rotatingStock.remove(stockItem);

        return true;
    }

    /**
     * Checks whether a weapon can be used by the character.
     */
    private boolean isCompatible(Weapon weapon, Character player) {

        return (player instanceof Warrior
                && weapon.getType() == WeaponType.SWORD)

                || (player instanceof Mage
                && weapon.getType() == WeaponType.STAFF)

                || (player instanceof Archer
                && weapon.getType() == WeaponType.BOW);
    }

    /**
     * Creates a separate copy of the purchased item.
     */
    private Item copyItem(Item item) {

        if (item instanceof Weapon) {

            Weapon weapon = (Weapon) item;

            return new Weapon(
                    weapon.getName(),
                    weapon.getDescription(),
                    weapon.getType(),
                    weapon.getRarity()
            );
        }

        if (item instanceof Armor) {

            Armor armor = (Armor) item;

            return new Armor(
                    armor.getName(),
                    armor.getDescription(),
                    armor.getRarity()
            );
        }

        Potion potion = (Potion) item;

        return new Potion(
                potion.getName(),
                potion.getDescription(),
                potion.getType(),
                potion.getRestoreAmount()
        );
    }
}
