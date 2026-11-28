// language: Java, file: RenderAdvancedHydroponicChamber.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedHydroponicChamber;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Typed BER wrapper for the Advanced Hydroponic Growth Chamber.
 */
public class RenderAdvancedHydroponicChamber extends RenderTieredHydroponicChamber<TileEntityAdvancedHydroponicChamber> {

    public RenderAdvancedHydroponicChamber(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}
