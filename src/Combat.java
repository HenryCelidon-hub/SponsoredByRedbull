import java.util.Random;
import java.util.Scanner;

/**
 * Manages turn-based combat. The performAction method supports button-driven
 * interfaces, while start() preserves the original console mode.
 */
public class Combat {
    private static final int ATTACK_COST = 10;
    private static final int FLEE_COST = 20;
    private static final int REST_RECOVERY = 25;

    private final Character player;
    private final Enemy enemy;
    private final Scanner scanner;
    private final Random random = new Random();
    private CombatResult result;

    public Combat(Character player, Enemy enemy, Scanner scanner) {
        this.player = player;
        this.enemy = enemy;
        this.scanner = scanner;
        player.resetStamina();
    }

    public Combat(Character player, Enemy enemy) {
        this(player, enemy, null);
    }

    public Enemy getEnemy() { return enemy; }
    public CombatResult getResult() { return result; }

    /**
     * Processes one GUI action, then the enemy response if appropriate.
     * @param action ATTACK, SPECIAL, POTION, REST, or FLEE
     * @param potionIndex zero-based potion index for POTION
     * @return text describing the action and response
     */
    public String performAction(String action, int potionIndex) {
        if (result != null) return "This encounter has already ended.";
        StringBuilder log = new StringBuilder();

        switch (action) {
            case "ATTACK":
                if (!player.useStamina(ATTACK_COST))
                    return "Not enough stamina. Attack costs 10 SP.";
                int damage = calculatePlayerDamage(false);
                enemy.takeDamage(damage);
                log.append("You attack for ").append(damage).append(" damage.\n");
                break;

            case "SPECIAL":
                int cost = getSpecialStaminaCost();
                if (player instanceof Mage && ((Mage) player).getMana() < 20)
                    return "Not enough mana for your special ability.";
                if (!player.useStamina(cost))
                    return "Not enough stamina. Your special ability costs " + cost + " SP.";
                int special = player.useSpecialAbility();
                if (special < 0) return "The special ability could not be used.";
                int specialDamage = applyDamage(special + player.getInventory().getDamageBonus());
                enemy.takeDamage(specialDamage);
                log.append(player.getName()).append(" uses ")
                   .append(getAbilityName()).append(" for ")
                   .append(specialDamage).append(" damage.\n");
                break;

            case "POTION":
                if (!player.getInventory().usePotion(potionIndex, player))
                    return "That potion cannot be used.";
                log.append("Potion used successfully.\n");
                break;

            case "REST":
                int before = player.getStamina();
                player.restoreStamina(REST_RECOVERY);
                log.append("You rest and recover ")
                   .append(player.getStamina() - before).append(" stamina.\n");
                break;

            case "FLEE":
                if (!player.useStamina(FLEE_COST))
                    return "Not enough stamina. Fleeing costs 20 SP.";
                if (random.nextInt(100) < 50) {
                    result = CombatResult.FLED;
                    log.append("You escaped successfully!");
                    return log.toString();
                }
                log.append("You failed to escape!\n");
                break;

            default:
                return "Unknown combat action.";
        }

        if (!enemy.isAlive()) {
            result = CombatResult.VICTORY;
            int xp = enemy.getExperienceReward();
            player.gainExperience(xp);

            int goldReward = 10 + (enemy.getLevel() * 5);
            player.addGold(goldReward);

            log.append("You defeated the level ").append(enemy.getLevel())
               .append(" ").append(enemy.getName()).append("!\n")
               .append("You gained ").append(xp).append(" XP.")
               .append(" You found ").append(goldReward).append(" gold!");
            return log.toString();
        }

        enemyAttack(log);

        if (player.getHealth() <= 0) {
            result = CombatResult.DEFEAT;
            log.append("You have been defeated.");
        } else if (enemy.isAlive()) {
            player.restoreStamina(player.getStaminaRegen());
            log.append("You regenerated ").append(player.getStaminaRegen())
               .append(" stamina.");
        }
        return log.toString();
    }

    private int calculatePlayerDamage(boolean special) {
        double strengthWeight = 1.0, agilityWeight = 1.0;
        if (player instanceof Warrior) {
            strengthWeight = special ? 2.5 : 1.5;
            agilityWeight = special ? 0.5 : 0.5;
        } else if (player instanceof Mage) {
            strengthWeight = special ? 1.5 : 0.5;
            agilityWeight = special ? 2.0 : 0.5;
        } else if (player instanceof Archer) {
            strengthWeight = special ? 0.8 : 0.7;
            agilityWeight = special ? 1.8 : 1.3;
        }
        double base = player.getStrength() * strengthWeight
                + player.getAgility() * agilityWeight;
        return applyDamage((int)Math.round(base + player.getInventory().getDamageBonus()));
    }

    private int applyDamage(int base) {
        double multiplier = 0.8 + random.nextDouble() * 0.4;
        return Math.max(1, (int)Math.round(base * multiplier) - enemy.getDefense());
    }

    private void enemyAttack(StringBuilder log) {
        int damage = enemy.getAttack() + random.nextInt(5)
                - player.getInventory().getDefenseBonus();
        damage = Math.max(1, damage);
        player.takeDamage(damage);
        log.append(enemy.getName()).append(" attacks for ")
           .append(damage).append(" damage.\n");
    }

    private int getSpecialStaminaCost() {
        if (player instanceof Mage) return 20;
        return 25;
    }

    private String getAbilityName() {
        if (player instanceof Warrior) return "Power Strike";
        if (player instanceof Mage) return "Fireball";
        return "Precision Shot";
    }

    /** Original console combat loop. */
    public CombatResult start() {
        if (scanner == null)
            throw new IllegalStateException("Console combat requires a Scanner.");
        System.out.println("\\nA Level " + enemy.getLevel() + " " + enemy.getName() + " appears!");
        while (result == null) {
            System.out.println("\\n" + player.getName() + " HP: " + player.getHealth()
                    + "/" + player.getMaxHealth() + " | Stamina: "
                    + player.getStamina() + "/" + player.getMaxStamina());
            System.out.println(enemy.getName() + " HP: " + enemy.getHealth()
                    + "/" + enemy.getMaxHealth());
            if (player instanceof Mage) {
                Mage m = (Mage)player;
                System.out.println("Mana: " + m.getMana() + "/" + m.getMaxMana());
            }
            System.out.println("1 Attack | 2 Special | 3 Potion | 4 Flee | 5 Rest");
            String choice = scanner.nextLine().trim();
            String action;
            int potion = -1;
            switch (choice) {
                case "1": action = "ATTACK"; break;
                case "2": action = "SPECIAL"; break;
                case "3":
                    action = "POTION";
                    player.getInventory().displayInventory();
                    System.out.print("Potion number: ");
                    try { potion = Integer.parseInt(scanner.nextLine().trim()) - 1; }
                    catch (NumberFormatException ex) { System.out.println("Invalid number."); continue; }
                    break;
                case "4": action = "FLEE"; break;
                case "5": action = "REST"; break;
                default: System.out.println("Invalid option."); continue;
            }
            System.out.println(performAction(action, potion));
        }
        return result;
    }
}
