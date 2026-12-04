package be.maarten.unendables;

import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public final class IronMultitoolItem extends Item {
    public IronMultitoolItem(Item.Properties properties) {
        this(properties, ToolMaterial.IRON, 8.0);
    }

    public IronMultitoolItem(Item.Properties properties, ToolMaterial material, double attackDamage) {
        super(configure(properties, material, attackDamage));
    }

    private static Item.Properties configure(Item.Properties properties, ToolMaterial material, double attackDamage) {
        ItemAttributeModifiers attributes = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
        return properties.stacksTo(1).enchantable(material.enchantmentValue())
                .delayedComponent(DataComponents.TOOL, context -> new Tool(List.of(
                        Tool.Rule.deniesDrops(context.getOrThrow(material.incorrectBlocksForDrops())),
                        Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                        Tool.Rule.overrideSpeed(context.getOrThrow(BlockTags.SWORD_INSTANTLY_MINES), Float.MAX_VALUE),
                        Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), material.speed()),
                        Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_AXE), material.speed()),
                        Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), material.speed()),
                        Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_HOE), material.speed()),
                        Tool.Rule.overrideSpeed(context.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F)
                ), 1.0F, 0, true))
                .component(DataComponents.WEAPON, new Weapon(0, Weapon.AXE_DISABLES_BLOCKING_FOR_SECONDS))
                .attributes(attributes);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return AvailabilityConfig.isEnabled(this) ? super.getDestroySpeed(stack, state) : 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return AvailabilityConfig.isEnabled(this) && super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        return AvailabilityConfig.isEnabled(this) && (ItemAbilities.DEFAULT_AXE_ACTIONS.contains(ability)
                || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(ability)
                || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(ability)
                || ability == ItemAbilities.SWORD_SWEEP);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!AvailabilityConfig.isEnabled(this)) return InteractionResult.PASS;
        if (context.getPlayer() != null && context.getPlayer().isSecondaryUseActive()) {
            InteractionResult hoe = Items.IRON_HOE.useOn(context);
            if (hoe != InteractionResult.PASS) return hoe;
        }
        InteractionResult axe = Items.IRON_AXE.useOn(context);
        return axe != InteractionResult.PASS ? axe : Items.IRON_SHOVEL.useOn(context);
    }
}
