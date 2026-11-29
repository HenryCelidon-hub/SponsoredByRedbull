
public class GameController {

    private Character player;
    private Shop shop;
    private GameState state;

    public GameController(Character player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }

        this.player = player;
        this.shop = new Shop(player);
        this.state = GameState.ACTIVE;
    }

    public Character getPlayer() {
        return player;
    }

    public Shop getShop() {
        return shop;
    }

    public GameState getState() {
        return state;
    }

    public boolean isGameOver() {
        return state == GameState.GAME_OVER;
    }

    /** Checks whether the character has died. */
    public void checkGameOver() {
        if (player.getHealth() <= 0) {
            state = GameState.GAME_OVER;
        }
    }

    /**
     * Sells an unequipped weapon or armor item from the inventory.
     * Potions cannot be sold.
     *
     * @param category "WEAPON" or "ARMOR"
     * @param index zero-based index in the selected inventory list
     * @return gold earned, or -1 if the sale cannot be completed
     */
    public int sellItem(String category, int index) {
        if (isGameOver() || category == null) {
            return -1;
        }

        Inventory inventory = player.getInventory();
        Item item;
        boolean removed;

        switch (category.trim().toUpperCase()) {
            case "WEAPON":
                if (index < 0 || index >= inventory.getWeapons().size()) {
                    return -1;
                }
                item = inventory.getWeapons().get(index);
                removed = inventory.removeWeapon(index);
                break;

            case "ARMOR":
                if (index < 0 || index >= inventory.getArmor().size()) {
                    return -1;
                }
                item = inventory.getArmor().get(index);
                removed = inventory.removeArmor(index);
                break;

            default:
                return -1;
        }

        // Inventory prevents the currently equipped item from being sold.
        if (!removed) {
            return -1;
        }

        int gold = new LootGenerator().getSellValue(item);
        player.addGold(gold);
        return gold;
    }

    /** Attempts to purchase an item from the current shop stock. */
    public boolean buyItem(Item item) {
        if (isGameOver()) {
            return false;
        }
        return shop.purchase(item);
    }

    /**
     * Records one completed exploration and lets the shop rotate its stock
     * after the configured number of explorations.
     *
     * @return true if the shop's exclusive stock was refreshed
     */
    public boolean recordExploration() {
        if (isGameOver()) {
            return false;
        }
        return shop.recordExploration();
    }

    /** Starts a completely new character after Game Over. */
    public void createNewCharacter(Character newPlayer) {
        if (newPlayer == null) {
            throw new IllegalArgumentException("New character cannot be null.");
        }

        player = newPlayer;
        shop = new Shop(newPlayer);
        state = GameState.ACTIVE;
    }
}
