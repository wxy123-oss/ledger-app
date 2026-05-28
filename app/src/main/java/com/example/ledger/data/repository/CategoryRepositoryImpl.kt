package com.example.ledger.data.repository

import com.example.ledger.data.local.dao.CategoryDao
import com.example.ledger.data.local.entity.CategoryEntity
import com.example.ledger.domain.model.Category
import com.example.ledger.domain.model.TransactionType
import com.example.ledger.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getByType(type: TransactionType): Flow<List<Category>> =
        dao.getByType(type).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: Long): Category? =
        dao.getById(id)?.toDomain()

    override suspend fun insert(category: Category): Long =
        dao.insert(category.toEntity())

    override suspend fun update(category: Category) =
        dao.update(category.toEntity())

    override suspend fun delete(category: Category) =
        dao.delete(category.toEntity())

    override suspend fun seedDefaults() {
        val existing = dao.getById(1)
        if (existing != null) return

        val defaults = listOf(
            CategoryEntity(name = "餐饮", icon = "restaurant", color = "#FF6B6B", type = TransactionType.EXPENSE),
            CategoryEntity(name = "交通", icon = "directions_bus", color = "#4ECDC4", type = TransactionType.EXPENSE),
            CategoryEntity(name = "购物", icon = "shopping_bag", color = "#45B7D1", type = TransactionType.EXPENSE),
            CategoryEntity(name = "娱乐", icon = "movie", color = "#96CEB4", type = TransactionType.EXPENSE),
            CategoryEntity(name = "住房", icon = "home", color = "#FFEAA7", type = TransactionType.EXPENSE),
            CategoryEntity(name = "医疗", icon = "local_hospital", color = "#DDA0DD", type = TransactionType.EXPENSE),
            CategoryEntity(name = "教育", icon = "school", color = "#98D8C8", type = TransactionType.EXPENSE),
            CategoryEntity(name = "收入", icon = "payments", color = "#4CAF50", type = TransactionType.INCOME),
            CategoryEntity(name = "其他", icon = "more_horiz", color = "#BDBDBD", type = TransactionType.EXPENSE)
        )
        dao.insertAll(defaults)
    }
}

private fun CategoryEntity.toDomain() = Category(
    id = id, name = name, icon = icon, color = color, type = type, parentId = parentId
)

private fun Category.toEntity() = CategoryEntity(
    id = id, name = name, icon = icon, color = color, type = type, parentId = parentId
)
