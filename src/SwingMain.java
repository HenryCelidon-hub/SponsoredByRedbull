
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Swing front end for the existing turn-based adventure game.
 * Run this class to launch the graphical version.
 */
public class SwingMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new GameFrame().setVisible(true)
        );
    }
}

class GameFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private Character player;
    private Exploration exploration;
    private GameController controller;
    private Combat combat;
    private Enemy currentEnemy;

    private JLabel statsLabel = new JLabel();
    private JTextArea logArea = new JTextArea();
    private JLabel enemyLabel = new JLabel();

    private JButton attackButton;
    private JButton specialButton;
    private JButton potionButton;
    private JButton restButton;
    private JButton fleeButton;

    // Shop screen components.
    private JLabel shopGoldLabel;
    private JLabel shopCountdownLabel;

    private JPanel permanentStockPanel;
    private JPanel rotatingStockPanel;

    private final Color background = new Color(25, 29, 39);
    private final Color panel = new Color(39, 45, 59);
    private final Color accent = new Color(198, 158, 91);
    private final Color foreground = new Color(238, 232, 218);

    GameFrame() {

        setTitle("Turn-Based Adventure");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(950, 650);

        setMinimumSize(new Dimension(780, 540));

        setLocationRelativeTo(null);

        root.setBackground(background);

        root.add(createCreationPanel(), "create");
        root.add(createMainPanel(), "main");
        root.add(createCombatPanel(), "combat");
        root.add(createShopPanel(), "shop");

        setContentPane(root);

        cards.show(root, "create");
    }

    /**
     * Creates the standard background panel.
     */
    private JPanel basePanel() {

        JPanel p = new JPanel(new BorderLayout(14, 14));

        p.setBackground(background);

        p.setBorder(new EmptyBorder(22, 26, 22, 26));

        return p;
    }

    /**
     * Creates a heading label.
     */
    private JLabel heading(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setForeground(accent);

        label.setFont(new Font("Serif", Font.BOLD, 30));

        return label;
    }

    /**
     * Creates a consistently styled button.
     */
    private JButton button(String text) {

        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif", Font.BOLD, 15));

        b.setFocusPainted(false);

        b.setBackground(new Color(72, 82, 101));

        b.setForeground(foreground);

        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent),
                new EmptyBorder(10, 14, 10, 14)
        ));

        return b;
    }

    // =========================================================
    // CHARACTER CREATION
    // =========================================================

    private JPanel createCreationPanel() {

        JPanel p = basePanel();

        p.add(
                heading("THE ADVENTURE BEGINS"),
                BorderLayout.NORTH
        );

        JPanel form = new JPanel(new GridLayout(0, 1, 10, 10));

        form.setBackground(panel);

        form.setBorder(new EmptyBorder(28, 80, 28, 80));

        JLabel nameLabel = new JLabel("Character name");

        nameLabel.setForeground(foreground);

        JTextField nameField = new JTextField();

        JComboBox<String> classBox = new JComboBox<>(
                new String[]{"Warrior", "Mage", "Archer"}
        );

        JLabel description = new JLabel(
                "Warrior: durable melee fighter | "
                + "Mage: mana and magic | "
                + "Archer: agile ranged fighter"
        );

        description.setForeground(foreground);

        form.add(nameLabel);
        form.add(nameField);

        JLabel classLabel = new JLabel("Choose your class");

        classLabel.setForeground(foreground);

        form.add(classLabel);
        form.add(classBox);
        form.add(description);

        JButton create = button("Create Character");

        create.addActionListener(e -> {

            String name = nameField.getText().trim();

            if (name.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a character name."
                );

                return;
            }

            switch (classBox.getSelectedIndex()) {

                case 0:
                    player = new Warrior(name);
                    break;

                case 1:
                    player = new Mage(name);
                    break;

                default:
                    player = new Archer(name);
                    break;
            }

            controller = new GameController(player);

            exploration = controller.getExploration();

            refreshStats();

            cards.show(root, "main");
        });

        form.add(create);

        p.add(form, BorderLayout.CENTER);

        return p;
    }

    // =========================================================
    // MAIN CAMP SCREEN
    // =========================================================

    private JPanel createMainPanel() {

        JPanel p = basePanel();

        p.add(
                heading("ADVENTURER'S CAMP"),
                BorderLayout.NORTH
        );

        JPanel center = new JPanel(new BorderLayout(12, 12));

        center.setBackground(background);

        statsLabel.setForeground(foreground);

        statsLabel.setFont(
                new Font("Monospaced", Font.PLAIN, 16)
        );

        statsLabel.setBorder(
                new EmptyBorder(18, 18, 18, 18)
        );

        statsLabel.setOpaque(true);

        statsLabel.setBackground(panel);

        center.add(statsLabel, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new GridLayout(0, 2, 12, 12)
        );

        actions.setBackground(background);

        JButton explore = button("Explore");
        JButton inventory = button("Inventory");
        JButton allocate = button("Allocate Attributes");
        JButton shopButton = button("Shop");
        JButton refresh = button("Refresh Character");
        JButton exit = button("Exit Game");

        explore.addActionListener(e -> chooseBiome());

        inventory.addActionListener(e -> showInventory());

        allocate.addActionListener(e -> allocateAttributes());

        shopButton.addActionListener(e -> showShop());

        refresh.addActionListener(e -> refreshStats());

        exit.addActionListener(e -> dispose());

        actions.add(explore);
        actions.add(inventory);
        actions.add(allocate);
        actions.add(shopButton);
        actions.add(refresh);
        actions.add(exit);

        center.add(actions, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);

        return p;
    }

    /**
     * Updates the character information displayed at camp.
     */
    private void refreshStats() {

        if (player == null) {
            return;
        }

        String text =
                "<html><div style='font-family:monospace;color:#eee8da'>"
                + "<h2 style='color:#c69e5b'>"
                + player.getName()
                + " — "
                + player.getClass().getSimpleName()
                + "</h2>"
                + "Level: " + player.getLevel() + "<br>"
                + "Gold: " + player.getGold() + "<br>"
                + "Experience: " + player.getExperience()
                + "/" + (player.getLevel() * 100) + "<br>"
                + "Health: " + player.getHealth()
                + "/" + player.getMaxHealth() + "<br>"
                + "Stamina: " + player.getStamina()
                + "/" + player.getMaxStamina() + "<br>"
                + "Stamina regeneration: "
                + player.getStaminaRegen() + "<br>"
                + "Strength: " + player.getStrength() + "<br>"
                + "Agility: " + player.getAgility() + "<br>"
                + "Attribute points: "
                + player.getAttributePoints() + "<br>"
                + (player instanceof Mage
                    ? "Mana: " + ((Mage) player).getMana()
                    + "/" + ((Mage) player).getMaxMana() + "<br>"
                    : "")
                + "Weapon: "
                + (player.getInventory().getEquippedWeapon() == null
                    ? "None"
                    : player.getInventory().getEquippedWeapon().getName())
                + "<br>"
                + "Armor: "
                + (player.getInventory().getEquippedArmor() == null
                    ? "None"
                    : player.getInventory().getEquippedArmor().getName())
                + "</div></html>";

        statsLabel.setText(text);
    }

    // =========================================================
    // ATTRIBUTE ALLOCATION
    // =========================================================

    private void allocateAttributes() {

        if (player.getAttributePoints() <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "You have no attribute points available."
            );

            return;
        }

        String[] choices = {
                "Strength",
                "Agility",
                "Cancel"
        };

        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Available points: "
                        + player.getAttributePoints()
                        + "\nChoose an attribute to increase:",
                "Allocate Attribute Points",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if ("Strength".equals(choice)) {
            player.allocateStrength(1);
        } else if ("Agility".equals(choice)) {
            player.allocateAgility(1);
        }

        refreshStats();
    }

    // =========================================================
    // EXPLORATION
    // =========================================================

    private void chooseBiome() {

        if (controller == null || !controller.canContinue()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your character has been defeated."
            );

            return;
        }

        String[] choices = {
                "Forest",
                "Desert",
                "Coast",
                "Cancel"
        };

        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Choose where to explore:",
                "Exploration",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if (choice == null || "Cancel".equals(choice)) {
            return;
        }

        Biome biome = Biome.valueOf(choice.toUpperCase());

        ExplorationEvent event = exploration.exploreForGui(biome);

        if (event.getType() == ExplorationEvent.Type.ENCOUNTER) {

            // Combat must finish before this exploration is counted.
            startCombat(event.getEnemy(), event.getMessage());

        } else if (event.getType() == ExplorationEvent.Type.TREASURE) {

            int goldFound = controller.awardTreasureGold();

            JOptionPane.showMessageDialog(
                    this,
                    "You found " + goldFound + " gold in the chest!"
            );

            handleChest(event.getItems());

            recordCompletedExploration();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    event.getMessage()
            );

            recordCompletedExploration();
        }

        refreshStats();
    }

    /**
     * Handles the items found inside a treasure chest.
     */
    private void handleChest(Item[] items) {

        if (items.length == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "You discovered a treasure chest, but it was empty."
            );

        } else if (items.length == 1) {

            int duplicateGold = controller.addLoot(items[0]);

            JOptionPane.showMessageDialog(
                    this,
                    duplicateGold > 0
                            ? "Duplicate converted into "
                            + duplicateGold + " gold."
                            : "You found: " + describeItem(items[0])
            );

        } else {

            String[] options = {
                    describeItem(items[0]),
                    describeItem(items[1]),
                    "Leave both"
            };

            int selected = JOptionPane.showOptionDialog(
                    this,
                    "The chest contains two items. Choose one:",
                    "Treasure Chest",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (selected == 0 || selected == 1) {

                int duplicateGold = controller.addLoot(items[selected]);

                JOptionPane.showMessageDialog(
                        this,
                        duplicateGold > 0
                                ? "Duplicate converted into "
                                + duplicateGold + " gold."
                                : "Added to inventory: "
                                + options[selected]
                );
            }
        }
    }

    /**
     * Creates a readable description of an item.
     */
    private String describeItem(Item item) {

        if (item instanceof Weapon) {

            Weapon weapon = (Weapon) item;

            return weapon.getRarity()
                    + " "
                    + weapon.getName()
                    + " (+"
                    + weapon.getDamageBonus()
                    + " damage)";
        }

        if (item instanceof Armor) {

            Armor armor = (Armor) item;

            return armor.getRarity()
                    + " "
                    + armor.getName()
                    + " (+"
                    + armor.getDefenseBonus()
                    + " defense)";
        }

        Potion potion = (Potion) item;

        return potion.getName()
                + " (+"
                + potion.getRestoreAmount()
                + " "
                + potion.getType()
                + ")";
    }

    /**
     * Records one exploration after its event has been resolved.
     */
    private void recordCompletedExploration() {

        if (controller.recordExploration()) {

            JOptionPane.showMessageDialog(
                    this,
                    "The exclusive shop stock has refreshed with new items!"
            );
        }

        refreshShopDisplay();
    }

    // =========================================================
    // COMBAT SCREEN
    // =========================================================

    private JPanel createCombatPanel() {

        JPanel p = basePanel();

        p.add(heading("COMBAT"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));

        center.setBackground(background);

        enemyLabel.setForeground(foreground);

        enemyLabel.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        center.add(enemyLabel, BorderLayout.NORTH);

        logArea.setEditable(false);

        logArea.setLineWrap(true);

        logArea.setWrapStyleWord(true);

        logArea.setFont(
                new Font("Monospaced", Font.PLAIN, 14)
        );

        logArea.setBackground(panel);

        logArea.setForeground(foreground);

        center.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new GridLayout(2, 3, 8, 8)
        );

        actions.setBackground(background);

        attackButton = button("Attack (10 SP)");
        specialButton = button("Special Ability");
        potionButton = button("Use Potion");
        restButton = button("Rest (+25 SP)");
        fleeButton = button("Flee (20 SP)");

        JButton back = button("Return to Camp");

        attackButton.addActionListener(
                e -> combatAction("ATTACK")
        );

        specialButton.addActionListener(
                e -> combatAction("SPECIAL")
        );

        potionButton.addActionListener(
                e -> chooseCombatPotion()
        );

        restButton.addActionListener(
                e -> combatAction("REST")
        );

        fleeButton.addActionListener(
                e -> combatAction("FLEE")
        );

        back.addActionListener(e -> {
            refreshStats();
            cards.show(root, "main");
        });

        actions.add(attackButton);
        actions.add(specialButton);
        actions.add(potionButton);
        actions.add(restButton);
        actions.add(fleeButton);
        actions.add(back);

        center.add(actions, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);

        return p;
    }

    /**
     * Begins a new combat encounter.
     */
    private void startCombat(Enemy enemy, String message) {

        currentEnemy = enemy;

        combat = new Combat(player, enemy);

        logArea.setText(message + "\n");

        updateCombatDisplay();

        setCombatButtons(true);

        cards.show(root, "combat");
    }

    /**
     * Updates the enemy and player information during combat.
     */
    private void updateCombatDisplay() {

        if (currentEnemy == null) {
            return;
        }

        enemyLabel.setText(
                "<html><div style='color:#eee8da'>"
                + "Level " + currentEnemy.getLevel()
                + " " + currentEnemy.getName()
                + " — HP "
                + currentEnemy.getHealth()
                + "/" + currentEnemy.getMaxHealth()
                + "<br>Player: HP "
                + player.getHealth()
                + "/" + player.getMaxHealth()
                + " | SP "
                + player.getStamina()
                + "/" + player.getMaxStamina()
                + (player instanceof Mage
                    ? " | MP "
                    + ((Mage) player).getMana()
                    + "/" + ((Mage) player).getMaxMana()
                    : "")
                + "</div></html>"
        );

        specialButton.setText(
                "Special ("
                + (player instanceof Mage ? 20 : 25)
                + " SP)"
        );
    }

    private void setCombatButtons(boolean enabled) {

        attackButton.setEnabled(enabled);
        specialButton.setEnabled(enabled);
        potionButton.setEnabled(enabled);
        restButton.setEnabled(enabled);
        fleeButton.setEnabled(enabled);
    }

    /**
     * Performs a combat action.
     */
    private void combatAction(String action) {

        String result = combat.performAction(action, -1);

        logArea.append("\n" + result + "\n");

        updateCombatDisplay();

        if (combat.getResult() != null) {
            finishCombat();
        }
    }

    /**
     * Lets the player select a potion during combat.
     */
    private void chooseCombatPotion() {

        java.util.List<Potion> potions =
                player.getInventory().getPotions();

        if (potions.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "You have no potions."
            );

            return;
        }

        String[] options = new String[potions.size()];

        for (int i = 0; i < potions.size(); i++) {

            options[i] = (i + 1)
                    + ". "
                    + describeItem(potions.get(i));
        }

        int selected = JOptionPane.showOptionDialog(
                this,
                "Choose a potion:",
                "Potions",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (selected >= 0) {
            combatActionPotion(selected);
        }
    }

    private void combatActionPotion(int index) {

        String result = combat.performAction("POTION", index);

        logArea.append("\n" + result + "\n");

        updateCombatDisplay();

        if (combat.getResult() != null) {
            finishCombat();
        }
    }

    /**
     * Handles the result of combat.
     */
    private void finishCombat() {

        setCombatButtons(false);

        if (combat.getResult() == CombatResult.VICTORY) {

            Item drop = exploration.generateEnemyDrop(currentEnemy);

            if (drop != null) {

                int duplicateGold = controller.addLoot(drop);

                logArea.append(
                        duplicateGold > 0
                                ? "\nDuplicate enemy drop converted into "
                                + duplicateGold + " gold."
                                : "\nEnemy dropped: " + describeItem(drop)
                );

            } else {

                logArea.append("\nThe enemy dropped no items.");
            }

        } else if (combat.getResult() == CombatResult.FLED) {

            logArea.append("\nYou escaped without receiving rewards.");
        }

        // Victory and escape both complete the exploration.
        if (combat.getResult() == CombatResult.VICTORY
                || combat.getResult() == CombatResult.FLED) {

            recordCompletedExploration();
        }

        updateCombatDisplay();

        refreshStats();

        if (combat.getResult() == CombatResult.DEFEAT) {

            controller.checkForDefeat();

            showGameOver();

        } else if (combat.getResult() == CombatResult.VICTORY
                || combat.getResult() == CombatResult.FLED) {

            cards.show(root, "main");
        }
    }

    // =========================================================
    // INVENTORY
    // =========================================================

    private void showInventory() {

        Inventory inv = player.getInventory();

        StringBuilder text = new StringBuilder();

        text.append("Equipped weapon: ")
                .append(inv.getEquippedWeapon() == null
                        ? "None"
                        : describeItem(inv.getEquippedWeapon()))
                .append("\n");

        text.append("Equipped armor: ")
                .append(inv.getEquippedArmor() == null
                        ? "None"
                        : describeItem(inv.getEquippedArmor()))
                .append("\n\nWEAPONS\n");

        for (int i = 0; i < inv.getWeapons().size(); i++) {

            text.append(i + 1)
                    .append(". ")
                    .append(describeItem(inv.getWeapons().get(i)))
                    .append("\n");
        }

        text.append("\nARMOR\n");

        for (int i = 0; i < inv.getArmor().size(); i++) {

            text.append(i + 1)
                    .append(". ")
                    .append(describeItem(inv.getArmor().get(i)))
                    .append("\n");
        }

        text.append("\nPOTIONS\n");

        for (int i = 0; i < inv.getPotions().size(); i++) {

            text.append(i + 1)
                    .append(". ")
                    .append(describeItem(inv.getPotions().get(i)))
                    .append("\n");
        }

        Object[] options = {
                "Equip Weapon",
                "Equip Armor",
                "Use Potion",
                "Sell Item",
                "Close"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                new JScrollPane(
                        new JTextArea(text.toString(), 18, 48)
                ),
                "Inventory",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[3]
        );

        if (choice == 0) {
            equipWeapon();

        } else if (choice == 1) {
            equipArmor();

        } else if (choice == 2) {
            usePotionFromInventory();

        } else if (choice == 3) {
            sellInventoryItem();
        }

        refreshStats();
    }

    /**
     * Sells unequipped weapons or armor.
     * Potions cannot be sold.
     */
    private void sellInventoryItem() {

        Inventory inv = player.getInventory();

        java.util.List<Item> sellable =
                new java.util.ArrayList<>();

        for (Weapon weapon : inv.getWeapons()) {

            if (weapon != inv.getEquippedWeapon()) {
                sellable.add(weapon);
            }
        }

        for (Armor armor : inv.getArmor()) {

            if (armor != inv.getEquippedArmor()) {
                sellable.add(armor);
            }
        }

        if (sellable.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No unequipped weapons or armor available to sell."
            );

            return;
        }

        String[] choices = new String[sellable.size()];

        for (int i = 0; i < sellable.size(); i++) {

            choices[i] = describeItem(sellable.get(i))
                    + " — "
                    + Shop.getSellValue(sellable.get(i))
                    + " gold";
        }

        int selected = JOptionPane.showOptionDialog(
                this,
                "Choose an item to sell:",
                "Sell Item",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if (selected >= 0) {

            Item selectedItem = sellable.get(selected);

            int goldEarned = Shop.getSellValue(selectedItem);

            if (controller.sell(selectedItem)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Item sold for " + goldEarned + " gold."
                );
            }
        }
    }

    private void equipWeapon() {

        java.util.List<Weapon> list =
                player.getInventory().getWeapons();

        if (list.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No weapons available."
            );

            return;
        }

        String[] options = new String[list.size()];

        for (int i = 0; i < list.size(); i++) {
            options[i] = describeItem(list.get(i));
        }

        int index = JOptionPane.showOptionDialog(
                this,
                "Choose a weapon:",
                "Equip Weapon",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (index >= 0
                && !player.getInventory().equipWeapon(index, player)) {

            JOptionPane.showMessageDialog(
                    this,
                    "That weapon is incompatible with your class."
            );
        }
    }

    private void equipArmor() {

        java.util.List<Armor> list =
                player.getInventory().getArmor();

        if (list.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No armor available."
            );

            return;
        }

        String[] options = new String[list.size()];

        for (int i = 0; i < list.size(); i++) {
            options[i] = describeItem(list.get(i));
        }

        int index = JOptionPane.showOptionDialog(
                this,
                "Choose armor:",
                "Equip Armor",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (index >= 0) {
            player.getInventory().equipArmor(index);
        }
    }

    private void usePotionFromInventory() {

        java.util.List<Potion> list =
                player.getInventory().getPotions();

        if (list.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No potions available."
            );

            return;
        }

        String[] options = new String[list.size()];

        for (int i = 0; i < list.size(); i++) {
            options[i] = describeItem(list.get(i));
        }

        int index = JOptionPane.showOptionDialog(
                this,
                "Choose a potion:",
                "Use Potion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (index >= 0
                && !player.getInventory().usePotion(index, player)) {

            JOptionPane.showMessageDialog(
                    this,
                    "That potion cannot be used right now."
            );
        }
    }

    // =========================================================
    // SHOP SCREEN
    // =========================================================

    /**
     * Opens the shop screen.
     */
    private void showShop() {

        refreshShopDisplay();

        cards.show(root, "shop");
    }

    /**
     * Creates the dedicated shop screen.
     */
    private JPanel createShopPanel() {

        JPanel p = basePanel();

        p.add(
                heading("ADVENTURER'S SHOP"),
                BorderLayout.NORTH
        );

        // Gold and exploration countdown.
        JPanel information = new JPanel(
                new GridLayout(2, 1, 4, 4)
        );

        information.setBackground(panel);

        information.setBorder(
                new EmptyBorder(12, 16, 12, 16)
        );

        shopGoldLabel = new JLabel("Gold: 0");

        shopGoldLabel.setForeground(foreground);

        shopGoldLabel.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        shopCountdownLabel = new JLabel(
                "Exclusive stock refreshes in 10 explorations."
        );

        shopCountdownLabel.setForeground(accent);

        shopCountdownLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        information.add(shopGoldLabel);
        information.add(shopCountdownLabel);

        // Permanent stock section.
        permanentStockPanel = new JPanel();

        permanentStockPanel.setLayout(
                new BoxLayout(
                        permanentStockPanel,
                        BoxLayout.Y_AXIS
                )
        );

        permanentStockPanel.setBackground(background);

        // Rotating stock section.
        rotatingStockPanel = new JPanel();

        rotatingStockPanel.setLayout(
                new BoxLayout(
                        rotatingStockPanel,
                        BoxLayout.Y_AXIS
                )
        );

        rotatingStockPanel.setBackground(background);

        // Both stock sections are placed inside a scrollable panel.
        JPanel stockContent = new JPanel();

        stockContent.setLayout(
                new BoxLayout(
                        stockContent,
                        BoxLayout.Y_AXIS
                )
        );

        stockContent.setBackground(background);

        stockContent.add(
                createStockSection(
                        "PERMANENT STOCK",
                        permanentStockPanel
                )
        );

        stockContent.add(Box.createVerticalStrut(16));

        stockContent.add(
                createStockSection(
                        "EXCLUSIVE STOCK",
                        rotatingStockPanel
                )
        );

        JScrollPane scroll = new JScrollPane(stockContent);

        scroll.setBorder(
                BorderFactory.createLineBorder(accent)
        );

        scroll.getViewport().setBackground(background);

        JPanel center = new JPanel(
                new BorderLayout(10, 10)
        );

        center.setBackground(background);

        center.add(information, BorderLayout.NORTH);

        center.add(scroll, BorderLayout.CENTER);

        JButton back = button("Return to Camp");

        back.addActionListener(e -> {

            refreshStats();

            cards.show(root, "main");
        });

        p.add(center, BorderLayout.CENTER);

        p.add(back, BorderLayout.SOUTH);

        return p;
    }

    /**
     * Creates a labeled section of the shop.
     */
    private JPanel createStockSection(
            String title,
            JPanel itemsPanel
    ) {

        JPanel section = new JPanel(
                new BorderLayout(8, 8)
        );

        section.setBackground(background);

        section.setBorder(
                new EmptyBorder(12, 8, 12, 8)
        );

        JLabel sectionTitle = new JLabel(title);

        sectionTitle.setForeground(accent);

        sectionTitle.setFont(
                new Font("SansSerif", Font.BOLD, 18)
        );

        section.add(sectionTitle, BorderLayout.NORTH);

        section.add(itemsPanel, BorderLayout.CENTER);

        return section;
    }

    /**
     * Creates an individual shop item panel with a purchase button.
     */
    private JPanel createShopItemPanel(Item item) {

        JPanel itemPanel = new JPanel(
                new BorderLayout(12, 6)
        );

        itemPanel.setBackground(panel);

        itemPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(85, 94, 111)
                        ),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        itemPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 110)
        );

        JPanel details = new JPanel(
                new GridLayout(0, 1, 2, 2)
        );

        details.setBackground(panel);

        JLabel name = new JLabel(describeItem(item));

        name.setForeground(foreground);

        name.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        JLabel description = new JLabel(
                item.getDescription()
        );

        description.setForeground(foreground);

        description.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        JLabel price = new JLabel(
                "Price: "
                + controller.getShop().getPrice(item)
                + " gold"
        );

        price.setForeground(accent);

        price.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        details.add(name);
        details.add(description);
        details.add(price);

        JButton buy = button("Buy");

        buy.addActionListener(e -> {

            if (controller.buy(item)) {

                JOptionPane.showMessageDialog(
                        this,
                        item.getName() + " purchased!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Purchase failed. You may not have enough gold, "
                        + "or you may already own this equipment."
                );
            }

            refreshStats();

            refreshShopDisplay();
        });

        itemPanel.add(details, BorderLayout.CENTER);

        itemPanel.add(buy, BorderLayout.EAST);

        return itemPanel;
    }

    /**
     * Checks whether an item is usable by the current character class.
     */
    private boolean isAvailableToCurrentClass(Item item) {

        if (item instanceof Weapon) {

            Weapon weapon = (Weapon) item;

            return (player instanceof Warrior
                    && weapon.getType() == WeaponType.SWORD)

                    || (player instanceof Mage
                    && weapon.getType() == WeaponType.STAFF)

                    || (player instanceof Archer
                    && weapon.getType() == WeaponType.BOW);
        }

        // Only Mages can purchase mana potions.
        return !(item instanceof Potion)
                || ((Potion) item).getType() != PotionType.MANA
                || player instanceof Mage;
    }

    /**
     * Rebuilds the stock sections and updates the gold/countdown labels.
     */
    private void refreshShopDisplay() {

        if (controller == null
                || permanentStockPanel == null
                || rotatingStockPanel == null) {

            return;
        }

        Shop shop = controller.getShop();

        shopGoldLabel.setText(
                "Gold: " + player.getGold()
        );

        shopCountdownLabel.setText(
                "Exclusive stock refreshes in "
                + shop.getExplorationsUntilRefresh()
                + " completed explorations."
        );

        // Refresh permanent stock.
        permanentStockPanel.removeAll();

        for (Item item : shop.getPermanentStock()) {

            if (isAvailableToCurrentClass(item)) {

                permanentStockPanel.add(
                        createShopItemPanel(item)
                );

                permanentStockPanel.add(
                        Box.createVerticalStrut(8)
                );
            }
        }

        // Refresh exclusive stock.
        rotatingStockPanel.removeAll();

        for (Item item : shop.getRotatingStock()) {

            if (isAvailableToCurrentClass(item)) {

                rotatingStockPanel.add(
                        createShopItemPanel(item)
                );

                rotatingStockPanel.add(
                        Box.createVerticalStrut(8)
                );
            }
        }

        if (permanentStockPanel.getComponentCount() == 0) {

            permanentStockPanel.add(
                    createEmptyStockLabel(
                            "No permanent items available."
                    )
            );
        }

        if (rotatingStockPanel.getComponentCount() == 0) {

            rotatingStockPanel.add(
                    createEmptyStockLabel(
                            "No exclusive items available for your class."
                    )
            );
        }

        permanentStockPanel.revalidate();

        permanentStockPanel.repaint();

        rotatingStockPanel.revalidate();

        rotatingStockPanel.repaint();
    }

    /**
     * Creates a label for an empty stock section.
     */
    private JLabel createEmptyStockLabel(String message) {

        JLabel label = new JLabel(message);

        label.setForeground(foreground);

        return label;
    }

    // =========================================================
    // GAME OVER
    // =========================================================

    private void showGameOver() {

        Object[] options = {
                "Create New Character",
                "Quit"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                "GAME OVER\n"
                + player.getName()
                + " has fallen. This character cannot be revived.\n"
                + "Gold and inventory are lost if you start over.",
                "Game Over",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {

            JTextField name = new JTextField();

            JComboBox<String> type = new JComboBox<>(
                    new String[]{"Warrior", "Mage", "Archer"}
            );

            JPanel form = new JPanel(
                    new GridLayout(0, 1)
            );

            form.add(new JLabel("New character name:"));

            form.add(name);

            form.add(new JLabel("Choose class:"));

            form.add(type);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "New Adventure",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION
                    && !name.getText().trim().isEmpty()) {

                Character fresh;

                if (type.getSelectedIndex() == 0) {

                    fresh = new Warrior(name.getText().trim());

                } else if (type.getSelectedIndex() == 1) {

                    fresh = new Mage(name.getText().trim());

                } else {

                    fresh = new Archer(name.getText().trim());
                }

                controller.startNewCharacter(fresh);

                player = fresh;

                exploration = controller.getExploration();

                combat = null;

                currentEnemy = null;

                refreshStats();

                refreshShopDisplay();

                cards.show(root, "main");

            } else {

                showGameOver();
            }

        } else {

            dispose();
        }
    }
}
