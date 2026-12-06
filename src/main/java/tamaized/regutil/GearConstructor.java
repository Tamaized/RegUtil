package tamaized.regutil;

import net.minecraft.world.item.Item;
import tamaized.pkginfoutil.PublicApi;

import java.util.function.Consumer;

@PublicApi
@FunctionalInterface
public interface GearConstructor {

	Item create(Item.Properties properties, Consumer<ExtraTooltipContext> tooltipConsumer);

}
