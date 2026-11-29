public class GameController {

    private Character player;
    private final Shop shop;
    private GameState state;

    public GameController(Character player) {
        this.player = player;
        this.shop = new Shop();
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

    /**
     * Checks whether the character has died.
     */
    public void checkGameOver() {
        if (player.getHealth() <= 0) {
            state = GameState.GAME_OVER;
        }
    }

    /**
     * Sells an item from the selected inventory category.
     *
     * category: "WEAPON", "ARMOR", or "POTION"
     * index: zero-based item index
     */
    public int sellItem(String category, int index) {

        if (isGameOver()) {
            return -1;
        }

        Inventory inventory = player.getInventory();
        Item item;
        boolean removed = false;

        switch (category) {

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

            case "POTION":
                if (index < 0 || index >= inventory.getPotions().size()) {
                    return -1;
                }

                item = inventory.getPotions().get(index);
                removed = inventory.removePotion(index);
                break;

            default:
                return -1;
        }

        if (!removed) {
            return -1;
        }

        LootGenerator lootGenerator = new LootGenerator();
        int gold = lootGenerator.getSellValue(item);

        player.addGold(gold);

        return gold;
    }

    public boolean buyItem(Item item) {
        if (isGameOver()) {
            return false;
        }

        return shop.purchase(item, player);
    }

    /**
     * Starts a completely new character after Game Over.
     */
    public void createNewCharacter(Character newPlayer) {

        if (newPlayer == null) {
            throw new IllegalArgumentException(
                    "New character cannot be null."
            );
        }

        player = newPlayer;
        state = GameState.ACTIVE;
    }
}