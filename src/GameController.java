
/**
 * Coordinates game rules so the Swing interface
 * does not directly manage game economy logic.
 */
public class GameController {

    private Character player;
    private Exploration exploration;

    private final Shop shop = new Shop();

    private GameState state = GameState.ACTIVE;

    public GameController(Character player) {
        startNewCharacter(player);
    }

    public Character getPlayer() {
        return player;
    }

    public Exploration getExploration() {
        return exploration;
    }

    public Shop getShop() {
        return shop;
    }

    public GameState getState() {
        return state;
    }

    /**
     * Starts a new character and resets the game state.
     */
    public void startNewCharacter(Character newPlayer) {

        if (newPlayer == null) {
            throw new IllegalArgumentException(
                    "Character cannot be null."
            );
        }

        player = newPlayer;

        new Game(player, null).giveStartingItems();

        exploration = new Exploration(player, null);

        // A new character receives fresh exclusive shop stock.
        shop.refreshRotatingStock();

        state = GameState.ACTIVE;
    }

    /**
     * Checks whether the player can continue playing.
     */
    public boolean canContinue() {
        return state == GameState.ACTIVE
                && player.getHealth() > 0;
    }

    /**
     * Checks whether the character has been defeated.
     */
    public void checkForDefeat() {

        if (player != null && player.getHealth() <= 0) {
            state = GameState.GAME_OVER;
        }
    }

    /**
     * Sells unequipped weapons or armor.
     * Potions cannot be sold.
     */
    public boolean sell(Item item) {

        if (!canContinue()
                || (!(item instanceof Weapon)
                && !(item instanceof Armor))) {

            return false;
        }
        
        Inventory inventory = player.getInventory();
        boolean remove = false;

        if (item instanceof Weapon) {
            remove = inventory.removeWeapon(
                    inventory.getWeapons().indexOf(item)
            );
        } 
        
        else if (item instanceof Armor) {
            remove = inventory.removeArmor(
                    inventory.getArmor().indexOf(item)
            );
        }


        if (!remove) {
            return false;
        }

        player.addGold(Shop.getSellValue(item));
        return true;
    }

    /**
     * Attempts to purchase an item from the shop.
     */
    public boolean buy(Item item) {
        return canContinue() && shop.purchase(item, player);
    }

    /**
     * Records an exploration after its event or combat is resolved.
     *
     * @return true if the shop's exclusive stock refreshed
     */
    public boolean recordExploration() {
        return canContinue() && shop.recordExploration();
    }

    /**
     * Awards gold for discovering a treasure chest.
     */
    public int awardTreasureGold() {

        if (!canContinue()) {
            return 0;
        }

        int amount = 10 + (player.getLevel() * 5);

        player.addGold(amount);

        return amount;
    }

    /**
     * Adds an item to the player's inventory.
     *
     * @return gold earned if the item was a duplicate
     */
    public int addLoot(Item item) {

        if (!canContinue() || item == null) {
            return 0;
        }

        return new LootGenerator().addToInventory(item, player);
    }
}
