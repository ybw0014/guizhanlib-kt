package net.guizhanss.guizhanlib.kt.rebar.items.register

import io.github.pylonmc.rebar.addon.RebarAddon
import io.github.pylonmc.rebar.item.RebarItem
import net.guizhanss.guizhanlib.kt.rebar.TestPlugin
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin
import org.mockbukkit.mockbukkit.MockBukkit
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

// shortcut: only builder validation is covered here; the build()/register paths
// initialize rebar classes whose <clinit> constructs the Rebar JavaPlugin, which
// Bukkit rejects outside a PluginClassLoader (untestable under MockBukkit) —
// upgrade when rebar drops the class-initializer pattern or a real-server test rig exists.
class RebarItemBuilderTest {

    private lateinit var plugin: JavaPlugin

    private val addon = object : RebarAddon {
        override val javaPlugin: JavaPlugin get() = plugin
        override val material: Material get() = Material.STONE
        override val defaultLanguage: Locale get() = Locale.US
    }

    private val registry = object : RebarItemRegistry(addon) {}

    @BeforeTest
    fun setUp() {
        MockBukkit.mock()
        plugin = MockBukkit.load(TestPlugin::class.java)
    }

    @AfterTest
    fun tearDown() {
        MockBukkit.unmock()
    }

    @Test
    fun testKeyRequired() {
        val builder = RebarItemBuilder(registry)
        assertFailsWith<IllegalStateException> { builder.key }
    }

    @Test
    fun testMaterialOrStackRequired() {
        val builder = RebarItemBuilder(registry)
        builder.key = NamespacedKey(plugin, "test_item")
        assertFailsWith<IllegalStateException> { builder.build(TestItem::class) }
    }
}

// Never instantiated; the error path throws before any rebar call.
class TestItem(stack: ItemStack) : RebarItem(stack)
