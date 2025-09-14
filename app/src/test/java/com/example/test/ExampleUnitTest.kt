package com.example.test

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ItemJson(
    val id: Int,
    val nome: String,
    val categoria: String,
    val descricao: String,
    val preco: Double? = null,
    val tags: List<String> = emptyList()
)

/**
 * Serviço responsável por filtrar dados de uma lista JSON embutida
 * Simula a funcionalidade de pesquisa em dados locais
 */
class JsonFilterService {

    // Lista JSON embutida (simulando dados locais)
    private val jsonData = """
    [
        {
            "id": 1,
            "nome": "Smartphone Galaxy",
            "categoria": "Eletrônicos",
            "descricao": "Celular Android com 128GB",
            "preco": 899.99,
            "tags": ["android", "samsung", "celular"]
        },
        {
            "id": 2,
            "nome": "Notebook Dell",
            "categoria": "Informática",
            "descricao": "Laptop para trabalho e estudos",
            "preco": 2499.90,
            "tags": ["computador", "dell", "laptop"]
        },
        {
            "id": 3,
            "nome": "Mesa de Escritório",
            "categoria": "Móveis",
            "descricao": "Mesa de madeira com gavetas",
            "preco": 450.00,
            "tags": ["madeira", "escritorio", "mesa"]
        },
        {
            "id": 4,
            "nome": "Cadeira Gamer",
            "categoria": "Móveis",
            "descricao": "Cadeira ergonômica para games",
            "preco": 650.00,
            "tags": ["gamer", "ergonomica", "cadeira"]
        },
        {
            "id": 5,
            "nome": "Fone Bluetooth",
            "categoria": "Eletrônicos",
            "descricao": "Fone sem fio com cancelamento de ruído",
            "preco": 299.99,
            "tags": ["bluetooth", "sem fio", "audio"]
        },
        {
            "id": 6,
            "nome": "Livro Android Dev",
            "categoria": "Educação",
            "descricao": "Guia completo de desenvolvimento Android",
            "preco": 89.90,
            "tags": ["android", "programacao", "livro"]
        }
    ]
    """.trimIndent()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Carrega os dados do JSON embutido
     */
    fun loadData(): List<ItemJson> {
        return try {
            json.decodeFromString<List<ItemJson>>(jsonData)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Filtra itens baseado na query de pesquisa
     * Busca em nome, categoria, descrição e tags
     */
    fun filterItems(query: String): List<ItemJson> {
        val items = loadData()

        if (query.isBlank()) {
            return items
        }

        val searchQuery = query.lowercase().trim()

        return items.filter { item ->
            item.nome.lowercase().contains(searchQuery) ||
                    item.categoria.lowercase().contains(searchQuery) ||
                    item.descricao.lowercase().contains(searchQuery) ||
                    item.tags.any { tag -> tag.lowercase().contains(searchQuery) }
        }
    }

    /**
     * Filtra itens por categoria específica
     */
    fun filterByCategory(categoria: String): List<ItemJson> {
        val items = loadData()

        if (categoria.isBlank()) {
            return items
        }

        return items.filter { item ->
            item.categoria.lowercase() == categoria.lowercase().trim()
        }
    }

    /**
     * Filtra itens por faixa de preço
     */
    fun filterByPriceRange(minPrice: Double?, maxPrice: Double?): List<ItemJson> {
        val items = loadData()

        return items.filter { item ->
            val preco = item.preco ?: 0.0
            val matchesMin = minPrice?.let { preco >= it } ?: true
            val matchesMax = maxPrice?.let { preco <= it } ?: true
            matchesMin && matchesMax
        }
    }

    /**
     * Busca itens por tag específica
     */
    fun filterByTag(tag: String): List<ItemJson> {
        val items = loadData()

        if (tag.isBlank()) {
            return items
        }

        return items.filter { item ->
            item.tags.any { itemTag ->
                itemTag.lowercase() == tag.lowercase().trim()
            }
        }
    }

    /**
     * Busca item por ID
     */
    fun findById(id: Int): ItemJson? {
        val items = loadData()
        return items.find { it.id == id }
    }

    /**
     * Ordena itens por nome
     */
    fun sortByName(items: List<ItemJson>, ascending: Boolean = true): List<ItemJson> {
        return if (ascending) {
            items.sortedBy { it.nome }
        } else {
            items.sortedByDescending { it.nome }
        }
    }

    /**
     * Ordena itens por preço
     */
    fun sortByPrice(items: List<ItemJson>, ascending: Boolean = true): List<ItemJson> {
        return if (ascending) {
            items.sortedBy { it.preco ?: 0.0 }
        } else {
            items.sortedByDescending { it.preco ?: 0.0 }
        }
    }
}