package io.github.santiagosantofimio.grimoria.spell;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class Spells {

    public static final List<Spell> ALL = Arrays.asList(
            new FireDartSpell(), new FrostNovaSpell(), new ArcaneLeapSpell(),
            new RemedySpell(), new GustSpell(), new AegisSpell(),
            new ChainLightningSpell(), new LifeDrainSpell(), new RootsSpell(),
            new FeatherSpell(), new MagnetSpell(), new FamiliarSpell());

    private Spells() {
    }

    public static Optional<Spell> byId(String id) {
        return ALL.stream().filter(spell -> spell.id().equals(id)).findFirst();
    }

    public static int indexOf(String id) {
        for (int i = 0; i < ALL.size(); i++) {
            if (ALL.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
