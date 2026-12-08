package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface SavedClientRepository {
    val savedClients: Flow<List<SavedClientEntity>>
    suspend fun saveClient(client: SavedClientEntity)
    suspend fun deleteClient(id: Long)
}

class RoomSavedClientRepository(
    private val dao: SavedClientDao
) : SavedClientRepository {
    override val savedClients: Flow<List<SavedClientEntity>> = dao.observeAll()

    override suspend fun saveClient(client: SavedClientEntity) {
        dao.insert(client)
    }

    override suspend fun deleteClient(id: Long) {
        dao.deleteById(id)
    }
}

class InMemorySavedClientRepository(
    initialItems: List<SavedClientEntity> = emptyList()
) : SavedClientRepository {
    private var nextId = (initialItems.maxOfOrNull { it.id } ?: 0L) + 1L
    private val _items = MutableStateFlow(initialItems)
    override val savedClients: Flow<List<SavedClientEntity>> = _items.asStateFlow()

    override suspend fun saveClient(client: SavedClientEntity) {
        val assigned = if (client.id == 0L) client.copy(id = nextId++) else client
        _items.update { listOf(assigned) + it.filterNot { existing -> existing.id == assigned.id } }
    }

    override suspend fun deleteClient(id: Long) {
        _items.update { list -> list.filterNot { it.id == id } }
    }
}
