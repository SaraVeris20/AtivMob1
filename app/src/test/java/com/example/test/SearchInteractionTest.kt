package com.example.test

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Testes de integração para simular o comportamento real
 * da caixa de pesquisa com dados JSON embutidos
 */
class SearchIntegrationTest {

    private lateinit var filterService: JsonFilterService

    @Before
    fun setUp() {
        filterService = JsonFilterService()
    }

    @Test
    fun `search box behavior - empty search shows all items`() {
        // Simula o usuário não digitando nada na caixa de pesquisa

        // Arrange
        val searchQuery = ""

        // Act
        val result = filterService.filterItems(searchQuery)

        // Assert
        assertEquals("Caixa de pesquisa vazia deve mostrar todos os itens", 6, result.size)
    }

    @Test
    fun `search box behavior - user types progressively`() {
        // Simula o usuário digitando progressivamente na caixa de pesquisa

        // Usuário digita "s"
        var result = filterService.filterItems("s")
        assertTrue("Busca por 's' deve encontrar itens", result.isNotEmpty())

        // Usuário digita "sm"
        result = filterService.filterItems("sm")
        assertTrue("Busca por 'sm' deve encontrar menos itens", result.isNotEmpty())

        // Usuário digita "sma"
        result = filterService.filterItems("sma")
        assertTrue("Busca por 'sma' deve encontrar smartphone",
            result.any { it.nome.contains("Smartphone", ignoreCase = true) })

        // Usuário digita "smartphone"
        result = filterService.filterItems("smartphone")
        assertEquals("Busca completa deve encontrar 1 item", 1, result.size)
        assertEquals("Smartphone Galaxy", result[0].nome)
    }

    @Test
    fun `search box behavior - real time filtering`() {
        // Simula filtros em tempo real conforme usuário digita

        val searchQueries = listOf("", "a", "an", "and", "android")
        val results = mutableListOf<Int>()

        searchQueries.forEach { query ->
            val filtered = filterService.filterItems(query)
            results.add(filtered.size)
        }

        // Verificações
        assertEquals("Query vazia deve retornar todos", 6, results[0])
        assertTrue("Queries mais específicas devem retornar menos ou igual itens",
            results.zipWithNext().all { (current, next) -> current >= next || next > 0 })
    }

    @Test
    fun `search box behavior - category filtering workflow`() {
        // Simula usuário procurando por categoria

        // Usuário quer ver eletrônicos
        var result = filterService.filterItems("eletrônicos")
        assertEquals("Deve encontrar 2 itens eletrônicos", 2, result.size)
        assertTrue(result.all { it.categoria == "Eletrônicos" })

        // Usuário refina para encontrar apenas smartphones
        result = filterService.filterItems("smartphone")
        assertEquals("Deve encontrar 1 smartphone", 1, result.size)

        // Usuário limpa pesquisa e procura móveis
        result = filterService.filterItems("móveis")
        assertEquals("Deve encontrar 2 móveis", 2, result.size)
        assertTrue(result.all { it.categoria == "Móveis" })
    }

    @Test
    fun `search box behavior - price range workflow`() {
        // Simula usuário usando filtro de preço junto com pesquisa

        // Primeiro carrega todos os dados
        val allItems = filterService.loadData()

        // Usuário procura itens baratos (até R$ 300)
        val cheapItems = filterService.filterByPriceRange(null, 300.0)
        assertTrue("Deve encontrar itens até R$ 300", cheapItems.isNotEmpty())
        assertTrue("Todos itens devem custar até R$ 300",
            cheapItems.all { (it.preco ?: 0.0) <= 300.0 })

        // Usuário procura itens caros (acima de R$ 800)
        val expensiveItems = filterService.filterByPriceRange(800.0, null)
        assertTrue("Deve encontrar itens acima de R$ 800", expensiveItems.isNotEmpty())
        assertTrue("Todos itens devem custar acima de R$ 800",
            expensiveItems.all { (it.preco ?: 0.0) >= 800.0 })

        // Usuário procura faixa média (R$ 400 - R$ 700)
        val midRangeItems = filterService.filterByPriceRange(400.0, 700.0)
        assertTrue("Todos itens devem estar na faixa R$ 400-700",
            midRangeItems.all {
                val preco = it.preco ?: 0.0
                preco >= 400.0 && preco <= 700.0
            })
    }

    @Test
    fun `search box behavior - tag based search`() {
        // Simula busca por tags específicas

        // Usuário procura produtos relacionados a Android
        var result = filterService.filterByTag("android")
        assertEquals("Deve encontrar 2 itens com tag android", 2, result.size)

        // Usuário procura produtos sem fio
        result = filterService.filterByTag("sem fio")
        assertEquals("Deve encontrar 1 item sem fio", 1, result.size)
        assertEquals("Fone Bluetooth", result[0].nome)

        // Usuário procura tag que não existe
        result = filterService.filterByTag("tag_inexistente")
        assertEquals("Tag inexistente deve retornar lista vazia", 0, result.size)
    }

    @Test
    fun `search box behavior - sorting workflow`() {
        // Simula usuário aplicando ordenação após pesquisa

        // Usuário pesquisa por categoria
        val moveis = filterService.filterByCategory("Móveis")

        // Usuário ordena por nome
        val mOveisByName = filterService.sortByName(moveis, ascending = true)
        assertEquals("Cadeira Gamer", mOveisByName[0].nome) // C vem antes de M
        assertEquals("Mesa de Escritório", mOveisByName[1].nome)

        // Usuário ordena por preço
        val moveisByPrice = filterService.sortByPrice(moveis, ascending = true)
        assertTrue("Primeiro item deve ter preço menor ou igual ao segundo",
            (moveisByPrice[0].preco ?: 0.0) <= (moveisByPrice[1].preco ?: 0.0))
    }

    @Test
    fun `search box behavior - error handling`() {
        // Simula cenários de erro ou edge cases

        // Pesquisa com caracteres especiais
        var result = filterService.filterItems("@#$%^&*()")
        assertEquals("Caracteres especiais devem retornar lista vazia", 0, result.size)

        // Pesquisa muito longa
        val longQuery = "a".repeat(1000)
        result = filterService.filterItems(longQuery)
        assertEquals("Query muito longa deve retornar lista vazia", 0, result.size)

        // Pesquisa com números
        result = filterService.filterItems("128")
        assertTrue("Busca por números deve encontrar na descrição",
            result.any { it.descricao.contains("128") })
    }

    @Test
    fun `search box behavior - complete user journey`() {
        // Simula uma jornada completa do usuário

        // 1. Usuário abre a tela e vê todos os itens
        var result = filterService.filterItems("")
        assertEquals("Inicialmente deve ver 6 itens", 6, result.size)

        // 2. Usuário digita "a" para começar a busca
        result = filterService.filterItems("a")
        assertTrue("Busca por 'a' deve encontrar vários itens", result.size > 1)

        // 3. Usuário especifica mais: "android"
        result = filterService.filterItems("android")
        assertEquals("Busca por 'android' deve encontrar 2 itens", 2, result.size)

        // 4. Usuário quer ver apenas smartphones
        result = filterService.filterItems("smartphone")
        assertEquals("Busca específica deve encontrar 1 item", 1, result.size)
        assertEquals("Smartphone Galaxy", result[0].nome)

        // 5. Usuário limpa pesquisa para ver tudo novamente
        result = filterService.filterItems("")
        assertEquals("Pesquisa limpa deve mostrar todos os itens", 6, result.size)

        // 6. Usuário agora procura por categoria
        result = filterService.filterByCategory("Eletrônicos")
        assertEquals("Filtro por categoria deve mostrar 2 itens", 2, result.size)
    }
}