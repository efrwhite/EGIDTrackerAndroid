package com.elizabethwhitebaker.egidtracker

import androidx.annotation.StringRes

/** A food group to avoid on an elimination diet, and the foods in it. */
data class FoodGroup(@StringRes val name: Int, @StringRes val foods: List<Int>)

/**
 * The elimination diets' foods to avoid. Each diet adds groups to the one before:
 * Diet 1 dairy; Diet 2 adds gluten; Diet 4 adds egg and soy; Diet 6 adds peanut / tree nut
 * and fish / shellfish.
 */
object DietFoods {

    private val groups = listOf(
        FoodGroup(R.string.dairy, listOf(
            R.string.bakedGoods, R.string.butter, R.string.buttermilk, R.string.casein,
            R.string.cheese, R.string.chocolate, R.string.condensedMilk, R.string.cottageCheese,
            R.string.cream, R.string.creamCheese, R.string.curd, R.string.custard,
            R.string.evaporatedMilk, R.string.ghee, R.string.goatMilk, R.string.gravy,
            R.string.halfAndHalf, R.string.iceCream, R.string.lactose, R.string.margarine,
            R.string.milk, R.string.milkPowder, R.string.pastries, R.string.pudding,
            R.string.saladDressing, R.string.sheepMilk, R.string.sourCream, R.string.whey,
            R.string.yogurt
        )),
        FoodGroup(R.string.gluten, listOf(
            R.string.breadAndBreadProducts, R.string.bagels, R.string.bakedGoods, R.string.barley,
            R.string.batteredAndFriedFoods, R.string.bran, R.string.bulgur, R.string.cereal,
            R.string.couscous, R.string.crackers, R.string.durum, R.string.einkorn,
            R.string.englishMuffins, R.string.farina, R.string.farro, R.string.flour,
            R.string.flourTortillas, R.string.gravyOrSaucesContainingARoux, R.string.licorice, R.string.naan,
            R.string.oats, R.string.pasta, R.string.pancakes, R.string.pastries,
            R.string.pita, R.string.rye, R.string.sauces, R.string.semolina,
            R.string.spelt, R.string.soySauce, R.string.triticale, R.string.waffles,
            R.string.wheat
        )),
        FoodGroup(R.string.egg, listOf(
            R.string.albumin, R.string.bakedGoodsWithAnEggWash, R.string.batteredFoods, R.string.bearnaiseSauce,
            R.string.custard, R.string.eggFromAllAnimals, R.string.eggnog, R.string.eggSubstitutes,
            R.string.eggYolk, R.string.eggWhite, R.string.hollandaiseSauce, R.string.iceCream,
            R.string.marshmallow, R.string.mayonnaise, R.string.meatballsAndMeatloaf, R.string.meringue,
            R.string.nougat, R.string.saladDressing
        )),
        FoodGroup(R.string.soy, listOf(
            R.string.cannedFoods, R.string.dressing, R.string.hoisin, R.string.marinade,
            R.string.miso, R.string.processedFoods, R.string.proteinBarsAndShakes, R.string.soyMilk,
            R.string.soyOil, R.string.soyProtein, R.string.tamari, R.string.tempeh,
            R.string.tofu, R.string.vegetarianAndVeganFoods
        )),
        FoodGroup(R.string.peanutTreenut, listOf(
            R.string.almond, R.string.almondExtract, R.string.almondFlour, R.string.bakedGoods,
            R.string.brazilNut, R.string.candy, R.string.cashew, R.string.chestnut,
            R.string.chocolate, R.string.coffee, R.string.granola, R.string.glutenFreeItems,
            R.string.hazelnut, R.string.iceCream, R.string.macadamiaNut, R.string.milkMadeFromNuts,
            R.string.nougat, R.string.peanut, R.string.peanutButter, R.string.peanutFlour,
            R.string.peanutOil, R.string.pecan, R.string.pesto, R.string.pineNut,
            R.string.pistachio, R.string.sauceInEthnicCuisines, R.string.walnut
        )),
        FoodGroup(R.string.fishShellfish, listOf(
            R.string.anchovy, R.string.caviar, R.string.calamari, R.string.caesarSalad,
            R.string.crab, R.string.chowderAndSoup, R.string.clam, R.string.clamJuice,
            R.string.cod, R.string.fishOil, R.string.fishSauce, R.string.haddock,
            R.string.halibut, R.string.imitationCrab, R.string.lobster, R.string.mahiMahi,
            R.string.mussels, R.string.octopus, R.string.oyster, R.string.salmon,
            R.string.sardines, R.string.scallop, R.string.seafoodFlavoring, R.string.shrimp,
            R.string.squid, R.string.swordfish, R.string.tilapia, R.string.trout,
            R.string.tuna, R.string.worcestershireSauce
        )),
    )

    /** Number of groups each diet avoids, in [groups] order. */
    private val groupCount = mapOf(1 to 1, 2 to 2, 4 to 4, 6 to 6)

    fun groupsFor(diet: Int): List<FoodGroup> = groups.take(groupCount[diet] ?: 0)
}
