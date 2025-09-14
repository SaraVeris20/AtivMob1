package com.example.test

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class JsonFilterServiceTest {

    private lateinit var filterService: JsonFilterService

    @Before
    fun setUp() {
        filterService = JsonFilterService()
    }

    @Test
    fun `loadData should return all items from embedded JSON`() {
        // Arrange & Act
        val result = filterService.loadData()

        // Assert
        assertEquals(6, result.size)
        assertTrue(result.any { it.nome == "Smartphone Galaxy" })
        assertTrue(result.any { it.nome == "Notebook Dell" })
        assertTrue(result.any { it.categoria == "Eletrônicos" })
    }

    @Test
    fun `filterItems with empty query should return all items`() {
        // Arrange & Act
        val result = filterService.filterItems("")

        // Assert
        assertEquals(6, result.size)
    }

    @Test
    fun `filterItems with blank query should return all items`() {
        // Arrange & Act
        val result = filterService.filterItems("   ")

        // Assert
        assertEquals(6, result.size)
    }

    @Test
    fun `filterItems should find items by name case insensitive`() {
        // Arrange & Act
        val result = filterService.filterItems("smartphone")

        // Assert
        assertEquals(1, result.size)
        assertEquals("Smartphone Galaxy", result[0].nome)
    }

    @Test
    fun `filterItems should find items by partial name`() {
        // Arrange & Act
        val result = filterService.filterItems("note")

        // Assert
        assertEquals(1, result.size)
        assertEquals("Notebook Dell", result[0].nome)
    }

    @Test
    fun `filterItems should find items by category`() {
        // Arrange & Act
        val result = filterService.filterItems("eletrônicos")

        // Assert
        assertEquals(2, result.size)
        assertTrue(result.all { it.categoria == "Eletrônicos" })
        assertTrue(result.any { it.nome == "Smartphone Galaxy" })
        assertTrue(result.any { it.nome == "Fone Bluetooth" })
    }

    @Test
    fun `filterItems should find items by description`() {
        // Arrange & Act
        val result = filterService.filterItems("android")

        // Assert
        assertEquals(2, result.size)
        assertTrue(result.any { it.nome == "Smartphone Galaxy" })
        assertTrue(result.any { it.nome == "Livro Android Dev" })
    }

    @Test
    fun `filterItems should find items by tags`() {
        // Arrange & Act
        val result = filterService.filterItems("bluetooth")

        // Assert
        assertEquals(1, result.size)
        assertEquals("Fone Bluetooth", result[0].nome)
    }

    @Test
    fun `filterItems should be case insensitive across all fields`() {
        // Arrange & Act
        val resultLower = filterService.filterItems("gamer")
        val resultUpper = filterService.filterItems("GAMER")
        val resultMixed = filterService.filterItems("GaMeR")

        // Assert
        assertEquals(1, resultLower.size)
        assertEquals(1, resultUpper.size)
        assertEquals(1, resultMixed.size)
        assertEquals(resultLower[0], resultUpper[0])
        assertEquals(resultLower[0], resultMixed[0])
    }

    @Test
    fun `filterItems should handle query with spaces`() {
        // Arrange & Act
        val result = filterService.filterItems("  smartphone  ")

        // Assert
        assertEquals(1, result.size)
        assertEquals("Smartphone Galaxy", result[0].nome)
    }

    @Test
    fun `filterItems should return empty list for no matches`() {
        // Arrange & Act
        val result = filterService.filterItems("produto inexistente")

        // Assert
        assertEquals(0, result.size)
    }

    @Test
    fun `filterItems should find multiple matches with generic term`() {
        // Arrange & Act
        val result = filterService.filterItems("de") // Busca genérica

        // Assert
        assertTrue(result.size >= 2) // Deve encontrar vários itens que contenham "de"
    }

    @Test
    fun `filterByCategory should filter by exact category`() {
        // Arrange & Act
        val result = filterService.filterByCategory("Móveis")

        // Assert
        assertEquals(2, result.size)
        assertTrue(result.all { it.categoria == "Móveis" })
        assertTrue(result.any { it.nome == "Mesa de Escritório" })
        assertTrue(result.any { it.nome == "Cadeira Gamer" })
    }

    @Test
    fun `filterByCategory should be case insensitive`() {
        // Arrange & Act
        val result = filterService.filterByCategory("móveis")

        // Assert
        assertEquals(2, result.size)
        assertTrue(result.all { it.categoria == "Móveis" })
    }

    @Test
    fun `filterByCategory with empty category should return all items`() {
        // Arrange & Act
        val result = filterService.filterByCategory("")

        // Assert
        assertEquals(6, result.size)
    }

    @Test
    fun `filterByPriceRange should filter correctly`() {
        // Arrange & Act
        val result = filterService.filterByPriceRange(200.0, 500.0)

        // Assert
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { (it.preco ?: 0.0) >= 200.0 && (it.preco ?: 0.0) <= 500.0 })
    }

    @Test
    fun `filterByPriceRange with null min should only check max`() {
        // Arrange & Act
        val result = filterService.filterByPriceRange(null, 300.0)

        // Assert
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { (it.preco ?: 0.0) <= 300.0 })
    }

    @Test
    fun `filterByPriceRange with null max should only check min`() {
        // Arrange & Act
        val result = filterService.filterByPriceRange(800.0, null)

        // Assert
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { (it.preco ?: 0.0) >= 800.0 })
    }

    @Test
    fun `filterByTag should find items with specific tag`() {
        // Arrange & Act
        val result = filterService.filterByTag("android")

        // Assert
        assertEquals(2, result.size)
        assertTrue(result.any { it.nome == "Smartphone Galaxy" })
        assertTrue(result.any { it.nome == "Livro Android Dev" })
    }

    @Test
    fun `filterByTag should be case insensitive`() {
        // Arrange & Act
        val result = filterService.filterByTag("ANDROID")

        // Assert
        assertEquals(2, result.size)
    }

    @Test
    fun `filterByTag with empty tag should return all items`() {
        // Arrange & Act
        val result = filterService.filterByTag("")

        // Assert
        assertEquals(6, result.size)
    }

    @Test
    fun `findById should return correct item`() {
        // Arrange & Act
        val result = filterService.findById(1)

        // Assert
        assertNotNull(result)
        assertEquals("Smartphone Galaxy", result?.nome)
        assertEquals(1, result?.id)
    }

    @Test
    fun `findById should return null for non-existent id`() {
        // Arrange & Act
        val result = filterService.findById(999)

        // Assert
        assertNull(result)
    }

    @Test
    fun `sortByName ascending should sort correctly`() {
        // Arrange
        val items = filterService.loadData()

        // Act
        val result = filterService.sortByName(items, ascending = true)

        // Assert
        assertEquals(6, result.size)
        assertEquals("Cadeira Gamer", result[0].nome) // Primeiro alfabeticamente
        assertTrue(result[0].nome <= result[1].nome)
    }

    @Test
    fun `sortByName descending should sort correctly`() {
        // Arrange
        val items = filterService.loadData()

        // Act
        val result = filterService.sortByName(items, ascending = false)

        // Assert
        assertEquals(6, result.size)
        assertTrue(result[0].nome >= result[1].nome)
    }

    @Test
    fun `sortByPrice ascending should sort correctly`() {
        // Arrange
        val items = filterService.loadData()

        // Act
        val result = filterService.sortByPrice(items, ascending = true)

        // Assert
        assertEquals(6, result.size)
        val precos = result.mapNotNull { it.preco }
        assertTrue(precos.zipWithNext().all { (a, b) -> a <= b })
    }

    @Test
    fun `sortByPrice descending should sort correctly`() {
        // Arrange
        val items = filterService.loadData()

        // Act
        val result = filterService.sortByPrice(items, ascending = false)

        // Assert
        assertEquals(6, result.size)
        val precos = result.mapNotNull { it.preco }
        assertTrue(precos.zipWithNext().all { (a, b) -> a >= b })
    }

    @Test
    fun `complex search combining multiple fields should work`() {
        // Arrange & Act - Busca que pode encontrar em nome, categoria, descrição ou tags
        val result = filterService.filterItems("dell")

        // Assert
        assertEquals(1, result.size)
        assertEquals("Notebook Dell", result[0].nome)
    }

    @Test
    fun `search with special characters should handle gracefully`() {
        // Arrange & Act
        val result = filterService.filterItems("@#$%")

        // Assert
        assertEquals(0, result.size) // Não deve encontrar nada, mas não deve quebrar
    }
}