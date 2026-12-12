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

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.AddItemEntityPacket;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;

/**
 * A Java item display, sent to Bedrock as an item entity. PlayStation has no
 * item-display actor, so a drawer slot rides the dropped-item packet instead.
 * Gravity and collision stay off so the icon holds still on the face.
 */
public class ItemDisplayEntity extends DisplayBaseEntity {

    private ItemData item;

    public ItemDisplayEntity(EntitySpawnContext context) {
        super(context);
    }

    @Override
    protected void initializeMetadata() {
        super.initializeMetadata();
        setFlag(EntityFlag.HAS_GRAVITY, false);
        setFlag(EntityFlag.HAS_COLLISION, false);
        // A full dropped item is bigger than a drawer slot.
        metadata.put(EntityDataTypes.SCALE, 0.4f);
    }

    @Override
    public void spawnEntity() {
        if (item == null) {
            return;
        }
        valid = true;
        AddItemEntityPacket packet = new AddItemEntityPacket();
        packet.setRuntimeEntityId(geyserId);
        packet.setUniqueEntityId(geyserId);
        packet.setPosition(spawnPosition(bedrockPosition()));
        packet.setMotion(motion);
        packet.setFromFishing(false);
        packet.setItemInHand(item);
        packet.getMetadata().putFlags(flags);
        metadata.apply(packet.getMetadata());
        setFlagsDirty(false);
        session.sendUpstreamPacket(packet);
    }

    /**
     * The stack the display is holding. The first value is stored, and a later
     * change respawns the item so the client shows the new stack.
     */
    public void setItem(EntityMetadata<ItemStack, ?> entityMetadata) {
        ItemData next = ItemTranslator.translateToBedrock(session, entityMetadata.getValue());
        // The spawn packet goes out before this metadata, so the first item is what
        // actually creates the Bedrock item. Waiting for a later spawn drops it.
        if (item == null) {
            item = next;
            spawnEntity();
            return;
        }
        item = next;
        if (valid) {
            despawnEntity();
            spawnEntity();
        }
    }
}
