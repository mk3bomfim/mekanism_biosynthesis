// language: Java, file: ISortableMachine.java, target: NeoForge 1.21.1
package com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced;

/**
 * Capability interface for parallel Advanced machines supporting an Auto-Sort lane balancer toggle.
 */
public interface ISortableMachine {

    void toggleSorting();

    boolean isSorting();
}
