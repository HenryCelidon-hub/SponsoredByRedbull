import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Swing front end for the existing turn-based adventure game.
 * Run this class to launch the graphical version.
 */
public class SwingMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}

class GameFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private Character player;
    private GameController controller;
    private Exploration exploration;
    private Combat combat;
    private Enemy currentEnemy;
    private Shop shop;

    private JLabel statsLabel = new JLabel();
    private JTextArea logArea = new JTextArea();
    private JLabel enemyLabel = new JLabel();
    private JButton attackButton, specialButton, potionButton, restButton, fleeButton;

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
        setContentPane(root);
        cards.show(root, "create");
    }

    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(14, 14));
        p.setBackground(background);
        p.setBorder(new EmptyBorder(22, 26, 22, 26));
        return p;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(accent);
        label.setFont(new Font("Serif", Font.BOLD, 30));
        return label;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setBackground(new Color(72, 82, 101));
        b.setForeground(foreground);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent),
                new EmptyBorder(10, 14, 10, 14)));
        return b;
    }

    private JPanel createCreationPanel() {
        JPanel p = basePanel();
        p.add(heading("THE ADVENTURE BEGINS"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(0, 1, 10, 10));
        form.setBackground(panel);
        form.setBorder(new EmptyBorder(28, 80, 28, 80));

        JLabel nameLabel = new JLabel("Character name");
        nameLabel.setForeground(foreground);
        JTextField nameField = new JTextField();
        JComboBox<String> classBox = new JComboBox<>(new String[]{"Warrior", "Mage", "Archer"});
        JLabel description = new JLabel("Warrior: durable melee fighter | Mage: mana and magic | Archer: agile ranged fighter");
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
                JOptionPane.showMessageDialog(this, "Please enter a character name.");
                return;
            }
            switch (classBox.getSelectedIndex()) {
                case 0: player = new Warrior(name); break;
                case 1: player = new Mage(name); break;
                default: player = new Archer(name);
            }

            controller = new GameController(player);
            shop = new Shop(player);

            new Game(player, null).giveStartingItems();
            exploration = new Exploration(player, null);
            refreshStats();
            cards.show(root, "main");
        });
        form.add(create);
        p.add(form, BorderLayout.CENTER);
        return p;
    }

    private JPanel createMainPanel() {
        JPanel p = basePanel();
        p.add(heading("ADVENTURER'S CAMP"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setBackground(background);
        statsLabel.setForeground(foreground);
        statsLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));
        statsLabel.setBorder(new EmptyBorder(18, 18, 18, 18));
        statsLabel.setOpaque(true);
        statsLabel.setBackground(panel);
        center.add(statsLabel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(0, 2, 12, 12));
        actions.setBackground(background);
        JButton explore = button("Explore");
        JButton inventory = button("Inventory");
        JButton allocate = button("Allocate Attributes");
        JButton refresh = button("Refresh Character");
        JButton exit = button("Exit Game");
        explore.addActionListener(e -> chooseBiome());
        inventory.addActionListener(e -> showInventory());
        allocate.addActionListener(e -> allocateAttributes());
        refresh.addActionListener(e -> refreshStats());
        exit.addActionListener(e -> dispose());
        actions.add(explore);
        actions.add(inventory);
        actions.add(allocate);
        actions.add(refresh);
        actions.add(exit);
        center.add(actions, BorderLayout.SOUTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private void refreshStats() {
        if (player == null) return;
        String text = "<html><div style='font-family:monospace;color:#eee8da'>"
                + "<h2 style='color:#c69e5b'>" + player.getName() + " — "
                + player.getClass().getSimpleName() + "</h2>"
                + "Level: " + player.getLevel() + "<br>"
                + "Experience: " + player.getExperience() + "/" + (player.getLevel() * 100) + "<br>"
                + "Gold: " + player.getGold() + "<br>"
                + "Health: " + player.getHealth() + "/" + player.getMaxHealth() + "<br>"
                + "Stamina: " + player.getStamina() + "/" + player.getMaxStamina() + "<br>"
                + "Stamina regeneration: " + player.getStaminaRegen() + "<br>"
                + "Strength: " + player.getStrength() + "<br>"
                + "Agility: " + player.getAgility() + "<br>"
                + "Attribute points: " + player.getAttributePoints() + "<br>"
                + (player instanceof Mage ? "Mana: " + ((Mage)player).getMana()
                    + "/" + ((Mage)player).getMaxMana() + "<br>" : "")
                + "Weapon: " + (player.getInventory().getEquippedWeapon() == null ? "None"
                    : player.getInventory().getEquippedWeapon().getName()) + "<br>"
                + "Armor: " + (player.getInventory().getEquippedArmor() == null ? "None"
                    : player.getInventory().getEquippedArmor().getName())
                + "</div></html>";
        statsLabel.setText(text);
    }

    private void allocateAttributes() {
        if (player.getAttributePoints() <= 0) {
            JOptionPane.showMessageDialog(this, "You have no attribute points available.");
            return;
        }
        String[] choices = {"Strength", "Agility", "Cancel"};
        String choice = (String) JOptionPane.showInputDialog(this,
                "Available points: " + player.getAttributePoints() + "\nChoose an attribute to increase:",
                "Allocate Attribute Points", JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if ("Strength".equals(choice)) player.allocateStrength(1);
        else if ("Agility".equals(choice)) player.allocateAgility(1);
        refreshStats();
    }

    private void chooseBiome() {
        if (player.getHealth() <= 0) {
            JOptionPane.showMessageDialog(this, "Your character has been defeated.");
            return;
        }
        String[] choices = {"Forest", "Desert", "Coast", "Cancel"};
        String choice = (String) JOptionPane.showInputDialog(this, "Choose where to explore:",
                "Exploration", JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (choice == null || "Cancel".equals(choice)) return;
        Biome biome = Biome.valueOf(choice.toUpperCase());
        ExplorationEvent event = exploration.exploreForGui(biome);

        if(shop.recordExploration()){
            JOptionPane.showMessageDialog(this, "The shop has refreshed its stock!");
        }

        if (event.getType() == ExplorationEvent.Type.ENCOUNTER) {
            startCombat(event.getEnemy(), event.getMessage());
        } else if (event.getType() == ExplorationEvent.Type.TREASURE) {
            handleChest(event.getItems(), event.getMessage());
        } else {
            JOptionPane.showMessageDialog(this, event.getMessage());
        }
        refreshStats();
    }

    private void handleChest(Item[] items, String message) {
        JOptionPane.showMessageDialog(this, message);
        if (items.length == 0) {
            JOptionPane.showMessageDialog(this, "The chest contained no items.");
        } 
        else if (items.length == 1) {
            int goldEarned = exploration.awardChestItem(items[0]);
            
            if(goldEarned > 0) {
                JOptionPane.showMessageDialog(this, "You already own this item!\n " + "It was converted into " + goldEarned + " gold!");
            } 
            
            else {
                JOptionPane.showMessageDialog(this, "You found: " + describeItem(items[0]));
            }
        } 
        else {
            String[] options = {describeItem(items[0]), describeItem(items[1]), "Leave both"};
            int selected = JOptionPane.showOptionDialog(this,
                    "The chest contains two items. Choose one:",
                    "Treasure Chest", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
            if (selected == 0 || selected == 1) {
                int goldEarned = exploration.awardChestItem(items[selected]);
                
                if(goldEarned > 0) {
                    JOptionPane.showMessageDialog(this, "You already own this item!\n " + "It was converted into " + goldEarned + " gold!");
                } 
                
                else {
                    JOptionPane.showMessageDialog(this, "You found: " + describeItem(items[selected]) + "\n It's been added to your inventory.");
                }
            }
        }
    }

    private String describeItem(Item item) {
        if (item instanceof Weapon) {
            Weapon w = (Weapon)item;
            return w.getRarity() + " " + w.getName() + " (+" + w.getDamageBonus() + " damage)";
        }
        if (item instanceof Armor) {
            Armor a = (Armor)item;
            return a.getRarity() + " " + a.getName() + " (+" + a.getDefenseBonus() + " defense)";
        }
        Potion pot = (Potion)item;
        return pot.getName() + " (+" + pot.getRestoreAmount() + " " + pot.getType() + ")";
    }

    private JPanel createCombatPanel() {
        JPanel p = basePanel();
        p.add(heading("COMBAT"), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(background);
        enemyLabel.setForeground(foreground);
        enemyLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        center.add(enemyLabel, BorderLayout.NORTH);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        logArea.setBackground(panel);
        logArea.setForeground(foreground);
        center.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 3, 8, 8));
        actions.setBackground(background);
        attackButton = button("Attack (10 SP)");
        specialButton = button("Special Ability");
        potionButton = button("Use Potion");
        restButton = button("Rest (+25 SP)");
        fleeButton = button("Flee (20 SP)");
        JButton back = button("Return to Camp");
        attackButton.addActionListener(e -> combatAction("ATTACK"));
        specialButton.addActionListener(e -> combatAction("SPECIAL"));
        potionButton.addActionListener(e -> chooseCombatPotion());
        restButton.addActionListener(e -> combatAction("REST"));
        fleeButton.addActionListener(e -> combatAction("FLEE"));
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

    private void startCombat(Enemy enemy, String message) {
        currentEnemy = enemy;
        combat = new Combat(player, enemy);
        logArea.setText(message + "\n");
        updateCombatDisplay();
        setCombatButtons(true);
        cards.show(root, "combat");
    }

    private void updateCombatDisplay() {
        if (currentEnemy == null) return;
        enemyLabel.setText("<html><div style='color:#eee8da'>"
                + "Level " + currentEnemy.getLevel() + " " + currentEnemy.getName()
                + " — HP " + currentEnemy.getHealth() + "/" + currentEnemy.getMaxHealth()
                + "<br>Player: HP " + player.getHealth() + "/" + player.getMaxHealth()
                + " | SP " + player.getStamina() + "/" + player.getMaxStamina()
                + (player instanceof Mage ? " | MP " + ((Mage)player).getMana()
                    + "/" + ((Mage)player).getMaxMana() : "")
                + "</div></html>");
        specialButton.setText("Special (" + (player instanceof Mage ? 20 : 25) + " SP)");
    }

    private void setCombatButtons(boolean enabled) {
        attackButton.setEnabled(enabled);
        specialButton.setEnabled(enabled);
        potionButton.setEnabled(enabled);
        restButton.setEnabled(enabled);
        fleeButton.setEnabled(enabled);
    }

    private void combatAction(String action) {
        String result = combat.performAction(action, -1);
        logArea.append("\n" + result + "\n");
        updateCombatDisplay();
        if (combat.getResult() != null) finishCombat();
    }

    private void chooseCombatPotion() {
        java.util.List<Potion> potions = player.getInventory().getPotions();
        if (potions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You have no potions.");
            return;
        }
        String[] options = new String[potions.size()];
        for (int i = 0; i < potions.size(); i++)
            options[i] = (i + 1) + ". " + describeItem(potions.get(i));
        int selected = JOptionPane.showOptionDialog(this, "Choose a potion:",
                "Potions", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);
        if (selected >= 0) combatActionPotion(selected);
    }

    private void combatActionPotion(int index) {
        String result = combat.performAction("POTION", index);
        logArea.append("\n" + result + "\n");
        updateCombatDisplay();
        if (combat.getResult() != null) finishCombat();
    }

    private void finishCombat() {
        setCombatButtons(false);
        if (combat.getResult() == CombatResult.VICTORY) {
            Item drop = exploration.generateEnemyDrop(currentEnemy);
            if (drop != null) {
                int goldEarned = exploration.awardChestItem(drop);
                
                if(goldEarned > 0) {
                    logArea.append("\nDuplicate drop converted into " + goldEarned + " gold!");
                } 
                
                else {
                    logArea.append("\nThe enemy dropped: " + describeItem(drop) + "\nIt's been added to your inventory.");
                }
            } else logArea.append("\nThe enemy dropped no items.");
        } else if (combat.getResult() == CombatResult.FLED) {
            logArea.append("\nYou escaped without receiving rewards.");
        }
        updateCombatDisplay();
        refreshStats();
        if(player.getHealth() <= 0) {
            showGameOver();
        }
    }

    private void showInventory() {
        Inventory inv = player.getInventory();
        StringBuilder text = new StringBuilder();
        text.append("Equipped weapon: ").append(inv.getEquippedWeapon() == null
                ? "None" : describeItem(inv.getEquippedWeapon())).append("\n");
        text.append("Equipped armor: ").append(inv.getEquippedArmor() == null
                ? "None" : describeItem(inv.getEquippedArmor())).append("\n\nWEAPONS\n");
        for (int i = 0; i < inv.getWeapons().size(); i++)
            text.append(i + 1).append(". ").append(describeItem(inv.getWeapons().get(i))).append("\n");
        text.append("\nARMOR\n");
        for (int i = 0; i < inv.getArmor().size(); i++)
            text.append(i + 1).append(". ").append(describeItem(inv.getArmor().get(i))).append("\n");
        text.append("\nPOTIONS\n");
        for (int i = 0; i < inv.getPotions().size(); i++)
            text.append(i + 1).append(". ").append(describeItem(inv.getPotions().get(i))).append("\n");

        Object[] options = {"Equip Weapon", "Equip Armor", "Use Potion", "Close"};
        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(new JTextArea(text.toString(), 18, 48)),
                "Inventory", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[3]);
        if (choice == 0) equipWeapon();
        else if (choice == 1) equipArmor();
        else if (choice == 2) usePotionFromInventory();
        refreshStats();
    }

    private void equipWeapon() {
        java.util.List<Weapon> list = player.getInventory().getWeapons();
        if (list.isEmpty()) { JOptionPane.showMessageDialog(this, "No weapons available."); return; }
        String[] options = new String[list.size()];
        for (int i = 0; i < list.size(); i++) options[i] = describeItem(list.get(i));
        int index = JOptionPane.showOptionDialog(this, "Choose a weapon:", "Equip Weapon",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (index >= 0 && !player.getInventory().equipWeapon(index, player))
            JOptionPane.showMessageDialog(this, "That weapon is incompatible with your class.");
    }

    private void equipArmor() {
        java.util.List<Armor> list = player.getInventory().getArmor();
        if (list.isEmpty()) { JOptionPane.showMessageDialog(this, "No armor available."); return; }
        String[] options = new String[list.size()];
        for (int i = 0; i < list.size(); i++) options[i] = describeItem(list.get(i));
        int index = JOptionPane.showOptionDialog(this, "Choose armor:", "Equip Armor",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (index >= 0) player.getInventory().equipArmor(index);
    }

    private void usePotionFromInventory() {
        java.util.List<Potion> list = player.getInventory().getPotions();
        if (list.isEmpty()) { JOptionPane.showMessageDialog(this, "No potions available."); return; }
        String[] options = new String[list.size()];
        for (int i = 0; i < list.size(); i++) options[i] = describeItem(list.get(i));
        int index = JOptionPane.showOptionDialog(this, "Choose a potion:", "Use Potion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (index >= 0 && !player.getInventory().usePotion(index, player))
            JOptionPane.showMessageDialog(this, "That potion cannot be used right now.");
    }

    private void showGameOver() {

        controller.checkGameOver();

        int choice = JOptionPane.showConfirmDialog(
                this,
                player.getName() + " has fallen.\n\n"
                + "Level reached: " + player.getLevel() + "\n"
                + "Gold collected: " + player.getGold() + "\n\n"
                + "Would you like to create a new character?",
                "GAME OVER",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            player = null;
            exploration = null;
            combat = null;
            currentEnemy = null;

            cards.show(root, "create");
        } else {
            dispose();
        }
    }

}
