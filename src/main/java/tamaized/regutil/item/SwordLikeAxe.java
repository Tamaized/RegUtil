package tamaized.regutil.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public abstract class SwordLikeAxe extends Item {

	public SwordLikeAxe(ToolMaterial tier, Properties properties) {
		super(properties.axe(tier, 5F, -3.0F));
	}

	@Override
	public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
		HolderLookup.RegistryLookup<Enchantment> registry = CommonHooks.resolveLookup(Registries.ENCHANTMENT);
		if (registry == null)
			return super.canPerformAction(stack, itemAbility);
		return registry.get(Enchantments.SWEEPING_EDGE)
			.filter(value -> stack.getEnchantmentLevel(value) > 0)
			.map(_ -> itemAbility == ItemAbilities.SWORD_SWEEP || super.canPerformAction(stack, itemAbility))
			.orElseGet(() -> super.canPerformAction(stack, itemAbility));
	}
}
