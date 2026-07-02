# Generates HalalFoodSeedData.java
foods = []

def add(name, cat, cal, p, c, f, fib, sug, serving, goal, meal):
    foods.append((name, cat, cal, p, c, f, fib, sug, serving, goal, meal))

# ... abbreviated - full data in generator
blocks = []

def chicken():
    items = [
        ("Chicken Breast Grilled", 165, 31, 0, 3.6, 0), ("Chicken Thigh Skinless", 177, 24, 0, 8, 0),
        ("Chicken Drumstick", 155, 24, 0, 6, 0), ("Chicken Wings Baked", 203, 30, 0, 8.5, 0),
        ("Chicken Mince", 143, 17, 0, 8, 0), ("Chicken Liver", 116, 17, 0.7, 4.8, 0),
        ("Chicken Tikka", 150, 28, 2, 4, 0.5), ("Chicken Shawarma", 180, 22, 8, 7, 1),
        ("Chicken Soup", 36, 6, 1, 1, 0.2), ("Chicken Kebab", 165, 26, 2, 5, 0.3),
        ("Chicken Curry Halal", 140, 18, 6, 5, 1.2), ("Rotisserie Chicken", 190, 29, 0, 7.5, 0),
        ("Chicken Breast Baked", 165, 31, 0, 3.6, 0), ("Chicken Salad", 120, 18, 3, 4, 1.5),
        ("Chicken Breast Steamed", 159, 32, 0, 3.2, 0),
    ]
    for n, cal, p, c, f, fib in items:
        add(n, "Chicken", cal, p, c, f, fib, 2, "100g", "Muscle Gain,Weight Gain", "Lunch,Dinner")

def beef():
    items = [
        ("Beef Steak Lean", 271, 26, 0, 18, 0), ("Beef Mince 90% Lean", 250, 26, 0, 15, 0),
        ("Beef Liver", 135, 20, 3.9, 3.6, 0), ("Beef Stew Halal", 180, 22, 4, 8, 1),
        ("Beef Kebab", 220, 24, 3, 12, 0.5), ("Beef Biryani Halal", 165, 12, 22, 5, 2),
        ("Beef Soup", 50, 8, 2, 1.5, 0.3), ("Beef Shank", 230, 28, 0, 13, 0),
        ("Beef Meatballs Halal", 210, 22, 5, 11, 0.5), ("Beef Stir Fry", 195, 24, 6, 8, 1.5),
        ("Beef Brisket", 250, 26, 0, 15, 0), ("Beef Tenderloin", 250, 26, 0, 17, 0),
    ]
    for n, cal, p, c, f, fib in items:
        add(n, "Beef", cal, p, c, f, fib, 1, "100g", "Muscle Gain,Weight Gain", "Lunch,Dinner")

def mutton():
    for n, cal, p, c, f in [
        ("Mutton Leg", 294, 25, 0, 21), ("Mutton Chop", 282, 25, 0, 20), ("Mutton Curry", 200, 22, 4, 10),
        ("Mutton Kebab", 240, 26, 2, 14), ("Mutton Biryani", 175, 11, 20, 6), ("Mutton Soup", 55, 9, 2, 1.5),
        ("Mutton Mince", 250, 24, 0, 17), ("Mutton Shank", 260, 27, 0, 16), ("Mutton Kofta", 220, 23, 5, 12),
        ("Mutton Pulao", 170, 10, 22, 5),
    ]:
        add(n, "Mutton", cal, p, c, f, 0, 0.5, "100g", "Muscle Gain,Weight Gain", "Lunch,Dinner")

def fish_seafood():
    for n, cat, cal, p, c, f in [
        ("Salmon Atlantic", "Fish", 208, 20, 0, 13), ("Tuna Canned Water", "Fish", 132, 28, 0, 1.3),
        ("Tilapia", "Fish", 96, 20, 0, 1.7), ("Cod", "Fish", 82, 18, 0, 0.7), ("Sardines", "Fish", 208, 25, 0, 11),
        ("Mackerel", "Fish", 205, 19, 0, 14), ("Trout", "Fish", 141, 20, 0, 6.2), ("Catfish", "Fish", 105, 18, 0, 2.9),
        ("Haddock", "Fish", 90, 20, 0, 0.6), ("Halibut", "Fish", 111, 23, 0, 1.3), ("Anchovies", "Fish", 131, 20, 0, 4.8),
        ("Fish Curry Halal", "Fish", 120, 16, 4, 4.5), ("Shrimp", "Seafood", 99, 24, 0, 0.3), ("Prawns", "Seafood", 115, 24, 0, 1.7),
        ("Crab", "Seafood", 97, 20, 0, 1.5), ("Lobster", "Seafood", 89, 19, 0, 0.9), ("Squid", "Seafood", 92, 16, 3, 1.4),
        ("Mussels", "Seafood", 86, 12, 3.7, 2.2), ("Clams", "Seafood", 74, 13, 2.6, 0.8), ("Octopus", "Seafood", 82, 15, 2.2, 1),
    ]:
        add(n, cat, cal, p, c, f, 0, 0, "100g", "Muscle Gain,Weight Loss", "Lunch,Dinner")

def eggs():
    for n, cal, p, c, f, meal in [
        ("Whole Egg Boiled", 155, 13, 1.1, 11, "Breakfast"), ("Egg White", 52, 11, 0.7, 0.2, "Breakfast"),
        ("Egg Omelette", 154, 11, 1.5, 11, "Breakfast"), ("Scrambled Eggs", 148, 10, 2, 11, "Breakfast"),
        ("Poached Egg", 143, 13, 0.7, 10, "Breakfast"), ("Egg Curry Halal", 160, 12, 3, 11, "Lunch"),
        ("Boiled Egg Whites", 52, 11, 0.7, 0.2, "Post Workout"), ("Egg Sandwich Halal", 250, 14, 22, 10, "Breakfast"),
    ]:
        add(n, "Eggs", cal, p, c, f, 0, 0.5, "100g", "Muscle Gain,Weight Gain", meal)

def dairy():
    for n, cal, p, c, f, goal in [
        ("Whole Milk", 61, 3.2, 4.8, 3.3, "Weight Gain"), ("Skim Milk", 34, 3.4, 5, 0.1, "Weight Loss"),
        ("Greek Yogurt Plain", 59, 10, 3.6, 0.4, "Muscle Gain"), ("Yogurt Low Fat", 63, 5.3, 7, 1.6, "Weight Loss"),
        ("Cottage Cheese", 98, 11, 3.4, 4.3, "Muscle Gain"), ("Cheddar Cheese", 403, 25, 1.3, 33, "Weight Gain"),
        ("Mozzarella", 280, 28, 2.2, 17, "Muscle Gain"), ("Feta Cheese", 264, 14, 4.1, 21, "Maintenance"),
        ("Paneer", 265, 18, 3.6, 20, "Muscle Gain"), ("Labneh", 160, 8, 4, 13, "Maintenance"),
        ("Buttermilk", 40, 3.3, 4.8, 0.9, "Weight Loss"), ("Kefir", 41, 3.5, 4.5, 1, "Maintenance"),
        ("Ricotta", 174, 11, 3, 13, "Muscle Gain"), ("Swiss Cheese", 380, 27, 5, 28, "Weight Gain"),
        ("Goat Cheese", 364, 22, 0.7, 30, "Maintenance"), ("Milk 2%", 50, 3.3, 4.8, 2, "Maintenance"),
        ("Strained Yogurt", 97, 9, 3.6, 5, "Muscle Gain"), ("Halloumi Grilled", 321, 22, 2, 25, "Weight Gain"),
    ]:
        add(n, "Dairy", cal, p, c, f, 0, 4, "100g", goal, "Breakfast,Snack")

def grains():
    for n, cat, cal, p, c, f, fib, goal in [
        ("White Rice Cooked", "Rice", 130, 2.7, 28, 0.3, 0.4, "Weight Gain"),
        ("Brown Rice Cooked", "Rice", 111, 2.6, 23, 0.9, 1.8, "Maintenance"),
        ("Basmati Rice Cooked", "Rice", 121, 3.5, 25, 0.4, 0.6, "Weight Gain"),
        ("Jasmine Rice Cooked", "Rice", 129, 2.7, 28, 0.2, 0.4, "Weight Gain"),
        ("Wild Rice Cooked", "Rice", 101, 4, 21, 0.3, 1.8, "Weight Loss"),
        ("Oats Rolled", "Grains", 389, 17, 66, 7, 10.6, "Muscle Gain"),
        ("Oatmeal Cooked", "Grains", 68, 2.4, 12, 1.4, 1.7, "Weight Loss"),
        ("Quinoa Cooked", "Grains", 120, 4.4, 21, 1.9, 2.8, "Muscle Gain"),
        ("Whole Wheat Bread", "Grains", 247, 13, 41, 4.2, 7, "Maintenance"),
        ("Whole Wheat Pasta", "Grains", 124, 5, 26, 0.5, 3.2, "Muscle Gain"),
        ("Bulgur Cooked", "Grains", 83, 3.1, 19, 0.2, 4.5, "Weight Loss"),
        ("Barley Cooked", "Grains", 123, 2.3, 28, 0.4, 3.8, "Maintenance"),
        ("Couscous Cooked", "Grains", 112, 3.8, 23, 0.2, 1.4, "Weight Gain"),
        ("Semolina Cooked", "Grains", 133, 4.5, 27, 0.3, 1.8, "Weight Gain"),
        ("Millet Cooked", "Grains", 119, 3.5, 24, 1, 1.3, "Maintenance"),
        ("Buckwheat Cooked", "Grains", 92, 3.4, 20, 0.6, 2.7, "Weight Loss"),
        ("Cornmeal Cooked", "Grains", 98, 2.1, 21, 0.5, 1.5, "Weight Gain"),
        ("Pita Bread Whole Wheat", "Grains", 262, 9, 55, 2.2, 7, "Maintenance"),
        ("Tortilla Whole Wheat", "Grains", 218, 7, 36, 5, 6, "Maintenance"),
        ("Rice Cakes Plain", "Grains", 387, 8, 85, 2.8, 2.4, "Weight Loss"),
    ]:
        add(n, cat, cal, p, c, f, fib, 1, "100g", goal, "Breakfast,Lunch")

def legumes():
    for n, cat, cal, p, c, f, fib in [
        ("Lentils Cooked", "Legumes", 116, 9, 20, 0.4, 7.9), ("Chickpeas Cooked", "Legumes", 164, 8.9, 27, 2.6, 7.6),
        ("Kidney Beans Cooked", "Beans", 127, 8.7, 23, 0.5, 6.4), ("Black Beans Cooked", "Beans", 132, 8.9, 24, 0.5, 8.7),
        ("White Beans Cooked", "Beans", 139, 9.7, 25, 0.5, 6.3), ("Pinto Beans Cooked", "Beans", 143, 9, 26, 0.7, 9),
        ("Navy Beans Cooked", "Beans", 140, 8.2, 26, 0.6, 10.5), ("Fava Beans Cooked", "Legumes", 110, 7.6, 19, 0.4, 5.4),
        ("Split Peas Cooked", "Legumes", 118, 8.3, 21, 0.4, 8.3), ("Green Peas Cooked", "Legumes", 84, 5.4, 16, 0.2, 5.5),
        ("Edamame", "Legumes", 122, 11, 10, 5.2, 5.2), ("Mung Beans Cooked", "Legumes", 105, 7, 19, 0.4, 7.6),
        ("Adzuki Beans Cooked", "Beans", 128, 7.5, 25, 0.1, 7.3), ("Lima Beans Cooked", "Beans", 115, 7.8, 21, 0.4, 7),
        ("Cannellini Beans", "Beans", 139, 9.7, 25, 0.5, 6.3), ("Red Lentils Cooked", "Legumes", 116, 9, 20, 0.4, 7.9),
        ("Dal Masoor", "Legumes", 116, 9, 20, 0.4, 7.9), ("Hummus", "Legumes", 166, 8, 14, 9.6, 6),
        ("Falafel Baked", "Legumes", 333, 13, 32, 18, 4.9),
    ]:
        add(n, cat, cal, p, c, f, fib, 2, "100g", "Muscle Gain,Maintenance", "Lunch,Dinner")

def vegetables():
    for n, cat, cal, p, c, f, fib in [
        ("Broccoli Steamed", "Vegetables", 35, 2.4, 7, 0.4, 2.6), ("Spinach Raw", "Leafy Vegetables", 23, 2.9, 3.6, 0.4, 2.2),
        ("Carrots Raw", "Vegetables", 41, 0.9, 10, 0.2, 2.8), ("Tomatoes Raw", "Vegetables", 18, 0.9, 3.9, 0.2, 1.2),
        ("Cucumber Raw", "Vegetables", 15, 0.7, 3.6, 0.1, 0.5), ("Onion Raw", "Vegetables", 40, 1.1, 9.3, 0.1, 1.7),
        ("Bell Pepper Red", "Vegetables", 31, 1, 6, 0.3, 2.1), ("Cauliflower Raw", "Vegetables", 25, 1.9, 5, 0.3, 2),
        ("Cabbage Raw", "Vegetables", 25, 1.3, 6, 0.1, 2.5), ("Pumpkin Cooked", "Vegetables", 26, 1, 6.5, 0.1, 0.5),
        ("Eggplant Cooked", "Vegetables", 35, 0.8, 8.6, 0.2, 2.5), ("Okra Cooked", "Vegetables", 33, 1.9, 7.5, 0.2, 3.2),
        ("Green Beans Cooked", "Vegetables", 35, 1.8, 8, 0.1, 3.4), ("Corn Cooked", "Vegetables", 96, 3.4, 21, 1.5, 2.4),
        ("Mushrooms Raw", "Vegetables", 22, 3.1, 3.3, 0.3, 1), ("Zucchini Cooked", "Vegetables", 17, 1.2, 3.1, 0.3, 1),
        ("Potatoes Boiled", "Vegetables", 87, 1.9, 20, 0.1, 1.8), ("Sweet Potato Baked", "Vegetables", 90, 2, 21, 0.2, 3.3),
        ("Beetroot Cooked", "Vegetables", 44, 1.7, 10, 0.2, 2), ("Asparagus Cooked", "Vegetables", 22, 2.4, 4.1, 0.2, 2),
        ("Celery Raw", "Vegetables", 16, 0.7, 3, 0.2, 1.6), ("Radish Raw", "Vegetables", 16, 0.7, 3.4, 0.1, 1.6),
        ("Lettuce Romaine", "Leafy Vegetables", 17, 1.2, 3.3, 0.3, 2.1), ("Kale Raw", "Leafy Vegetables", 49, 4.3, 9, 0.9, 3.6),
        ("Swiss Chard Cooked", "Leafy Vegetables", 20, 1.9, 4, 0.1, 1.6), ("Arugula Raw", "Leafy Vegetables", 25, 2.6, 3.7, 0.7, 1.6),
        ("Turnip Cooked", "Vegetables", 28, 0.9, 6.4, 0.1, 1.8), ("Leeks Cooked", "Vegetables", 31, 0.8, 7.6, 0.2, 1.2),
        ("Artichoke Cooked", "Vegetables", 47, 3.3, 11, 0.2, 5.4), ("Brussels Sprouts", "Vegetables", 43, 3.4, 9, 0.3, 3.8),
    ]:
        add(n, cat, cal, p, c, f, fib, 3, "100g", "Weight Loss,Maintenance", "Lunch,Dinner")

def fruits():
    for n, cat, cal, p, c, f, fib, sug in [
        ("Apple", "Fruits", 52, 0.3, 14, 0.2, 2.4, 10), ("Banana", "Fruits", 89, 1.1, 23, 0.3, 2.6, 12),
        ("Orange", "Fruits", 47, 0.9, 12, 0.1, 2.4, 9), ("Mango", "Fruits", 60, 0.8, 15, 0.4, 1.6, 14),
        ("Pineapple", "Fruits", 50, 0.5, 13, 0.1, 1.4, 10), ("Papaya", "Fruits", 43, 0.5, 11, 0.3, 1.7, 8),
        ("Watermelon", "Fruits", 30, 0.6, 8, 0.2, 0.4, 6), ("Melon Cantaloupe", "Fruits", 34, 0.8, 8.2, 0.2, 0.9, 8),
        ("Grapes", "Fruits", 69, 0.7, 18, 0.2, 0.9, 16), ("Pear", "Fruits", 57, 0.4, 15, 0.1, 3.1, 10),
        ("Peach", "Fruits", 39, 0.9, 10, 0.3, 1.5, 8), ("Kiwi", "Fruits", 61, 1.1, 15, 0.5, 3, 9),
        ("Strawberry", "Fruits", 32, 0.7, 7.7, 0.3, 2, 5), ("Blueberry", "Fruits", 57, 0.7, 14, 0.3, 2.4, 10),
        ("Blackberry", "Fruits", 43, 1.4, 10, 0.5, 5.3, 7), ("Dates Medjool", "Dry Fruits", 277, 1.8, 75, 0.2, 6.7, 66),
        ("Figs Dried", "Dry Fruits", 249, 3.3, 64, 0.9, 9.8, 48), ("Raisins", "Dry Fruits", 299, 3.1, 79, 0.5, 3.7, 59),
        ("Apricots Dried", "Dry Fruits", 241, 3.4, 63, 0.5, 7.3, 53), ("Prunes Dried", "Dry Fruits", 240, 2.2, 64, 0.4, 7.1, 38),
        ("Avocado", "Fruits", 160, 2, 9, 15, 7, 1), ("Pomegranate", "Fruits", 83, 1.7, 19, 1.2, 4, 14),
        ("Guava", "Fruits", 68, 2.6, 14, 1, 5.4, 9), ("Lychee", "Fruits", 66, 0.8, 17, 0.4, 1.3, 15),
        ("Cherry", "Fruits", 50, 1, 12, 0.3, 1.6, 8), ("Plum", "Fruits", 46, 0.7, 11, 0.3, 1.4, 10),
        ("Tangerine", "Fruits", 53, 0.8, 13, 0.3, 1.8, 10), ("Grapefruit", "Fruits", 42, 0.8, 11, 0.1, 1.6, 7),
    ]:
        goal = "Weight Gain,Maintenance" if cat == "Dry Fruits" else "Weight Loss,Maintenance"
        add(n, cat, cal, p, c, f, fib, sug, "100g", goal, "Breakfast,Snack")

def nuts_misc():
    for n, cat, cal, p, c, f, fib, sug, goal, meal in [
        ("Almonds Raw", "Nuts", 579, 21, 22, 50, 12.5, 4, "Muscle Gain", "Snack,Pre Workout"),
        ("Walnuts", "Nuts", 654, 15, 14, 65, 6.7, 2.6, "Muscle Gain", "Snack,Pre Workout"),
        ("Cashews Raw", "Nuts", 553, 18, 30, 44, 3.3, 6, "Weight Gain", "Snack"),
        ("Peanuts Raw", "Nuts", 567, 26, 16, 49, 8.5, 4, "Muscle Gain", "Snack,Pre Workout"),
        ("Pistachios", "Nuts", 560, 20, 28, 45, 10.6, 8, "Muscle Gain", "Snack"),
        ("Hazelnuts", "Nuts", 628, 15, 17, 61, 9.7, 4, "Weight Gain", "Snack"),
        ("Macadamia Nuts", "Nuts", 718, 8, 14, 76, 8.6, 4, "Weight Gain", "Snack"),
        ("Brazil Nuts", "Nuts", 659, 14, 12, 67, 7.5, 2, "Muscle Gain", "Snack"),
        ("Pecans", "Nuts", 691, 9, 14, 72, 9.6, 4, "Weight Gain", "Snack"),
        ("Chia Seeds", "Seeds", 486, 17, 42, 31, 34.4, 0, "Muscle Gain", "Breakfast,Pre Workout"),
        ("Flax Seeds", "Seeds", 534, 18, 29, 42, 27.3, 2, "Muscle Gain", "Breakfast"),
        ("Sunflower Seeds", "Seeds", 584, 21, 20, 51, 8.6, 3, "Muscle Gain", "Snack"),
        ("Sesame Seeds", "Seeds", 573, 18, 23, 50, 11.8, 0, "Maintenance", "Lunch,Dinner"),
        ("Pumpkin Seeds", "Seeds", 559, 30, 11, 49, 6, 1, "Muscle Gain", "Snack,Post Workout"),
        ("Hemp Seeds", "Seeds", 553, 32, 9, 49, 4, 2, "Muscle Gain", "Snack,Post Workout"),
        ("Pine Nuts", "Nuts", 673, 14, 13, 68, 3.7, 4, "Weight Gain", "Snack"),
        ("Peanut Butter Natural", "Healthy Snacks", 588, 25, 20, 50, 8, 9, "Muscle Gain", "Breakfast,Snack"),
        ("Tahini", "Seeds", 595, 17, 21, 54, 9.3, 0, "Muscle Gain", "Lunch,Dinner"),
        ("Trail Mix Halal", "Healthy Snacks", 462, 14, 44, 28, 5, 20, "Weight Gain", "Snack,Pre Workout"),
        ("Roasted Chickpeas", "Healthy Snacks", 400, 19, 60, 7, 12, 2, "Muscle Gain", "Snack"),
        ("Olive Oil Extra Virgin", "Healthy Oils", 884, 0, 0, 100, 0, 0, "Weight Loss,Maintenance", "Lunch,Dinner"),
        ("Coconut Oil", "Healthy Oils", 862, 0, 0, 100, 0, 0, "Weight Gain,Maintenance", "Lunch,Dinner"),
        ("Honey Pure", "Healthy Snacks", 304, 0.3, 82, 0, 0.2, 82, "Weight Gain,Maintenance", "Breakfast,Snack"),
        ("Green Tea Brewed", "Beverages", 1, 0, 0, 0, 0, 0, "Weight Loss,Maintenance", "Snack"),
        ("Black Coffee", "Beverages", 2, 0.3, 0, 0, 0, 0, "Weight Loss,Maintenance", "Breakfast"),
        ("Coconut Water", "Beverages", 19, 0.7, 3.7, 0.2, 1.1, 2, "Weight Loss,Maintenance", "Snack,Post Workout"),
        ("Fresh Orange Juice", "Beverages", 45, 0.7, 10, 0.2, 0.2, 8, "Maintenance", "Breakfast"),
        ("Mint Tea", "Beverages", 1, 0, 0.2, 0, 0, 0, "Maintenance", "Snack"),
        ("Turmeric Powder", "Spices", 354, 8, 65, 10, 21, 3, "Maintenance", "Lunch,Dinner"),
        ("Cinnamon Ground", "Spices", 247, 4, 81, 1.2, 53, 2, "Maintenance", "Breakfast,Snack"),
        ("Ginger Fresh", "Herbs", 80, 1.8, 18, 0.8, 2, 2, "Maintenance", "Lunch,Dinner"),
        ("Garlic Raw", "Herbs", 149, 6.4, 33, 0.5, 2.1, 1, "Maintenance", "Lunch,Dinner"),
        ("Cumin Seeds", "Spices", 375, 18, 44, 22, 10.5, 2, "Maintenance", "Lunch,Dinner"),
        ("Coriander Seeds", "Spices", 298, 12, 55, 18, 42, 0, "Maintenance", "Lunch,Dinner"),
        ("Cardamom", "Spices", 311, 11, 68, 7, 28, 0, "Maintenance", "Snack"),
        ("Protein Shake Whey Halal", "Protein Sources", 120, 24, 3, 1.5, 0, 2, "Muscle Gain", "Post Workout"),
        ("Protein Bar Halal", "Protein Sources", 350, 20, 35, 12, 5, 15, "Muscle Gain", "Snack,Post Workout"),
        ("Date Smoothie Halal", "Healthy Snacks", 180, 4, 38, 1, 3, 30, "Weight Gain", "Breakfast,Snack"),
        ("Overnight Oats Halal", "Healthy Snacks", 150, 6, 24, 4, 4, 8, "Muscle Gain", "Breakfast"),
        ("Rice Pudding Halal", "Healthy Snacks", 130, 4, 24, 2.5, 0.5, 12, "Weight Gain", "Snack"),
        ("Granola Halal", "Healthy Snacks", 471, 10, 64, 20, 8, 20, "Weight Gain", "Breakfast"),
        ("Energy Balls Dates Nuts", "Healthy Snacks", 420, 8, 45, 24, 6, 30, "Weight Gain", "Pre Workout,Post Workout"),
        ("Vegetable Soup Halal", "Healthy Snacks", 35, 2, 5, 0.8, 1.5, 2, "Weight Loss", "Lunch,Dinner"),
        ("Chicken Salad Bowl", "Protein Sources", 145, 22, 6, 4, 2, 3, "Weight Loss", "Lunch"),
        ("Tuna Salad Halal", "Protein Sources", 160, 26, 4, 5, 1, 2, "Muscle Gain", "Lunch"),
        ("Grilled Fish Plate", "Protein Sources", 130, 24, 0, 3, 0, 0, "Muscle Gain", "Dinner"),
        ("Steamed Vegetables Mix", "Vegetables", 45, 2.5, 8, 0.5, 3.5, 3, "Weight Loss", "Lunch,Dinner"),
        ("Fruit Salad Fresh", "Fruits", 50, 0.8, 12, 0.3, 2.5, 10, "Weight Loss", "Snack"),
        ("Smoothie Banana Oats", "Healthy Snacks", 140, 4, 28, 2, 3, 15, "Weight Gain", "Breakfast,Post Workout"),
    ]:
        add(n, cat, cal, p, c, f, fib, sug, "100g", goal, meal)

for fn in [chicken, beef, mutton, fish_seafood, eggs, dairy, grains, legumes, vegetables, fruits, nuts_misc]:
    fn()

print("Total:", len(foods))

def esc(s):
    return s.replace("\\", "\\\\").replace('"', '\\"')

out = []
out.append("package com.sms.db;")
out.append("")
out.append("import java.sql.*;")
out.append("")
out.append("/** Seeds 200+ halal foods with realistic nutrition data. */")
out.append("public final class HalalFoodSeedData {")
out.append("")
out.append("    private HalalFoodSeedData() {}")
out.append("")
out.append("    private static final String[][] FOODS = {")
for f in foods:
    out.append('        {"%s","%s","%s","%s","%s","%s","%s","%s","%s","%s","%s"},' % (
        esc(f[0]), esc(f[1]), f[2], f[3], f[4], f[5], f[6], f[7], esc(f[8]), esc(f[9]), esc(f[10])))
out.append("    };")
out.append("")
out.append("    public static void seedIfNeeded(Connection conn) throws SQLException {")
out.append("        try (Statement st = conn.createStatement()) {")
out.append("            ResultSet rs = st.executeQuery(\"SELECT COUNT(*) FROM halal_foods\");")
out.append("            if (rs.next() && rs.getInt(1) >= 200) return;")
out.append("        }")
out.append("        String sql = \"INSERT OR IGNORE INTO halal_foods (name,category,calories,protein,carbs,fat,fiber,sugar,serving_size,suitable_goal,meal_type) VALUES (?,?,?,?,?,?,?,?,?,?,?)\";")
out.append("        try (PreparedStatement ps = conn.prepareStatement(sql)) {")
out.append("            for (String[] f : FOODS) {")
out.append("                ps.setString(1, f[0]); ps.setString(2, f[1]);")
out.append("                ps.setInt(3, Integer.parseInt(f[2]));")
out.append("                ps.setDouble(4, Double.parseDouble(f[3]));")
out.append("                ps.setDouble(5, Double.parseDouble(f[4]));")
out.append("                ps.setDouble(6, Double.parseDouble(f[5]));")
out.append("                ps.setDouble(7, Double.parseDouble(f[6]));")
out.append("                ps.setDouble(8, Double.parseDouble(f[7]));")
out.append("                ps.setString(9, f[8]); ps.setString(10, f[9]); ps.setString(11, f[10]);")
out.append("                ps.executeUpdate();")
out.append("            }")
out.append("        }")
out.append("    }")
out.append("}")

with open("../src/com/sms/db/HalalFoodSeedData.java", "w", encoding="utf-8") as fh:
    fh.write("\n".join(out))
print("Done")
