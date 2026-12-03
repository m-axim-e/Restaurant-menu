package com.restaurant.server.menu;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Fills an empty database with the restaurant menu (26 items, 6 categories). */
@Component
public class MenuDataSeeder implements CommandLineRunner {

    /** Prices are in Kenyan shillings (KES). */
    // Images are served from server/src/main/resources/static/images/<slug>.jpg
    private static final String IMAGE_BASE = "/images/";
    private static final String IMAGE_EXT = ".jpg";

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    public MenuDataSeeder(CategoryRepository categoryRepository, MenuItemRepository menuItemRepository) {
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return; // already seeded
        }

        Category starters = categoryRepository.save(new Category("Starters", 1));
        Category steaks = categoryRepository.save(new Category("Steaks", 2));
        Category mains = categoryRepository.save(new Category("Mains", 3));
        Category sides = categoryRepository.save(new Category("Sides", 4));
        Category desserts = categoryRepository.save(new Category("Desserts", 5));
        Category drinks = categoryRepository.save(new Category("Drinks", 6));

        MenuExtra[] steakExtras = {
                extra("Peppercorn Sauce", "450"), extra("Garlic Butter", "400"),
                extra("Grilled Prawns", "1200"), extra("Sauteed Mushrooms", "600")};

        List<MenuItem> items = new ArrayList<>();

        // ----- Starters -----
        items.add(item(starters, "Truffle Arancini", "Crispy risotto balls with black truffle and mozzarella, served with aioli.", "1600", false));
        items.add(item(starters, "Burrata and Heirloom Tomato", "Creamy burrata, heirloom tomatoes, basil oil and aged balsamic.", "1800", false));
        items.add(item(starters, "Tuna Tartare", "Yellowfin tuna, avocado, sesame and citrus soy dressing.", "2100", false));
        items.add(item(starters, "Crispy Calamari", "Lightly fried calamari with lemon and spicy marinara.", "1700", false));

        // ----- Steaks (doneness required) -----
        items.add(item(steaks, "Ribeye", "300g grain-fed ribeye, grilled over charcoal.", "5800", true, steakExtras));
        items.add(item(steaks, "Filet Mignon", "220g tenderloin, the most tender cut on our menu.", "6500", true, steakExtras));
        items.add(item(steaks, "New York Strip", "350g strip steak with a rich beefy flavour.", "5500", true, steakExtras));
        items.add(item(steaks, "Wagyu Sirloin", "200g marbled wagyu sirloin, finished with sea salt.", "8500", true, steakExtras));

        // ----- Mains -----
        items.add(item(mains, "Wagyu Burger", "Wagyu patty, brioche bun, lettuce, tomato and house sauce.", "2900", true,
                extra("Bacon", "300"), extra("Cheddar", "250"), extra("Fried Egg", "250"), extra("Avocado", "400")));
        items.add(item(mains, "Pan-Seared Salmon", "Atlantic salmon, lemon beurre blanc and seasonal vegetables.", "3900", false));
        items.add(item(mains, "Herb Roasted Chicken", "Half chicken roasted with thyme and garlic, natural jus.", "3200", false));
        items.add(item(mains, "Lobster Linguine", "Fresh linguine, half lobster, cherry tomato and white wine sauce.", "4800", false,
                extra("Parmesan Shavings", "250")));
        items.add(item(mains, "Wild Mushroom Risotto", "Arborio rice, wild mushrooms, parmesan and truffle oil (vegetarian).", "2900", false,
                extra("Parmesan Shavings", "250"), extra("Truffle Shavings", "1000")));
        items.add(item(mains, "Rack of Lamb", "Herb-crusted lamb rack with rosemary jus and mint pea puree.", "5500", true));

        // ----- Sides -----
        items.add(item(sides, "Truffle Fries", "Skin-on fries with truffle oil and parmesan.", "1100", false));
        items.add(item(sides, "Creamed Spinach", "Slow-cooked spinach in a light nutmeg cream.", "900", false));
        items.add(item(sides, "Garlic Mashed Potatoes", "Buttery mash with roasted garlic.", "900", false));

        // ----- Desserts -----
        items.add(item(desserts, "Chocolate Fondant", "Warm dark chocolate cake with a molten centre.", "1500", false,
                extra("Vanilla Ice Cream", "400")));
        items.add(item(desserts, "Creme Brulee", "Classic vanilla custard with a caramelised sugar crust.", "1300", false));
        items.add(item(desserts, "Tiramisu", "Espresso-soaked sponge, mascarpone cream and cocoa.", "1300", false));
        items.add(item(desserts, "New York Cheesecake", "Baked cheesecake with berry compote.", "1200", false));

        // ----- Drinks -----
        items.add(item(drinks, "Sparkling Water", "750ml bottle of sparkling mineral water.", "600", false));
        items.add(item(drinks, "Fresh Orange Juice", "Freshly squeezed, no added sugar.", "700", false));
        items.add(item(drinks, "Craft Lemonade", "House-made lemonade with fresh mint.", "700", false));
        items.add(item(drinks, "Espresso", "Double shot of single-origin espresso.", "400", false,
                extra("Extra Shot", "200")));
        items.add(item(drinks, "Signature Mocktail", "Passion fruit, ginger, lime and soda.", "1100", false));

        menuItemRepository.saveAll(items);
    }

    private static MenuItem item(Category category, String name, String description, String price,
                                 boolean requiresDoneness, MenuExtra... extras) {
        MenuItem m = new MenuItem();
        m.setCategory(category);
        m.setName(name);
        m.setDescription(description);
        m.setPrice(new BigDecimal(price));
        m.setRequiresDoneness(requiresDoneness);
        m.setAvailable(true);
        m.setImageUrl(IMAGE_BASE + slug(name) + IMAGE_EXT);
        m.getExtras().addAll(List.of(extras));
        return m;
    }

    private static MenuExtra extra(String name, String price) {
        return new MenuExtra(name, new BigDecimal(price));
    }

    private static String slug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}