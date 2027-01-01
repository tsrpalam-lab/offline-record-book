package com.recordbook.offline

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object Storage {
    private const val FILE_NAME = "record_book_data.json"

    fun load(context: Context): AppData {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) {
            val initial = defaultData()
            save(context, initial)
            return initial
        }
        return try {
            val root = JSONObject(file.readText())
            val places = mutableListOf<Place>()
            val placesArr = root.optJSONArray("places") ?: JSONArray()
            for (i in 0 until placesArr.length()) {
                val pObj = placesArr.getJSONObject(i)
                val customers = mutableListOf<Customer>()
                val cArr = pObj.optJSONArray("customers") ?: JSONArray()
                for (j in 0 until cArr.length()) {
                    val cObj = cArr.getJSONObject(j)
                    val bills = mutableListOf<CreditBill>()
                    val bArr = cObj.optJSONArray("bills") ?: JSONArray()
                    for (k in 0 until bArr.length()) {
                        val bObj = bArr.getJSONObject(k)
                        val lines = mutableListOf<CreditLine>()
                        val lArr = bObj.optJSONArray("lines") ?: JSONArray()
                        for (m in 0 until lArr.length()) {
                            val lObj = lArr.getJSONObject(m)
                            lines.add(
                                CreditLine(
                                    id = lObj.optString("id"),
                                    product = lObj.optString("product"),
                                    quantity = lObj.optString("quantity"),
                                    amount = lObj.optDouble("amount", 0.0),
                                    isCarryForward = lObj.optBoolean("isCarryForward", false)
                                )
                            )
                        }
                        bills.add(
                            CreditBill(
                                id = bObj.optString("id"),
                                dateKey = bObj.optString("dateKey", todayDateKey()),
                                dateTimeLabel = bObj.optString("dateTimeLabel", nowDateTimeLabel()),
                                lines = lines,
                                paid = bObj.optDouble("paid", 0.0)
                            )
                        )
                    }
                    customers.add(
                        Customer(
                            id = cObj.optString("id"),
                            name = cObj.optString("name"),
                            bills = bills
                        )
                    )
                }
                places.add(
                    Place(
                        id = pObj.optString("id"),
                        name = pObj.optString("name"),
                        customers = customers
                    )
                )
            }

            val categories = mutableListOf<StockCategory>()
            val catArr = root.optJSONArray("categories") ?: JSONArray()
            for (i in 0 until catArr.length()) {
                val catObj = catArr.getJSONObject(i)
                val products = mutableListOf<StockProduct>()
                val prArr = catObj.optJSONArray("products") ?: JSONArray()
                for (j in 0 until prArr.length()) {
                    val prObj = prArr.getJSONObject(j)
                    val rows = mutableListOf<StockRow>()
                    val rArr = prObj.optJSONArray("rows") ?: JSONArray()
                    for (k in 0 until rArr.length()) {
                        val rObj = rArr.getJSONObject(k)
                        rows.add(
                            StockRow(
                                id = rObj.optString("id"),
                                dateKey = rObj.optString("dateKey", todayDateKey()),
                                dateLabel = rObj.optString("dateLabel", todayShortDate()),
                                timeLabel = rObj.optString("timeLabel", nowTimeLabel()),
                                stock = rObj.optInt("stock", 0),
                                added = rObj.optInt("added", 0),
                                sold = rObj.optInt("sold", 0)
                            )
                        )
                    }
                    products.add(
                        StockProduct(
                            id = prObj.optString("id"),
                            name = prObj.optString("name"),
                            rows = rows
                        )
                    )
                }
                categories.add(
                    StockCategory(
                        id = catObj.optString("id"),
                        name = catObj.optString("name"),
                        products = products
                    )
                )
            }

            AppData(places = places, categories = categories)
        } catch (_: Exception) {
            defaultData()
        }
    }

    fun save(context: Context, data: AppData) {
        val root = JSONObject()

        val placesArr = JSONArray()
        for (place in data.places) {
            val pObj = JSONObject().put("id", place.id).put("name", place.name)
            val cArr = JSONArray()
            for (cust in place.customers) {
                val cObj = JSONObject().put("id", cust.id).put("name", cust.name)
                val bArr = JSONArray()
                for (bill in cust.bills) {
                    val bObj = JSONObject()
                        .put("id", bill.id)
                        .put("dateKey", bill.dateKey)
                        .put("dateTimeLabel", bill.dateTimeLabel)
                        .put("paid", bill.paid)
                    val lArr = JSONArray()
                    for (line in bill.lines) {
                        lArr.put(
                            JSONObject()
                                .put("id", line.id)
                                .put("product", line.product)
                                .put("quantity", line.quantity)
                                .put("amount", line.amount)
                                .put("isCarryForward", line.isCarryForward)
                        )
                    }
                    bObj.put("lines", lArr)
                    bArr.put(bObj)
                }
                cObj.put("bills", bArr)
                cArr.put(cObj)
            }
            pObj.put("customers", cArr)
            placesArr.put(pObj)
        }
        root.put("places", placesArr)

        val catArr = JSONArray()
        for (cat in data.categories) {
            val catObj = JSONObject().put("id", cat.id).put("name", cat.name)
            val prArr = JSONArray()
            for (prod in cat.products) {
                val prObj = JSONObject().put("id", prod.id).put("name", prod.name)
                val rArr = JSONArray()
                for (row in prod.rows) {
                    rArr.put(
                        JSONObject()
                            .put("id", row.id)
                            .put("dateKey", row.dateKey)
                            .put("dateLabel", row.dateLabel)
                            .put("timeLabel", row.timeLabel)
                            .put("stock", row.stock)
                            .put("added", row.added)
                            .put("sold", row.sold)
                    )
                }
                prObj.put("rows", rArr)
                prArr.put(prObj)
            }
            catObj.put("products", prArr)
            catArr.put(catObj)
        }
        root.put("categories", catArr)

        File(context.filesDir, FILE_NAME).writeText(root.toString())
    }

    private fun defaultData(): AppData {
        return AppData(
            places = listOf(
                Place(name = "Palin"),
                Place(name = "Langbia"),
                Place(name = "Sakti"),
                Place(name = "Dui")
            ),
            categories = listOf(
                StockCategory(name = "Drinks"),
                StockCategory(name = "Cans"),
                StockCategory(name = "Biscuits")
            )
        )
    }
}
