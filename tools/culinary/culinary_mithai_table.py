"""Gulab jamun (culinary/mithai): the Syrup Vat, its foods and ingredients, the Cardamom Bush and the Gulab Syrup fluid.
Mirrors culinary/mithai/Mithai.java, MithaiFoods.java and the Syrup Vat row of culinary/kitchen/Station.java."""

# id, nutrition, saturation, shape of the texture, colours (same columns as culinary_table.DISHES)
MITHAI_DISHES = [
    ("gulab_jamun", 6, 0.6, "jamun", ((170, 86, 34), (232, 160, 70))),
    ("kala_jamun", 7, 0.6, "jamun", ((72, 34, 26), (150, 84, 50))),
    ("stuffed_gulab_jamun", 8, 0.7, "stuffed", ((170, 86, 34), (150, 190, 96))),
    ("jamun_sundae", 12, 0.8, "sundae", ((244, 232, 190), (170, 86, 34))),
    ("syrup_baba", 7, 0.6, "cake", ((226, 172, 84), (250, 214, 120))),
    ("apple_murabba", 5, 0.5, "jar", ((206, 120, 48), (240, 186, 90))),
    ("carrot_murabba", 5, 0.5, "jar", ((224, 110, 30), (250, 170, 70))),
]

# id, texture shape, (base, accent), tooltip
MITHAI_INGREDIENTS = [
    ("khoa", "lump", ((240, 224, 182), (214, 190, 140)), "Reduce _500 mB of Milk_ in a heated Mixer."),
    ("jamun_dough", "ball", ((236, 212, 160), (206, 176, 120)), "Mix _Khoa and Wheat Flour_ in a Mixer."),
    ("stuffed_jamun_dough", "ball", ((236, 212, 160), (130, 170, 80)), "Mix _Jamun Dough, Cardamom and Sugar_ in a Mixer."),
    ("fried_jamun", "ball", ((196, 126, 56), (150, 88, 38)), "Deep fry _Jamun Dough_."),
    ("dark_fried_jamun", "ball", ((92, 48, 30), (60, 30, 20)), "Deep fry a _Fried Jamun_ a second time."),
    ("stuffed_fried_jamun", "ball", ((196, 126, 56), (130, 170, 80)), "Deep fry _Stuffed Jamun Dough_."),
    ("rose_water", "bottle", ((236, 130, 156), (250, 190, 204)), "Steep a _Rose Bush_ in water in a heated Mixer."),
]

MITHAI_STATIONS = [("syrup_vat", "Syrup Vat", True, 4, 3, 3, 2000, "orange")]

# same columns as culinary_bakery_table.FLUIDS
MITHAI_FLUIDS = [("gulab_syrup", "OILY", "E8924A", "V3", 0, -1, "Gulab Syrup", "heated Mixer (Sugar Syrup + Rose Water + Cardamom)",
                  "Syrup Vat")]
