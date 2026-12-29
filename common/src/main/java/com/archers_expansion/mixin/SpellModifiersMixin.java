package com.archers_expansion.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.SpellModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Mixin(SpellModifiers.class)
public abstract class SpellModifiersMixin {
    /** Helper spell -> the spell it belongs to. */
    @Unique
    private static final Map<Identifier, Identifier> archersExpansion$PARENT_SPELLS = Map.of(
            Identifier.of("archers_expansion:venom_cask_cloud"), Identifier.of("archers_expansion:venom_cask")
    );

    /** Modifiers are matched by spell id, so helper spells would never receive those of the spell they belong to. */
    @Inject(method = "of(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/registry/entry/RegistryEntry;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void archersExpansion$inheritParentModifiers(PlayerEntity player, RegistryEntry<Spell> spellEntry,
                                                       CallbackInfoReturnable<List<Spell.Modifier>> cir) {
        var parentId = spellEntry.getKey().map(key -> archersExpansion$PARENT_SPELLS.get(key.getValue())).orElse(null);
        if (parentId == null) return;
        SpellRegistry.from(player.getWorld()).getEntry(parentId).ifPresent(parent -> {
            var inherited = SpellModifiers.of(player, parent);
            if (inherited.isEmpty()) return;
            // A modifier with a wide pattern can match both spells and must only count once.
            var merged = new LinkedHashSet<>(cir.getReturnValue());
            merged.addAll(inherited);
            cir.setReturnValue(new ArrayList<>(merged));
        });
    }
}
