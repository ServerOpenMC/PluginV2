package fr.openmc.core.features.singularity.contents.regions;

import com.sk89q.worldedit.math.BlockVector3;
import fr.openmc.core.OMCRegistry;
import fr.openmc.core.registry.regions.types.Region;
import org.bukkit.World;

public class SingularityRegion extends Region {
    @Override
    public String getKey() {
        return "omc_singularity:singularity";
    }

    @Override
    public World getWorld() {
        return OMCRegistry.WORLD_TEMPLATES.SINGULARITY_WORLD.getWorld();
    }

    @Override
    public BlockVector3 getPos1() {
        return BlockVector3.at(100, 35, 100);
    }

    @Override
    public BlockVector3 getPos2() {
        return BlockVector3.at(-100, 200, -100);
    }

    @Override
    public BlockVector3 getCenter() {
        return BlockVector3.at(0, 100, 0);
    }
}
