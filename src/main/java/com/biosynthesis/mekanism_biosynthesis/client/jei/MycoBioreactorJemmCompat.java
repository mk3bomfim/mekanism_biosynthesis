// language: Java, file: MycoBioreactorJemmCompat.java, target: NeoForge 1.21.1 + JEMM 7.21
package com.biosynthesis.mekanism_biosynthesis.client.jei;

import com.biosynthesis.mekanism_biosynthesis.common.registries.BioBlocks;
import java.util.List;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.ItemStack;

/**
 * Isolated classloader bridge so JEMM classes are only touched when jei_mekanism_multiblocks is loaded.
 */
final class MycoBioreactorJemmCompat {

    private MycoBioreactorJemmCompat() {
    }

    static void registerCategory(IRecipeCategoryRegistration registration, IGuiHelper guiHelper) {
        registration.addRecipeCategories(new MycoBioreactorJemmCategory(guiHelper));
    }

    static void registerRecipe(IRecipeRegistration registration) {
        registration.addRecipes(
                MycoBioreactorJemmCategory.RECIPE_TYPE,
                List.of(new MycoBioreactorJemmCategory.MycoBioreactorWidget())
        );
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_CASING), MycoBioreactorJemmCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_GLASS), MycoBioreactorJemmCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_VALVE), MycoBioreactorJemmCategory.RECIPE_TYPE);
        registration.addRecipeCatalyst(new ItemStack(BioBlocks.BIOREACTOR_INTAKE_VALVE), MycoBioreactorJemmCategory.RECIPE_TYPE);
    }
}
