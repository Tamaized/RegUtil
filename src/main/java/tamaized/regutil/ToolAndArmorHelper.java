package tamaized.regutil;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredHolder;
import tamaized.beanification.Autowired;
import tamaized.beanification.Component;
import tamaized.pkginfoutil.PublicApi;
import tamaized.regutil.item.*;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class ToolAndArmorHelper {

	private final Registers registers;

	private final GearItemHandler gearItemHandler;

	public ToolAndArmorHelper(@Autowired Registers registers, @Autowired GearItemHandler gearItemHandler) {
		this.registers = registers;
		this.gearItemHandler = gearItemHandler;
	}

	public enum BowType {
		BOW,
		CROSSBOW;

		@PublicApi
		public static Optional<BowType> getTypeFromItem(Item item) {
			if (item == Items.BOW)
				return Optional.of(BOW);
			else if (item == Items.CROSSBOW)
				return Optional.of(CROSSBOW);
			else
				return Optional.empty();
		}
	}

	private final EnumMap<BowType, List<DeferredHolder<Item, Item>>> registeredBows = new EnumMap<>(BowType.class) {{
		put(BowType.BOW, new ArrayList<>());
		put(BowType.CROSSBOW, new ArrayList<>());
	}};

	@PublicApi
	public boolean isMyBow(ItemStack stack, Item check) {
		return BowType.getTypeFromItem(check)
			.map(registeredBows::get)
			.map(list -> {
				for (DeferredHolder<Item, Item> o : list) {
					if (o.isBound() && stack.is(o.get()))
						return true;
				}
				return false;
			}).orElse(false);
	}

	@PublicApi
	public DeferredHolder<Item, Item> sword(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return sword(baseName, tier, properties, factory, tooltipConsumer, BreakableTool::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> sword(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("sword", baseName, factory, (id) -> constructor.create(properties.apply(id).sword(tier.get(), 3, -2.4F), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> shield(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return shield(baseName, tier, properties, factory, tooltipConsumer, BreakableShield::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> shield(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("shield", baseName, factory, (id) -> constructor.create(properties.apply(id)
			.durability(tier.get().durability())
			.repairable(tier.get().repairItems())
			.equippableUnswappable(EquipmentSlot.OFFHAND)
			.component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
			.delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
				0.25F,
				1.0F,
				List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
				new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
				Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
				Optional.of(SoundEvents.SHIELD_BLOCK),
				Optional.of(SoundEvents.SHIELD_BREAK)
			)), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> registerBow(Item item, DeferredHolder<Item, Item> o) {
		BowType.getTypeFromItem(item).map(registeredBows::get).ifPresent(list -> list.add(o));
		return o;
	}

	@PublicApi
	public DeferredHolder<Item, Item> bow(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return bow(baseName, tier, properties, factory, tooltipConsumer, BreakableBow::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> bow(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return registerBow(Items.BOW, gear("bow", baseName, factory, (id) -> constructor.create(properties.apply(id).durability(tier.get().durability()).repairable(tier.get().repairItems()), tooltipConsumer)));
	}

	@PublicApi
	public DeferredHolder<Item, Item> xbow(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return xbow(baseName, tier, properties, factory, tooltipConsumer, BreakableCrossbow::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> xbow(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return registerBow(Items.CROSSBOW, gear("xbow", baseName, factory, (id) -> constructor.create(properties.apply(id).durability(tier.get().durability()).repairable(tier.get().repairItems()), tooltipConsumer)));
	}

	@PublicApi
	public DeferredHolder<Item, Item> axeHighTier(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return axeHighTier(baseName, tier, properties, factory, tooltipConsumer, BreakableSwordLikeAxe::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> axeHighTier(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return axe(baseName, tier, 5.0F, -3.0F, properties, factory, tooltipConsumer, constructor);
	}

	@PublicApi
	public DeferredHolder<Item, Item> axe(String baseName, Supplier<ToolMaterial> tier, float attackDamageBaseline, float attackSpeedBaseline, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return axe(baseName, tier, attackDamageBaseline, attackSpeedBaseline, properties, factory, tooltipConsumer, BreakableSwordLikeAxe::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> axe(String baseName, Supplier<ToolMaterial> tier, float attackDamageBaseline, float attackSpeedBaseline, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("axe", baseName, factory, (id) -> constructor.create(properties.apply(id).axe(tier.get(), attackDamageBaseline, attackSpeedBaseline), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> pickaxe(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return pickaxe(baseName, tier, properties, factory, tooltipConsumer, BreakableTool::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> pickaxe(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("pickaxe", baseName, factory, (id) -> constructor.create(properties.apply(id).pickaxe(tier.get(), 1, -2.8F), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> shovel(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return shovel(baseName, tier, properties, factory, tooltipConsumer, BreakableTool::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> shovel(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("shovel", baseName, factory, (id) -> constructor.create(properties.apply(id).shovel(tier.get(), 1.5F, -3.0F), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> hoe(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return hoe(baseName, tier, properties, factory, tooltipConsumer, BreakableTool::new);
	}

	@PublicApi
	public DeferredHolder<Item, Item> hoe(String baseName, Supplier<ToolMaterial> tier, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer, GearConstructor constructor) {
		return gear("hoe", baseName, factory, (id) -> {
			ToolMaterial material = tier.get();
			return constructor.create(properties.apply(id).hoe(material, -material.attackDamageBonus(), Math.min(0.0F, material.attackDamageBonus() - 3.0F)), tooltipConsumer);
		});
	}

	@PublicApi
	public DeferredHolder<Item, Item> helmet(String baseName, Supplier<ArmorMaterial> material, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return gear("helmet", baseName, factory, (id) -> new BreakableArmor(material.get(), (_, _) -> false, ArmorType.HELMET, properties.apply(id), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> chest(String baseName, Supplier<ArmorMaterial> material, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return gear("chest", baseName, factory, (id) -> new BreakableArmor(material.get(), (_, _) -> false, ArmorType.CHESTPLATE, properties.apply(id), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> chest(String baseName, Supplier<ArmorMaterial> material, Function<Identifier, Item.Properties> properties, AttributeFactory factory, BiPredicate<ItemStack, Boolean> elytra, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return gear("chest", baseName, factory, (id) -> new BreakableArmor(material.get(), elytra, ArmorType.CHESTPLATE, properties.apply(id), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> legs(String baseName, Supplier<ArmorMaterial> material, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return gear("legs", baseName, factory, (id) -> new BreakableArmor(material.get(), (_, _) -> false, ArmorType.LEGGINGS, properties.apply(id), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> boots(String baseName, Supplier<ArmorMaterial> material, Function<Identifier, Item.Properties> properties, AttributeFactory factory, Consumer<ExtraTooltipContext> tooltipConsumer) {
		return gear("boots", baseName, factory, (id) -> new BreakableArmor(material.get(), (_, _) -> false, ArmorType.BOOTS, properties.apply(id), tooltipConsumer));
	}

	@PublicApi
	public DeferredHolder<Item, Item> gear(String type, String baseName, AttributeFactory factory, Function<Identifier, Item> itemInit) {
		DeferredHolder<Item, Item> object = registers.create(Registries.ITEM).register(baseName.concat("_").concat(type), itemInit);
		gearItemHandler.addGearFactory(object, factory);
		return object;
	}

}
