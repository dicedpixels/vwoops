# Vwoops

Granular control over which blocks Endermen can pick up, configured per world without modifying the
`minecraft:enderman_holdable` tag.

## ✨ Features

Use `/vwoops` to manage holdable blocks. The command requires operator permission on servers. The config is
stored per world as `vwoops.json` in the world directory.

<table>
    <tr>
        <td><b>Add a block</b> <code>/vwoops add &lt;block&gt;</code><br>
            <small>Permits Endermen to pick up the block. Only blocks in the <code>minecraft:enderman_holdable</code>
                tag can be added.</small></td>
    </tr>
    <tr>
        <td><b>Add all blocks</b> <code>/vwoops add *</code><br>
            <small>Makes every block in the tag holdable.</small></td>
    </tr>
    <tr>
        <td><b>Remove a block</b> <code>/vwoops remove &lt;block&gt;</code><br>
            <small>Stops Endermen from picking up the block.</small></td>
    </tr>
    <tr>
        <td><b>Remove all blocks</b> <code>/vwoops remove *</code><br>
            <small>Clears the list of holdable blocks.</small></td>
    </tr>
    <tr>
        <td><b>List holdable blocks</b> <code>/vwoops list</code><br>
            <small>Lists the holdable blocks; click an entry to remove it.</small></td>
    </tr>
</table>

On first load, every block in the tag is holdable, matching vanilla behavior. The config is reloaded when data packs
are reloaded.

## 🧰 Development

Requires [Tessel](https://github.com/dicedpixels/tessel) and
[Mod Menu](https://github.com/TerraformersMC/ModMenu).
