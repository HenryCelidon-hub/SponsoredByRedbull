
public class ShopTest {

    public static void main(String[] args) {

        // Create a Warrior and give them 20,000 gold.
        Character player = new Warrior("Test Warrior");
        player.addGold(20000);

        Shop shop = new Shop(player);

        System.out.println("===== SHOP TEST =====");

        // 1. Display permanent stock.
        System.out.println("\n--- Permanent Stock ---");

        for (Item item : shop.getPermanentStock()) {
            System.out.println(
                    item.getName() + " - "
                    + shop.getPrice(item) + " gold"
            );
        }

        // 2. Display exclusive stock.
        System.out.println("\n--- Exclusive Stock ---");

        for (Item item : shop.getExclusiveStock()) {
            System.out.println(
                    item.getName() + " - "
                    + shop.getPrice(item) + " gold"
            );
        }

        // 3. Test class-specific exclusive weapon.
        System.out.println("\n--- Exclusive Weapon Test ---");

        Weapon exclusiveWeapon = null;

        for (Item item : shop.getExclusiveStock()) {
            if (item instanceof Weapon) {
                exclusiveWeapon = (Weapon) item;
                break;
            }
        }

        if (exclusiveWeapon != null) {
            System.out.println("Weapon: " + exclusiveWeapon.getName());
            System.out.println("Type: " + exclusiveWeapon.getType());
            System.out.println("Price: " +
                    shop.getPrice(exclusiveWeapon) + " gold");
        }

        // 4. Test a successful purchase.
        System.out.println("\n--- Purchase Test ---");

        Item healthPotion = shop.getPermanentStock().get(0);

        boolean purchased = shop.purchase(healthPotion);

        System.out.println("Purchase successful: " + purchased);
        System.out.println("Gold remaining: " + player.getGold());
        System.out.println("Potions owned: " +
                player.getInventory().getPotions().size());

        // 5. Test unlimited duplicate potions.
        System.out.println("\n--- Duplicate Potion Test ---");

        boolean purchasedAgain = shop.purchase(healthPotion);

        System.out.println("Second purchase successful: " +
                purchasedAgain);
        System.out.println("Potions owned: " +
                player.getInventory().getPotions().size());

        // 6. Test insufficient gold.
        System.out.println("\n--- Insufficient Gold Test ---");

        Character poorPlayer = new Warrior("Poor Warrior");
        poorPlayer.addGold(50);

        Shop poorShop = new Shop(poorPlayer);

        Item poorHealthPotion =
                poorShop.getPermanentStock().get(0);

        boolean poorPurchase =
                poorShop.purchase(poorHealthPotion);

        System.out.println("Purchase successful: " + poorPurchase);
        System.out.println("Gold remaining: " +
                poorPlayer.getGold());

        // 7. Test weapon compatibility.
        System.out.println("\n--- Weapon Compatibility Test ---");

        Weapon staff = new Weapon(
                "Test Staff",
                "A staff for testing.",
                WeaponType.STAFF,
                Rarity.COMMON
        );

        // Add the test staff to the shop's exclusive stock
        // temporarily so we can test the compatibility check.
        // This test requires a stock-access method or a test-only
        // stock setup. See the explanation below.

        System.out.println("Warrior weapon type: SWORD");
        System.out.println("Test staff weapon type: " +
                staff.getType());
        System.out.println("A Warrior should not be able to buy a staff.");

        // 8. Test stock rotation.
        System.out.println("\n--- Stock Rotation Test ---");

        System.out.println("Explorations until refresh: " +
                shop.getExplorationsUntilRefresh());

        for (int i = 1; i <= 10; i++) {
            boolean refreshed = shop.recordExploration();

            System.out.println(
                    "Exploration " + i
                    + ": " + shop.getExplorationsUntilRefresh()
                    + " remaining"
            );

            if (refreshed) {
                System.out.println("EXCLUSIVE STOCK REFRESHED!");
            }
        }

        // 9. Display the refreshed stock.
        System.out.println("\n--- Refreshed Exclusive Stock ---");

        for (Item item : shop.getExclusiveStock()) {
            System.out.println(
                    item.getName() + " - "
                    + shop.getPrice(item) + " gold"
            );
        }

        System.out.println("\n===== TEST COMPLETE =====");
    }
}
