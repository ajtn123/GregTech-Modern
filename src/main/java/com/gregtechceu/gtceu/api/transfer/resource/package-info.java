/**
 * Adapters from GT's handlers, which still use NeoForge's deprecated {@code IItemHandler}, {@code IFluidHandler} and
 * {@code IEnergyStorage} interfaces, to the transactional transfer API of NeoForge 26.1 ({@code ResourceHandler} and
 * {@code EnergyHandler}). NeoForge only adapts the other way ({@code IItemHandler.of} and friends).
 * <p>
 * Changes are rolled back when a transaction aborts if the handler can restore its contents
 * ({@code IItemHandlerModifiable}, {@code IFluidHandlerModifiable}). Other handlers are changed when the root
 * transaction commits, so reads inside the transaction do not see the pending changes yet.
 */
@NotNullByDefault
package com.gregtechceu.gtceu.api.transfer.resource;

import org.jetbrains.annotations.NotNullByDefault;
