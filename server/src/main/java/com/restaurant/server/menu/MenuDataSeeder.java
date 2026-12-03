
package com.restaurant.server.menu;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MenuDataSeeder implements CommandLineRunner {

    private static final String IMAGE_BASE = "/images/";

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuDataSeeder(
            CategoryRepository categoryRepository,
            MenuItemRepository menuItemRepository) {
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Load existing categories.
        Map<String, Category> categories = new HashMap<>();

        for (Category category : categoryRepository.findAll()) {
            categories.put(category.getName(), category);
        }

        // Create missing categories.
        String[] categoryNames = {
            "Starters", "Steaks", "Mains",
            "Sides", "Desserts", "Drinks"
        };

        for (int i = 0; i < categoryNames.length; i++) {
            String name = categoryNames[i];

            if (!categories.containsKey(name)) {
                Category category = categoryRepository.save(
                    new Category(name, i + 1)
                );
                categories.put(name, category);
            }
        }

        // Load existing menu items so they can be updated.
        Map<String, MenuItem> existingItems = new HashMap<>();

        for (MenuItem menuItem : menuItemRepository.findAll()) {
            existingItems.put(menuItem.getName(), menuItem);
        }

        List<MenuItem> items = new ArrayList<>();

        MenuExtra[] steakExtras = {
            extra("Peppercorn Sauce", "450"),
            extra("Garlic Butter", "400"),
            extra("Grilled Prawns", "1200"),
            extra("Sauteed Mushrooms", "600")
        };

        // STARTERS
        items.add(item(existingItems, categories.get("Starters"),
            "Truffle Arancini",
            "Crispy risotto balls with black truffle and mozzarella, served with aioli.",
            "1600", false));

        items.add(item(existingItems, categories.get("Starters"),
            "Burrata and Heirloom Tomato",
            "Creamy burrata, heirloom tomatoes, basil oil and aged balsamic.",
            "1800", false));

        items.add(item(existingItems, categories.get("Starters"),
            "Tuna Tartare",
            "Yellowfin tuna, avocado, sesame and citrus soy dressing.",
            "2100", false));

        items.add(item(existingItems, categories.get("Starters"),
            "Crispy Calamari",
            "Lightly fried calamari with lemon and spicy marinara.",
            "1700", false));

        // STEAKS
        items.add(item(existingItems, categories.get("Steaks"),
            "Ribeye",
            "300g grain-fed ribeye, grilled over charcoal.",
            "5800", true, steakExtras));

        items.add(item(existingItems, categories.get("Steaks"),
            "Filet Mignon",
            "220g tenderloin, the most tender cut on our menu.",
            "6500", true, steakExtras));

        items.add(item(existingItems, categories.get("Steaks"),
            "New York Strip",
            "350g strip steak with a rich beefy flavour.",
            "5500", true, steakExtras));

        items.add(item(existingItems, categories.get("Steaks"),
            "Wagyu Sirloin",
            "200g marbled wagyu sirloin, finished with sea salt.",
            "8500", true, steakExtras));

        // MAINS
        items.add(item(existingItems, categories.get("Mains"),
            "Wagyu Burger",
            "Wagyu patty, brioche bun, lettuce, tomato and house sauce.",
            "2900", true,
            extra("Bacon", "300"),
            extra("Cheddar", "250"),
            extra("Fried Egg", "250"),
            extra("Avocado", "400")));

        items.add(item(existingItems, categories.get("Mains"),
            "Pan-Seared Salmon",
            "Atlantic salmon, lemon beurre blanc and seasonal vegetables.",
            "3900", false));

        items.add(item(existingItems, categories.get("Mains"),
            "Herb Roasted Chicken",
            "Half chicken roasted with thyme and garlic, natural jus.",
            "3200", false));

        items.add(item(existingItems, categories.get("Mains"),
            "Lobster Linguine",
            "Fresh linguine, half lobster, cherry tomato and white wine sauce.",
            "4800", false,
            extra("Parmesan Shavings", "250")));

        items.add(item(existingItems, categories.get("Mains"),
            "Wild Mushroom Risotto",
            "Arborio rice, wild mushrooms, parmesan and truffle oil (vegetarian).",
            "2900", false,
            extra("Parmesan Shavings", "250"),
            extra("Truffle Shavings", "1000")));

        items.add(item(existingItems, categories.get("Mains"),
            "Rack of Lamb",
            "Herb-crusted lamb rack with rosemary jus and mint pea puree.",
            "5500", true));

        // SIDES
        items.add(item(existingItems, categories.get("Sides"),
            "Truffle Fries",
            "Skin-on fries with truffle oil and parmesan.",
            "1100", false));

        items.add(item(existingItems, categories.get("Sides"),
            "Creamed Spinach",
            "Slow-cooked spinach in a light nutmeg cream.",
            "900", false));

        items.add(item(existingItems, categories.get("Sides"),
            "Garlic Mashed Potatoes",
            "Buttery mash with roasted garlic.",
            "900", false));

        // DESSERTS
        items.add(item(existingItems, categories.get("Desserts"),
            "Chocolate Fondant",
            "Warm dark chocolate cake with a molten centre.",
            "1500", false,
            extra("Vanilla Ice Cream", "400")));

        items.add(item(existingItems, categories.get("Desserts"),
            "Creme Brulee",
            "Classic vanilla custard with a caramelised sugar crust.",
            "1300", false));

        items.add(item(existingItems, categories.get("Desserts"),
            "Tiramisu",
            "Espresso-soaked sponge, mascarpone cream and cocoa.",
            "1300", false));

        items.add(item(existingItems, categories.get("Desserts"),
            "New York Cheesecake",
            "Baked cheesecake with berry compote.",
            "1200", false));

        // DRINKS
        items.add(item(existingItems, categories.get("Drinks"),
            "Sparkling Water",
            "750ml bottle of sparkling mineral water.",
            "600", false));

        items.add(item(existingItems, categories.get("Drinks"),
            "Fresh Orange Juice",
            "Freshly squeezed, no added sugar.",
            "700", false));

        items.add(item(existingItems, categories.get("Drinks"),
            "Craft Lemonade",
            "House-made lemonade with fresh mint.",
            "700", false));

        items.add(item(existingItems, categories.get("Drinks"),
            "Espresso",
            "Double shot of single-origin espresso.",
            "400", false,
            extra("Extra Shot", "200")));

        items.add(item(existingItems, categories.get("Drinks"),
            "Signature Mocktail",
            "Passion fruit, ginger, lime and soda.",
            "1100", false));

        menuItemRepository.saveAll(items);

        System.out.println("Restaurant menu seeded/updated successfully: "
                + items.size() + " items.");
    }

    private static MenuItem item(
            Map<String, MenuItem> existingItems,
            Category category,
            String name,
            String description,
            String price,
            boolean requiresDoneness,
            MenuExtra... extras) {

        MenuItem menuItem = existingItems.get(name);

        if (menuItem == null) {
            menuItem = new MenuItem();
        }

        menuItem.setCategory(category);
        menuItem.setName(name);
        menuItem.setDescription(description);
        menuItem.setPrice(new BigDecimal(price));
        menuItem.setRequiresDoneness(requiresDoneness);

        // Preserve existing availability settings.
        menuItem.setAvailable(
            existingItems.containsKey(name)
                ? menuItem.isAvailable()
                : true
        );

        // Signature Mocktail has no matching photograph yet.
        if (name.equals("Signature Mocktail")) {
            menuItem.setImageUrl(null);
        } else {
            menuItem.setImageUrl(IMAGE_BASE + slug(name) + ".jpg");
        }

        // Replace existing extras instead of duplicating them.
        menuItem.getExtras().clear();
        menuItem.getExtras().addAll(List.of(extras));

        return menuItem;
    }

    private static MenuExtra extra(String name, String price) {
        return new MenuExtra(name, new BigDecimal(price));
    }

    private static String slug(String name) {
        return name.toLowerCase()
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");
    }
}

