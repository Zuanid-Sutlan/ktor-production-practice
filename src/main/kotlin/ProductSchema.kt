package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.sql.Statement
import javax.sql.DataSource

@Serializable
data class Product(val id: Int? = null, val name: String, val price: Double)

class ProductService(private val dataSource: DataSource) {
    companion object {
        private const val CREATE_TABLE_PRODUCTS = "CREATE TABLE IF NOT EXISTS PRODUCTS (ID SERIAL PRIMARY KEY, NAME VARCHAR(255), PRICE DOUBLE PRECISION);"
        private const val SELECT_ALL_PRODUCTS = "SELECT id, name, price FROM products"
        private const val SELECT_PRODUCT_BY_ID = "SELECT id, name, price FROM products WHERE id = ?"
        private const val INSERT_PRODUCT = "INSERT INTO products (name, price) VALUES (?, ?)"
        private const val UPDATE_PRODUCT = "UPDATE products SET name = ?, price = ? WHERE id = ?"
        private const val DELETE_PRODUCT = "DELETE FROM products WHERE id = ?"
    }

    init {
        dataSource.connection.use { connection ->
            val statement = connection.createStatement()
            statement.executeUpdate(CREATE_TABLE_PRODUCTS)
        }
    }

    suspend fun create(product: Product): Int = withContext(Dispatchers.IO) {
        dataSource.connection.use { connection ->
            val statement = connection.prepareStatement(INSERT_PRODUCT, Statement.RETURN_GENERATED_KEYS)
            statement.setString(1, product.name)
            statement.setDouble(2, product.price)
            statement.executeUpdate()

            val generatedKeys = statement.generatedKeys
            if (generatedKeys.next()) {
                return@withContext generatedKeys.getInt(1)
            } else {
                throw Exception("Unable to retrieve the id of the newly inserted product")
            }
        }
    }

    suspend fun readAll(): List<Product> = withContext(Dispatchers.IO) {
        dataSource.connection.use { connection ->
            val statement = connection.prepareStatement(SELECT_ALL_PRODUCTS)
            val resultSet = statement.executeQuery()
            val products = mutableListOf<Product>()
            while (resultSet.next()) {
                products.add(
                    Product(
                        id = resultSet.getInt("id"),
                        name = resultSet.getString("name"),
                        price = resultSet.getDouble("price")
                    )
                )
            }
            return@withContext products
        }
    }

    suspend fun read(id: Int): Product = withContext(Dispatchers.IO) {
        dataSource.connection.use { connection ->
            val statement = connection.prepareStatement(SELECT_PRODUCT_BY_ID)
            statement.setInt(1, id)
            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                return@withContext Product(
                    id = resultSet.getInt("id"),
                    name = resultSet.getString("name"),
                    price = resultSet.getDouble("price")
                )
            } else {
                throw Exception("Record not found")
            }
        }
    }

    suspend fun update(id: Int, product: Product) = withContext(Dispatchers.IO) {
        dataSource.connection.use { connection ->
            val statement = connection.prepareStatement(UPDATE_PRODUCT)
            statement.setString(1, product.name)
            statement.setDouble(2, product.price)
            statement.setInt(3, id)
            statement.executeUpdate()
        }
    }

    suspend fun delete(id: Int) = withContext(Dispatchers.IO) {
        dataSource.connection.use { connection ->
            val statement = connection.prepareStatement(DELETE_PRODUCT)
            statement.setInt(1, id)
            statement.executeUpdate()
        }
    }
}
