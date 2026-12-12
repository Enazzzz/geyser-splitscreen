/*
 * Copyright (c) 2019-2022 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Geyser
 */

package org.geysermc.geyser.entity.type;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;

/**
 * A Java block display, sent as the drawer-block actor in the resource pack.
 * A falling block stays full size on PlayStation, so the pack scales this one.
 */
public class BlockDisplayEntity extends DisplayBaseEntity {

    /** Unset until the block-state metadata arrives. Air is a real id of 0. */
    private int blockId = -1;

    public BlockDisplayEntity(EntitySpawnContext context) {
        super(context);
    }

    @Override
    protected void initializeMetadata() {
        super.initializeMetadata();
        setFlag(EntityFlag.HAS_GRAVITY, false);
        setFlag(EntityFlag.HAS_COLLISION, false);
        // Stops the falling-block actor from simulating a drop.
        setFlag(EntityFlag.NO_AI, true);
        metadata.put(EntityDataTypes.SCALE, 0.4f);
    }

    @Override
    public void spawnEntity() {
        if (blockId < 0) {
            return;
        }
        super.spawnEntity();
    }

    /**
     * Uniform size from the display transform. The first value is stored, and a
     * later change updates the actor already on the client.
     */
    @Override
    public void setScale(EntityMetadata<Vector3f, ?> scaleMeta) {
        Vector3f scale = scaleMeta.getValue();
        if (scale == null) {
            return;
        }
        metadata.put(EntityDataTypes.SCALE, scale.getY());
        if (valid) {
            updateBedrockMetadata();
        }
    }

    /**
     * The block this display shows. The spawn packet goes out before metadata,
     * so the first state is what actually creates the Bedrock actor.
     */
    public void setBlock(IntEntityMetadata entityMetadata) {
        blockId = entityMetadata.getPrimitiveValue();
        metadata.put(EntityDataTypes.BLOCK, session.getBlockMappings().getBedrockBlock(blockId));
        if (!valid) {
            spawnEntity();
            return;
        }
        despawnEntity();
        spawnEntity();
    }
}
