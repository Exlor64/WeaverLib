# The Grimoire

The sentient Grimoire is first crafted in its chained form from a book, an Ender Eye, and chains. The chained book cannot open or cast.

Unchain it in Thaumaturge's Arcane Infusion with the book as the catalyst. Supply one Vis crystal for each of Aer, Aqua, Ignis, Terra, Herba, and Victus, four Sunstones, and 1,000 essentia of each of those six aspects. The infusion returns the unchained book.

Shift-right-click the unchained book to switch between Warp Weaving and Angelic Magic. Right-click opens the selected casting screen. The book bypasses the normal Warp unlock for weaving but retains spell research and component checks. Book weaving is capped at 75 complexity and pays its Vis cost from the book's 300 point rechargeable reserve. The reserve uses Thaumaturge's rechargeable-item data, so recharge pedestals and Vis amulets can charge it. Ongoing Channel and Eternal casts, plus delayed block work, continue to use the book's reserve.

Angelic Magic exposes the angel spell wheel without requiring an angel rank. The book cannot transform the holder into an angel. Its spells always use level-one strength and never gain mastery. Their Grace cost comes from the book's separate 750 point reserve. The reserve recharges at 4.2 Grace per second while the book is held by a player in sunlight, or while the dropped book itself is in sunlight. Angelic spells remain subject to the existing player restrictions.

The supplied Blockbench model and texture are kept under `src/main/model` and `assets/weaverlib/textures/item`. The model's covers, chains, and eye are separate parts; the item renderer animates the covers and eye, gives the chained links a slight rattle, and hides the chains and lock after unchaining.
