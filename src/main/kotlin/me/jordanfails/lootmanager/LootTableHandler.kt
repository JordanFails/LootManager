package me.jordanfails.lootmanager

import com.fasterxml.jackson.annotation.JsonAutoDetect
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.introspect.VisibilityChecker
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.lootmanager.struct.SubLootTable
import org.bukkit.Material
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.CopyOnWriteArrayList

class LootTableHandler(
    val path: String
) {
    val tables: CopyOnWriteArrayList<LootTable> = CopyOnWriteArrayList()

    val mapper: ObjectMapper = ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .setVisibility(
            VisibilityChecker.Std.defaultInstance()
                .withFieldVisibility(JsonAutoDetect.Visibility.ANY)
        )

    init {
        initialize()
    }

    fun initialize() {
        val file = File(path)
        if (!file.exists()) file.mkdirs()
    }

    fun addTable(internalName: String, display: Material) {
        if (!loadFromDisk(internalName, display))
            tables.add(LootTable(internalName, display))
    }

    fun loadFromDisk(internalName: String, display: Material): Boolean {
        val file = File(path, "$internalName.json")
        if (!file.exists() || file.length() == 0L) return false
        return try {
            val table = mapper.readValue(file, LootTable::class.java)
            table.name = internalName
            table.display = display
            tables.add(table)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun findLootTable(internalName: String): LootTable? =
        tables.firstOrNull { it.name == internalName }

    fun getSubTablesForTable(table: LootTable): List<SubLootTable> = table.tables

    fun findSubTableForTable(table: LootTable, internalName: String): SubLootTable? =
        table.tables.firstOrNull { it.name == internalName }

    fun getActiveSubTable(table: LootTable): SubLootTable? = table.getActiveTable()

    @Throws(IOException::class)
    fun saveToDisk(internalName: String) {
        val table = findLootTable(internalName) ?: return
        val file = File(path, "$internalName.json")
        val tempFile = File(path, "$internalName.json.tmp")
        mapper.writeValue(tempFile, table)
        Files.move(
            tempFile.toPath(),
            file.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE
        )
        tables.remove(table)
    }

    @Throws(IOException::class)
    fun saveToDisk() {
        for (table in tables) saveToDisk(table.name)
    }
}
